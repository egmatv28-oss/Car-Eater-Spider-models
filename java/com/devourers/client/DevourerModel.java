package com.devourers.client;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

import org.joml.Matrix3f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.joml.Vector3fc;

import com.devourers.DevourerDebug;
import com.devourers.entity.Devourer;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.util.Mth;

/**
 * Shared procedural rig for every devourer.
 *
 * <p>All physics is simulated on the server ({@code WalkerSim}); this model only
 * reads the resulting foot contacts and body weight shift from the synced entity
 * data and solves the two-bone IK for each leg. Because the contacts come from
 * the server, the client can never invent a different gait or drag a foot
 * through the ground.</p>
 */
public abstract class DevourerModel extends EntityModel<DevourerRenderState> {
    private static final float DEG = (float) (Math.PI / 180.0);

    private static final class Leg {
        ModelPart upper;
        ModelPart lower;
        boolean right;
        float l1;
        float l2;
        float baseX;
        float baseY;
        float baseZ;
        final Vector3f restFoot = new Vector3f();
    }

    private static final class Smooth {
        final float[] prev = new float[16 * 3];
        final float[] cur = new float[16 * 3];
        float prevShiftX;
        float prevShiftY;
        float prevShiftZ;
        float curShiftX;
        float curShiftY;
        float curShiftZ;
        float prevRoll;
        float prevPitch;
        float curRoll;
        float curPitch;
        boolean started;
    }

    private static final Map<Devourer, Smooth> SMOOTHING = new java.util.WeakHashMap<>();
    private static final Map<Integer, Integer> RIG_LAST_LOG = new java.util.HashMap<>();

    private final List<Leg> legs = new ArrayList<>();
    private final List<ModelPart> bodyParts = new ArrayList<>();
    private final Map<ModelPart, float[]> base = new IdentityHashMap<>();

    // Scratch objects reused every frame (setupAnim / IK) to avoid per-limb, per-part allocation churn.
    private final Vector3f posScratch = new Vector3f();
    private final Vector3f pivotScratch = new Vector3f(0.0F, 8.0F, 0.0F);
    private final Vector3f targetScratch = new Vector3f();
    private final Vector3f shoulderScratch = new Vector3f();
    private final Vector3f restDirScratch = new Vector3f();
    private final Vector3f vScratch = new Vector3f();
    private final Vector3f dirScratch = new Vector3f();
    private final Vector3f centerScratch = new Vector3f();
    private final Vector3f poleScratch = new Vector3f();
    private final Vector3f perpScratch = new Vector3f();
    private final Vector3f kneeScratch = new Vector3f();
    private final Vector3f boneScratch = new Vector3f();
    private final Vector3f lowerDirScratch = new Vector3f();
    private final Vector3f eulerScratch = new Vector3f();
    private final Matrix3f matrixScratch = new Matrix3f();
    private final Quaternionf qBodyScratch = new Quaternionf();
    private final Quaternionf qBaseScratch = new Quaternionf();
    private final Quaternionf qPartScratch = new Quaternionf();
    private final Quaternionf qUpperScratch = new Quaternionf();
    private final Quaternionf qLowerWorldScratch = new Quaternionf();
    private final Quaternionf qLowerScratch = new Quaternionf();

    protected DevourerModel(ModelPart root) {
        super(root, RenderTypes::entityCutout);
    }

    /** Forward translation of the whole model during the bite, in model pixels. */
    protected float attackLunge() {
        return 6.0F;
    }

    /** Extra pitch applied to every body part during the bite, in radians. */
    protected float biteTilt() {
        return 0.16F;
    }

    /** Vertical lift of the whole body/leg roots above the ground plane, in model pixels. */
    protected float bodyYOffset() {
        return 0.0F;
    }

    protected final void addLeg(ModelPart upper, ModelPart lower, boolean right, int index, float l1, float l2,
                                float hipX, float hipY, float hipZ, float footX, float footY, float footZ) {
        Leg leg = new Leg();
        leg.upper = upper;
        leg.lower = lower;
        leg.right = right;
        leg.l1 = l1;
        leg.l2 = l2;
        // The hinge is the outer tip of the short rigid coxa stub, not the point inside
        // the body. Solving the two-bone chain from there keeps the whole leg outside
        // the torso and makes the hip angle meaningful.
        leg.baseX = hipX;
        leg.baseY = hipY;
        leg.baseZ = hipZ;
        leg.restFoot.set(footX, footY, footZ);
        legs.add(leg);
    }

    protected final void finishSetup() {
        for (ModelPart part : this.root.getAllParts()) {
            if (part == this.root || isLegPart(part)) {
                continue;
            }
            bodyParts.add(part);
            base.put(part, new float[] { part.x, part.y, part.z, part.xRot, part.yRot, part.zRot });
        }
    }

    private boolean isLegPart(ModelPart part) {
        for (Leg leg : legs) {
            if (leg.upper == part || leg.lower == part) {
                return true;
            }
        }
        return false;
    }

    /** Reads the simulated contacts for this render frame. Called from the entity renderer. */
    public final void updateGait(Devourer entity, DevourerRenderState state, float partialTicks) {
        int n = legs.size();
        state.entityId = entity.getId();
        state.debugType = entity.getClass().getSimpleName();
        Smooth smooth = SMOOTHING.computeIfAbsent(entity, e -> new Smooth());

        boolean contactsPublished = false;
        for (int i = 0; i < n; i++) {
            Vector3fc foot = entity.getFootOffset(i);
            if (foot.x() != 0.0F || foot.y() != 0.0F || foot.z() != 0.0F) {
                contactsPublished = true;
                break;
            }
        }
        if (!smooth.started && !contactsPublished) {
            // Just spawned: the server has not published the first foot contacts yet.
            // Render the neutral rest pose instead of folding every leg into the
            // entity origin (the synced default is 0,0,0), which read as a leg twitch.
            state.legCount = 0;
            state.bodyShiftX = 0.0F;
            state.bodyShiftY = 0.0F;
            state.bodyShiftZ = 0.0F;
            state.bodyRoll = 0.0F;
            state.bodyPitch = 0.0F;
            return;
        }

        Vector3fc shift = entity.getBodyShift();
        Vector3fc tilt = entity.getBodyTilt();
        if (!smooth.started) {
            // First real contacts: start directly in that pose. Interpolating from the
            // zero-initialized buffers made the legs sweep out from the body center.
            for (int i = 0; i < n; i++) {
                Vector3fc foot = entity.getFootOffset(i);
                int o = i * 3;
                smooth.cur[o] = foot.x();
                smooth.cur[o + 1] = foot.y();
                smooth.cur[o + 2] = foot.z();
                smooth.prev[o] = foot.x();
                smooth.prev[o + 1] = foot.y();
                smooth.prev[o + 2] = foot.z();
            }
            smooth.curShiftX = smooth.prevShiftX = shift.x();
            smooth.curShiftY = smooth.prevShiftY = shift.y();
            smooth.curShiftZ = smooth.prevShiftZ = shift.z();
            smooth.curRoll = smooth.prevRoll = tilt.x();
            smooth.curPitch = smooth.prevPitch = tilt.y();
            smooth.started = true;
        } else {
            boolean changed = shift.x() != smooth.curShiftX || shift.y() != smooth.curShiftY
                    || shift.z() != smooth.curShiftZ || tilt.x() != smooth.curRoll || tilt.y() != smooth.curPitch;
            if (!changed) {
                for (int i = 0; i < n; i++) {
                    Vector3fc foot = entity.getFootOffset(i);
                    int o = i * 3;
                    if (foot.x() != smooth.cur[o] || foot.y() != smooth.cur[o + 1] || foot.z() != smooth.cur[o + 2]) {
                        changed = true;
                        break;
                    }
                }
            }
            if (changed) {
                System.arraycopy(smooth.cur, 0, smooth.prev, 0, smooth.cur.length);
                smooth.prevShiftX = smooth.curShiftX;
                smooth.prevShiftY = smooth.curShiftY;
                smooth.prevShiftZ = smooth.curShiftZ;
                smooth.prevRoll = smooth.curRoll;
                smooth.prevPitch = smooth.curPitch;
                for (int i = 0; i < n; i++) {
                    Vector3fc foot = entity.getFootOffset(i);
                    int o = i * 3;
                    smooth.cur[o] = foot.x();
                    smooth.cur[o + 1] = foot.y();
                    smooth.cur[o + 2] = foot.z();
                }
                smooth.curShiftX = shift.x();
                smooth.curShiftY = shift.y();
                smooth.curShiftZ = shift.z();
                smooth.curRoll = tilt.x();
                smooth.curPitch = tilt.y();
            }
        }

        float t = Math.clamp(partialTicks, 0.0F, 1.0F);
        float yaw = state.bodyRot * DEG;
        float cos = Mth.cos(yaw);
        float sin = Mth.sin(yaw);
        // The renderer scales the whole model by state.scale; the synced contacts are in
        // world blocks, so convert them back into the model's base-space units first.
        float invScale = 1.0F / Math.max(0.0625F, state.scale);

        for (int i = 0; i < n; i++) {
            int o = i * 3;
            Leg leg = legs.get(i);
            float dx = Mth.lerp(t, smooth.prev[o], smooth.cur[o]);
            float dy = Mth.lerp(t, smooth.prev[o + 1], smooth.cur[o + 1]);
            float dz = Mth.lerp(t, smooth.prev[o + 2], smooth.cur[o + 2]);

            dx *= invScale;
            dy *= invScale;
            dz *= invScale;

            // A stepping foot is allowed well above the hip (it is climbing onto a
            // block); the IK and the minimum-spread clamp below keep that pose
            // natural. Only reject targets that are impossibly far above the body.
            float footY = 24.0F - dy * 16.0F;
            float highestAllowed = leg.baseY - 13.0F;
            if (footY < highestAllowed) {
                footY = highestAllowed;
            }

            // Inverse of the renderer's model -> world transform:
            // world dx = (cos*mx + sin*mz)/16, dz = (sin*mx - cos*mz)/16.
            // The 2x2 matrix [[c, s], [s, -c]] is its own inverse.
            state.legX[i] = (cos * dx + sin * dz) * 16.0F;
            state.legZ[i] = (sin * dx - cos * dz) * 16.0F;
            state.legY[i] = footY;
        }

        float shiftX = Mth.lerp(t, smooth.prevShiftX, smooth.curShiftX) * invScale;
        float shiftY = Mth.lerp(t, smooth.prevShiftY, smooth.curShiftY) * invScale;
        float shiftZ = Mth.lerp(t, smooth.prevShiftZ, smooth.curShiftZ) * invScale;
        state.bodyShiftX = (cos * shiftX + sin * shiftZ) * 16.0F;
        state.bodyShiftZ = (sin * shiftX - cos * shiftZ) * 16.0F;
        state.bodyShiftY = -shiftY * 16.0F;
        state.bodyRoll = Mth.lerp(t, smooth.prevRoll, smooth.curRoll);
        state.bodyPitch = Mth.lerp(t, smooth.prevPitch, smooth.curPitch);
        state.legCount = n;
    }

    @Override
    public void setupAnim(DevourerRenderState state) {
        float age = state.ageInTicks;
        float attack = Math.max(0.0F, Math.min(1.0F, state.attackProgress));
        float bite = (float) Math.sin(attack * Math.PI);

        // No idle body bob: it moved the hips while the feet were planted, so every
        // leg had to absorb a permanent sine wave through the IK. That read as the
        // legs twitching even when the mob was standing still.
        float shiftX = state.bodyShiftX;
        float shiftY = state.bodyShiftY;
        float shiftZ = state.bodyShiftZ;
        float lunge = bite * this.attackLunge();
        float bodyLift = this.bodyYOffset();
        float tilt = bite * this.biteTilt();

        float roll = state.bodyRoll;
        float pitch = state.bodyPitch;
        boolean tilted = Math.abs(roll) > 1.0E-4F || Math.abs(pitch) > 1.0E-4F;
        Quaternionf qBody = this.qBodyScratch;
        if (tilted) {
            qBody.rotationZYX(roll, pitch, 0.0F);
        }
        Vector3f pivot = this.pivotScratch;
        Vector3f pos = this.posScratch;
        Quaternionf qBase = this.qBaseScratch;
        Quaternionf qPart = this.qPartScratch;
        Vector3f euler = this.eulerScratch;

        for (ModelPart part : bodyParts) {
            float[] b = base.get(part);
            pos.set(b[0] + shiftX, b[1] + shiftY - bodyLift, b[2] + shiftZ - lunge);
            if (tilted) {
                pos.sub(pivot).rotate(qBody).add(pivot);
            }
            part.x = pos.x;
            part.y = pos.y;
            part.z = pos.z;
            if (tilted) {
                qBase.rotationZYX(b[5], b[4], b[3] + tilt);
                qPart.set(qBody).mul(qBase);
                this.matrixScratch.rotation(qPart).getEulerAnglesZYX(euler);
                part.setRotation(euler.x, euler.y, euler.z);
            } else {
                part.xRot = b[3] + tilt;
                part.yRot = b[4];
                part.zRot = b[5];
            }
        }

        Vector3f target = this.targetScratch;
        for (int i = 0; i < legs.size(); i++) {
            Leg leg = legs.get(i);
            pos.set(leg.baseX + shiftX, leg.baseY + shiftY - bodyLift, leg.baseZ + shiftZ - lunge);
            if (tilted) {
                pos.sub(pivot).rotate(qBody).add(pivot);
            }
            leg.upper.x = pos.x;
            leg.upper.y = pos.y;
            leg.upper.z = pos.z;

            if (state.legCount > i) {
                target.set(state.legX[i], state.legY[i], state.legZ[i]);
            } else {
                target.set(leg.restFoot);
            }
            solveLeg(leg, target);
        }

        if (DevourerDebug.ENABLED) {
            int tick = (int) age;
            Integer last = RIG_LAST_LOG.get(state.entityId);
            if (last == null || tick - last >= DevourerDebug.WALK_LOG_INTERVAL) {
                RIG_LAST_LOG.put(state.entityId, tick);
                StringBuilder line = new StringBuilder(900);
                line.append("t=").append(tick)
                        .append(" id=").append(state.entityId)
                        .append(" ").append(state.debugType)
                        .append(" shift=").append(vec(state.bodyShiftX, state.bodyShiftY, state.bodyShiftZ))
                        .append(" roll=").append(f(state.bodyRoll))
                        .append(" pitch=").append(f(state.bodyPitch));
                for (int i = 0; i < legs.size(); i++) {
                    Leg leg = legs.get(i);
                    line.append(" L").append(i)
                            .append(" tgt=").append(vec(state.legX[i], state.legY[i], state.legZ[i]))
                            .append(" up=").append(vec(leg.upper.xRot, leg.upper.yRot, leg.upper.zRot))
                            .append(" low=").append(vec(leg.lower.xRot, leg.lower.yRot, leg.lower.zRot));
                }
                DevourerDebug.log("RIG", line.toString());
            }
        }
    }

    /**
     * Two-bone IK with an articulated knee.
     *
     * <p>Two constraints make the leg look like a leg instead of a folded pocket
     * knife: the foot must stay horizontally away from the hip, and the knee is
     * chosen on the outward/upward side of the hip-foot line. A raised knee is
     * perfectly natural for a climbing spider; a knee pointing inward under the
     * torso is not.</p>
     */
    private void solveLeg(Leg leg, Vector3f target) {
        Vector3f shoulder = this.shoulderScratch.set(leg.upper.x, leg.upper.y, leg.upper.z);
        float side = leg.right ? 1.0F : -1.0F;
        Vector3f restDir = this.restDirScratch.set(side, 0.0F, 0.0F);

        // Keep the foot outside the hip, even if smoothing/teleporting ever hands
        // the renderer a target under the torso. This is the last line of defence
        // against the old "legs folded under the body" pose.
        final float minSpread = 6.0F;
        Vector3f v = this.vScratch.set(target).sub(shoulder);
        float horiz = (float) Math.sqrt(v.x * v.x + v.z * v.z);
        if (horiz < minSpread) {
            float nx;
            float nz;
            if (horiz > 1.0E-4F) {
                nx = v.x / horiz;
                nz = v.z / horiz;
                if (nx * side < 0.0F) {
                    nx = side;
                    nz = 0.0F;
                }
            } else {
                nx = side;
                nz = 0.0F;
            }
            target.x = shoulder.x + nx * minSpread;
            target.z = shoulder.z + nz * minSpread;
            v.set(target).sub(shoulder);
        }

        // A contact may climb above the hip, but not to absurd heights.
        target.y = Math.clamp(target.y, shoulder.y - 13.0F, shoulder.y + 22.0F);
        v.set(target).sub(shoulder);

        float d = v.length();
        float l1 = leg.l1;
        float l2 = leg.l2;
        float max = (l1 + l2) * 0.995F;
        float min = Math.abs(l1 - l2) + 0.01F;
        if (d > max) {
            v.mul(max / d);
            d = max;
        } else if (d < min) {
            if (d < 0.001F) {
                v.set(restDir);
            } else {
                v.mul(min / d);
            }
            d = min;
        }

        Vector3f dir = this.dirScratch.set(v).normalize();

        // Knee circle: all points at distance l1 from the hip and l2 from the foot.
        float along = (l1 * l1 + d * d - l2 * l2) / (2.0F * d);
        float radius = (float) Math.sqrt(Math.max(0.0F, l1 * l1 - along * along));
        Vector3f center = this.centerScratch.set(shoulder).add(this.boneScratch.set(dir).mul(along));

        // Pole = outward + up (model y points down). Project it on the IK circle.
        // This stays stable for feet above the hip, where the old "up" pole
        // flipped to the wrong side of the leg.
        Vector3f pole = this.poleScratch.set(side, -1.0F, 0.0F);
        Vector3f perp = this.perpScratch.set(pole).sub(this.kneeScratch.set(dir).mul(pole.dot(dir)));
        // Use the fallback well before the projection becomes singular. A nearly
        // parallel pole makes the knee side extremely sensitive to one-tick target
        // changes, which reads in game as the leg twitching.
        if (perp.lengthSquared() < 0.02F) {
            pole.set(side, 0.0F, 0.0F);
            perp.set(pole).sub(this.kneeScratch.set(dir).mul(pole.dot(dir)));
            if (perp.lengthSquared() < 1.0E-6F) {
                perp.set(dir.z, 0.0F, -dir.x);
            }
        }
        perp.normalize();

        Vector3f knee = this.kneeScratch.set(center).add(this.boneScratch.set(perp).mul(radius));
        Vector3f bone = this.boneScratch.set(knee).sub(shoulder).normalize();
        Vector3f lowerDir = this.lowerDirScratch.set(target).sub(knee).normalize();

        Quaternionf qUpper = this.qUpperScratch.rotationTo(restDir, bone);
        Quaternionf qLowerWorld = this.qLowerWorldScratch.rotationTo(restDir, lowerDir);
        Quaternionf qLower = this.qLowerScratch.set(qUpper).conjugate().mul(qLowerWorld);

        setPartRotation(leg.upper, qUpper);
        setPartRotation(leg.lower, qLower);
    }

    private void setPartRotation(ModelPart part, Quaternionf q) {
        this.matrixScratch.rotation(q);
        setEulerZYX(part, this.matrixScratch);
    }

    /**
     * ZYX Euler decomposition with a working gimbal-lock branch. JOML's
     * {@code Matrix3f.getEulerAnglesZYX} drops the roll at yaw +/-90 degrees, which
     * could snap a leg (or the excavator arm) to a wrong orientation when its bone
     * direction crossed that plane.
     */
    protected static void setEulerZYX(ModelPart part, Matrix3f m) {
        // JOML's Matrix3f.get(column, row) is column-major; rXY below use math
        // (row X, column Y) indices.
        float r20 = m.get(0, 2);
        float r21 = m.get(1, 2);
        float r22 = m.get(2, 2);
        float r10 = m.get(0, 1);
        float r00 = m.get(0, 0);
        float r12 = m.get(2, 1);
        float r11 = m.get(1, 1);
        float y = (float) Math.asin(Math.max(-1.0F, Math.min(1.0F, -r20)));
        // cos(y) taken from the first column: at exact gimbal lock r20 alone can
        // round to 0.99999994 (suggesting a non-zero cos) while r21/r22 have already
        // lost all meaningful precision.
        float cosY = (float) Math.sqrt(r00 * r00 + r10 * r10);
        float x;
        float z;
        if (cosY > 1.0E-5F) {
            x = (float) Math.atan2(r21, r22);
            z = (float) Math.atan2(r10, r00);
        } else {
            // Gimbal lock (pitch +/-90 deg): z is free, so keep z = 0 and recover the
            // combined roll from the remaining matrix entries. Using this branch only
            // for true gimbal lock keeps the full roll everywhere else.
            x = (float) Math.atan2(-r12, r11);
            z = 0.0F;
        }
        part.setRotation(x, y, z);
    }

    private static String vec(float x, float y, float z) {
        return "(" + f(x) + "," + f(y) + "," + f(z) + ")";
    }

    private static String f(float value) {
        return String.format(java.util.Locale.ROOT, "%.3f", value);
    }
}




