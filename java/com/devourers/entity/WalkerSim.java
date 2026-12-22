package com.devourers.entity;

import com.devourers.DevourerDebug;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * A tiny walking-robot simulator, one instance per devourer.
 *
 * <p>It is deliberately written the way legged-robot test rigs work:</p>
 * <ul>
 *   <li>the body is a rigid point mass with momentum,</li>
 *   <li>gravity acts on the body every tick when no foot can carry it,</li>
 *   <li>a planted foot is a fixed contact point in the world and its leg is a
 *       spring/damper actuator that pushes and steers the body,</li>
 *   <li>a foot is only lifted when the remaining contacts can still carry the
 *       body, so the mob never floats over air,</li>
 *   <li>footholds are chosen <em>ahead</em> of the body, so the legs pull the
 *       body forward instead of being dragged under it.</li>
 * </ul>
 *
 * <p>The body height is driven by the contacts, not by Minecraft's auto-step.
 * When a foot commits to a step, the body starts to climb or descend towards
 * that foothold while the leg is still in the air. This is the simplified
 * version of a walking robot's body-height controller: the legs carry the
 * body, the block collision only stops the torso.</p>
 */
final class WalkerSim {
    private static final float DEG = (float) (Math.PI / 180.0);

    private static final int STEP_TICKS = 8;
    private static final double STEP_ARC = 0.20;
    /**
     * How many ticks of travel a footstep is planted ahead of the body. A giant
     * spends several ticks spanning the next stair with its long legs, so the
     * lead has to clear the torso even on the large variants.
     */
    private static final double LEAD_TICKS = 9.0;
    private static final double STEP_TRIGGER = 0.50;
    private static final double MAX_SPEED = 0.095;
    private static final int MIN_STANCE = 4;
    private static final int MAX_SWING = 4;
    private static final int PLANT_COOLDOWN = 2;
    /** Foot positions are slightly wider than the raw model pose on purpose. */
    private static final double STANCE_SCALE = 1.0;
    /** Fraction of the two-bone length a planned foothold may use. */
    private static final double LEG_EXTENSION = 0.98;
    /** Fraction of the two-bone length a planted contact may use before release. */
    private static final double CONTACT_EXTENSION = 0.995;
    private static final double MIN_HIP_SPREAD = 0.25;

    /** Body climbing speed in blocks per tick per unit of scale. */
    private static final double CLIMB_SPEED = 0.075;
    /** Body lowering speed in blocks per tick per unit of scale. */
    private static final double DESCEND_SPEED = 0.095;
    /** Deepest step a leg is allowed to commit to, in blocks per unit of scale. */
    private static final double MAX_STEP_DOWN = 1.2;
    /** How long a swing may wait for a descending body to bring the ground closer. */
    private static final int MAX_STEP_HOLD = 16;
    /** Vertical difference that counts as a real step (scaled by sqrt(scale)). */
    private static final double MODE_EPS = 0.15;
    /** Vertical difference that forces a planted foot to step (scaled by sqrt(scale)). */
    private static final double FORCE_STEP = 0.30;
    /** When all planted feet are this level, the height controller returns to neutral. */
    private static final double LEVEL_EPS = 0.08;
    /** A dangling foot this close to a reachable surface is planted immediately. */
    private static final double CATCH_DROP = 0.40;

    private static final int MODE_LEVEL = 0;
    private static final int MODE_CLIMB = 1;
    private static final int MODE_DESCEND = 2;

    /** Candidate fractions tried (from the wish point back toward the body) when searching a foothold. */
    private static final double[] FOOTING_FRACTIONS = {1.0, 0.8, 0.6, 0.45, 0.3};

    private final Devourer mob;
    private final float[] layout;
    private final int legs;
    private final double scale;
    private final BlockPos.MutableBlockPos groundProbePos = new BlockPos.MutableBlockPos();
    private final BlockPos.MutableBlockPos bodyProbePos = new BlockPos.MutableBlockPos();
    private final int stepTicks;
    private final int plantCooldown;
    private final double stepArc;
    private final double stepTrigger;
    private final double maxSpeed;

    private final double hipXModel;
    private final double hipHeight;
    private final double legReach;
    private final double extendedReach;
    private final double contactReach;
    private final double maxFootRise;
    private final double maxFootDrop;
    private final double maxStepDown;
    private final double minFootRadius;
    private final double minHipSpread;
    private final double climbSpeed;
    private final double descendSpeed;
    private final double heightEps;
    private final double forceStep;
    private final double catchDrop;
    private final double reachUp;

    /** Neutral foot offsets, relative to the body. */
    private final double[] ox;
    private final double[] oz;
    /** Hip hinge offsets, relative to the body. */
    private final double[] hx;
    private final double[] hz;
    private final double[] fx;
    private final double[] fy;
    private final double[] fz;
    private final double[] fromX;
    private final double[] fromY;
    private final double[] fromZ;
    private final double[] toX;
    private final double[] toY;
    private final double[] toZ;
    private final int[] stepTick;
    private final int[] cooldown;
    private final boolean[] planted;
    private final int[] swingDuration;
    private final boolean[] turningSwing;

    private boolean ready;
    private int heightMode = MODE_LEVEL;
    private int heightLatchTicks;
    private boolean peerBlockedThisTick;
    private double bodyTargetY;
    private double shiftX;
    private double shiftZ;
    private double sag;
    private double roll;
    private double pitch;
    private Vec3 debugWish = Vec3.ZERO;
    private double debugControl;
    private int debugSupports;
    private Vec3 lastBody = Vec3.ZERO;
    private int lastFoot = 1;
    private int sinceStep;
    private double lastBodyYaw;
    private double yawRate;
    private double footingX;
    private double footingZ;
    private int stuckTicks;
    private int blockedTicks;
    private int detourTicks;
    private int detourSign = 1;
    private int detourCount;
    private int lastStepSoundTick = -100;
    private int leapTicks;
    private int jumpCooldown;
    private double leapDirX;
    private double leapDirZ;

    WalkerSim(Devourer mob, float[] layout, float hipHeightModel, float legLengthModel, float hipWidthModel) {
        this.mob = mob;
        this.hipXModel = hipWidthModel;
        this.layout = layout;
        this.legs = layout.length / 3;
        if (this.legs > Devourer.LEG_COUNT) {
            throw new IllegalArgumentException(
                    "Devourer leg layout has " + this.legs + " legs, max is " + Devourer.LEG_COUNT);
        }
        this.scale = Math.max(0.0625, mob.getScale());
        this.stepTicks = Math.max(4, Math.round(STEP_TICKS * (float) Math.sqrt(this.scale)));
        this.plantCooldown = Math.max(2, Math.round(PLANT_COOLDOWN * (float) Math.sqrt(this.scale)));
        this.stepArc = STEP_ARC * this.scale;
        this.stepTrigger = STEP_TRIGGER * this.scale;
        this.maxSpeed = MAX_SPEED * this.scale;

        this.hipHeight = hipHeightModel / 16.0 * this.scale;
        this.legReach = legLengthModel / 16.0 * this.scale;
        this.extendedReach = this.legReach * LEG_EXTENSION;
        this.contactReach = this.legReach * CONTACT_EXTENSION;
        this.maxFootRise = this.hipHeight + this.extendedReach;
        this.maxFootDrop = Math.max(0.20 * this.scale, this.legReach - this.hipHeight);
        this.maxStepDown = MAX_STEP_DOWN * this.scale;
        this.minHipSpread = MIN_HIP_SPREAD * this.scale;
        // Keep the foot outside the hip but allow it to tuck onto narrow ledges or
        // the top of a block under the torso. The old 1.55/0.40 limits made the
        // feet hang in air there and left the body resting on its collision box.
        this.minFootRadius = Math.max(this.mob.minFootRadiusModel() * this.scale,
                (this.hipXModel / 16.0 + MIN_HIP_SPREAD) * this.scale);
        // Vertical step sizes are measured in world blocks, so a 1-block stair is
        // small for a 4x giant. Scaling the body speed with sqrt(scale) keeps the
        // climb visible instead of snapping the giant up in two ticks.
        double verticalScale = Math.sqrt(this.scale);
        this.climbSpeed = CLIMB_SPEED * verticalScale;
        this.descendSpeed = DESCEND_SPEED * verticalScale;
        this.heightEps = MODE_EPS * Math.sqrt(this.scale);
        this.forceStep = FORCE_STEP * Math.sqrt(this.scale);
        this.catchDrop = CATCH_DROP * Math.sqrt(this.scale);
        this.reachUp = this.maxFootRise;

        this.ox = new double[this.legs];
        this.oz = new double[this.legs];
        this.hx = new double[this.legs];
        this.hz = new double[this.legs];
        this.fx = new double[this.legs];
        this.fy = new double[this.legs];
        this.fz = new double[this.legs];
        this.fromX = new double[this.legs];
        this.fromY = new double[this.legs];
        this.fromZ = new double[this.legs];
        this.toX = new double[this.legs];
        this.toY = new double[this.legs];
        this.toZ = new double[this.legs];
        this.stepTick = new int[this.legs];
        this.cooldown = new int[this.legs];
        this.planted = new boolean[this.legs];
        this.swingDuration = new int[this.legs];
        this.turningSwing = new boolean[this.legs];
    }

    void invalidate() {
        this.ready = false;
    }

    void simulate(Vec3 input) {
        if (!this.ready || this.mob.position().distanceToSqr(this.lastBody) > 36.0) {
            this.reset();
        }
        this.lastBody = this.mob.position();

        double newBodyYaw = this.mob.yBodyRot;
        this.yawRate = Mth.wrapDegrees(newBodyYaw - this.lastBodyYaw);
        this.lastBodyYaw = newBodyYaw;
        boolean turning = Math.abs(this.yawRate) > 0.6;

        float bodyYaw = this.mob.yBodyRot * DEG;
        float cos = Mth.cos(bodyYaw);
        float sin = Mth.sin(bodyYaw);
        this.updateLegOffsets(cos, sin);

        // What the brain wants to do this tick, expressed as a world velocity.
        Vec3 wish = this.wishVelocity(input);
        if (this.mob.holdingPosition()) {
            wish = Vec3.ZERO;
        } else {
            wish = this.pursuitWish(wish);
        }
        if (this.blockedTicks > 0) {
            // A big body can spend a long time pressed into a fence or a wall.
            // Let the legs settle for a moment instead of cycling in place; the
            // navigation gets another chance when the block expires.
            this.blockedTicks--;
            wish = Vec3.ZERO;
        }
        if (this.detourTicks > 0) {
            this.detourTicks--;
        }
        if (this.jumpCooldown > 0) {
            this.jumpCooldown--;
        }
        this.debugWish = wish;

        for (int i = 0; i < this.legs; i++) {
            if (this.cooldown[i] > 0) {
                this.cooldown[i]--;
            }
            if (this.stepTick[i] >= 0) {
                this.advanceSwing(i);
            } else if (this.planted[i]) {
                this.revalidateContact(i);
            }

            if (!this.planted[i] && this.stepTick[i] < 0) {
                this.fallOrCatch(i);
            }
        }

        int stance = this.countStance();
        int stable = this.stableStance();
        int swinging = this.countSwinging();
        int dangling = this.countDangling();
        if (this.sinceStep > 0) {
            this.sinceStep--;
        }
        // "Stable" means at least two planted feet on each side, counted in pairs.
        // Four feet all on one side are not a stance: the body would simply tip over.
        // There is deliberately no onGround fallback here - a giant whose feet all
        // hang over air is unstable until it finds a contact, not instantly supported.
        int maxSwingNow = turning ? 4 : MAX_SWING;
        boolean idle = wish.lengthSqr() < 1.0E-6;
        boolean idleAndLevel = idle && dangling == 0 && this.heightMode == MODE_LEVEL;
        // Standing still but rotating the body to face a moving target must also be
        // allowed to re-plant its feet. Without this the planted feet stayed welded
        // to the old heading while the torso rotated, the IK twisted the legs until
        // the contacts reached their limit, and then they snapped to the new spot in
        // a visible twitch. Turning in place takes ordinary short steps instead.
        boolean turningInPlace = idle && turning && dangling == 0;
        if ((!idleAndLevel || turningInPlace) && (stable >= MIN_STANCE || dangling > 0)
                && swinging < maxSwingNow && this.sinceStep == 0) {
            this.tryStartStep(wish, stance, turning);
            stance = this.countStance();
            stable = this.stableStance();
        }

        this.driveBody(wish, stable);
        this.updateHeightMode();
        this.updateStuckState(wish);
        if (this.leapTicks > 0) {
            this.leapTicks--;
            if (this.mob.onGround()) {
                this.leapTicks = 0;
            }
        }
        this.updateWeight(stable);
        this.publishFeet();
        this.publishDebug(stance, stable, swinging);
    }

    /**
     * Water/lava pose: no ground contacts, just a slow alternating paddle around
     * the neutral leg layout with the torso level. Called every wet tick while
     * vanilla handles buoyancy and swimming.
     */
    void simulateWater() {
        this.ready = false;
        float bodyYaw = this.mob.yBodyRot * DEG;
        float cos = Mth.cos(bodyYaw);
        float sin = Mth.sin(bodyYaw);
        double age = this.mob.tickCount;
        for (int i = 0; i < this.legs; i++) {
            float mx = this.layout[i * 3];
            float mz = this.layout[i * 3 + 2];
            // Model -> world must match LivingEntityRenderer's transform
            // (rotateY(180 - bodyYaw) applied after scale(-1,-1,1)):
            // dx = (cos*mx + sin*mz)/16, dz = (sin*mx - cos*mz)/16.
            double ox = (cos * mx + sin * mz) / 16.0 * STANCE_SCALE * this.scale;
            double oz = (sin * mx - cos * mz) / 16.0 * STANCE_SCALE * this.scale;
            double phase = age * 0.24 + i * 1.27;
            double kick = Math.sin(phase);
            double reach = 0.90 + 0.12 * kick;
            double fy = (-0.10 + 0.10 * Math.sin(phase + 1.1)) * this.scale;
            this.mob.setFootData(i, ox * reach, fy, oz * reach);
        }
        this.mob.setBodyShiftData(0.0F, 0.0F, 0.0F);
        this.mob.setBodyTiltData(0.0F, 0.0F);
    }

    // ---------------------------------------------------------------------
    // Legs
    // ---------------------------------------------------------------------

    private void updateLegOffsets(float cos, float sin) {
        for (int i = 0; i < this.legs; i++) {
            float mx = this.layout[i * 3];
            float mz = this.layout[i * 3 + 2];
            // Same convention as the renderer (see simulateWater): model +X/+Z -> world.
            this.ox[i] = (cos * mx + sin * mz) / 16.0 * STANCE_SCALE * this.scale;
            this.oz[i] = (sin * mx - cos * mz) / 16.0 * STANCE_SCALE * this.scale;

            double hipAbs = this.hipXModel;
            float hipX = mx >= 0.0F ? (float) hipAbs : (float) -hipAbs;
            this.hx[i] = (cos * hipX + sin * mz) / 16.0 * this.scale;
            this.hz[i] = (sin * hipX - cos * mz) / 16.0 * this.scale;
        }
    }

    private void advanceSwing(int i) {
        this.stepTick[i]++;
        int duration = Math.max(1, this.swingDuration[i]);

        double ground = this.groundAt(this.toX[i], this.toZ[i]);
        if (!Double.isNaN(ground) && Math.abs(ground - this.toY[i]) <= 0.6) {
            this.toY[i] = ground;
        }

        float t = this.stepTick[i] / (float) duration;
        if (t >= 1.0F) {
            double groundNow = this.groundAt(this.toX[i], this.toZ[i]);
            boolean canPlant = !Double.isNaN(groundNow)
                    && Math.abs(groundNow - this.toY[i]) <= 0.6
                    && this.contactReachable(i, this.toX[i], this.toY[i], this.toZ[i]);
            if (canPlant) {
                this.plant(i);
                return;
            }
            // Only a planned step down has a reason to wait at the target while the
            // body lowers. Any other miss (body turned/moved away, or climbed above
            // the target) should release the leg immediately; freezing it extended
            // for 16 ticks and then snapping it back reads as leg tap-dancing.
            boolean waitingToDescend = this.toY[i] < this.mob.getY() - this.heightEps
                    && this.heightMode == MODE_DESCEND;
            if (waitingToDescend && this.stepTick[i] <= duration + MAX_STEP_HOLD) {
                this.fx[i] = this.toX[i];
                this.fy[i] = this.toY[i];
                this.fz[i] = this.toZ[i];
                return;
            }
            this.abortSwing(i);
            return;
        }

        float eased = t * t * (3.0F - 2.0F * t);
        double rise = Math.abs(this.toY[i] - this.fromY[i]);
        double arc = Math.max(this.stepArc, rise * 0.55 + 0.05 * this.scale);
        this.fx[i] = this.fromX[i] + (this.toX[i] - this.fromX[i]) * eased;
        this.fy[i] = this.fromY[i] + (this.toY[i] - this.fromY[i]) * eased
                + Math.sin(Math.PI * t) * arc;
        this.fz[i] = this.fromZ[i] + (this.toZ[i] - this.fromZ[i]) * eased;
    }

    private void plant(int i) {
        this.stepTick[i] = -1;
        this.planted[i] = true;
        this.fx[i] = this.toX[i];
        this.fy[i] = this.toY[i];
        this.fz[i] = this.toZ[i];
        this.cooldown[i] = this.turningSwing[i] ? 1 : this.plantCooldown;
        this.playFootstep(i);
        if (DevourerDebug.ENABLED) {
            DevourerDebug.log("LEG", "t=" + this.mob.tickCount
                    + " id=" + this.mob.getId()
                    + " leg=" + i
                    + " event=PLANT"
                    + " at=" + v(this.fx[i], this.fy[i], this.fz[i]));
        }
    }

    /** Block-material step sound when a foot plants, throttled so 8 legs do not spam it. */
    private void playFootstep(int leg) {
        Level level = this.mob.level();
        if (level.isClientSide()) {
            return;
        }
        if (this.mob.tickCount - this.lastStepSoundTick < 3) {
            return;
        }
        this.lastStepSoundTick = this.mob.tickCount;
        BlockPos pos = new BlockPos(
                Mth.floor(this.fx[leg]),
                Mth.floor(this.fy[leg] - 0.2D),
                Mth.floor(this.fz[leg]));
        BlockState state = level.getBlockState(pos);
        float volume = Math.min(0.55F, 0.20F * (float) Math.sqrt(this.scale));
        float pitch = Math.max(0.55F, 0.95F - 0.09F * (float) Math.sqrt(this.scale))
                + (this.mob.getRandom().nextFloat() - 0.5F) * 0.12F;
        state.playStepSound(level, pos, this.mob, volume, pitch);
    }

    private void abortSwing(int i) {
        this.stepTick[i] = -1;
        this.planted[i] = false;
        // Do not immediately retry the same impossible swing every two ticks: that
        // reads in game as the leg twitching forever against a ledge.
        this.cooldown[i] = Math.max(this.plantCooldown, Math.round(12 * (float) Math.sqrt(this.scale)));
        if (DevourerDebug.ENABLED) {
            DevourerDebug.log("LEG", "t=" + this.mob.tickCount
                    + " id=" + this.mob.getId()
                    + " leg=" + i
                    + " event=ABORT"
                    + " at=" + v(this.fx[i], this.fy[i], this.fz[i]));
        }
    }

    private void revalidateContact(int i) {
        double ground = this.groundAt(this.fx[i], this.fz[i]);
        if (!Double.isNaN(ground) && Math.abs(ground - this.fy[i]) <= 0.6) {
            // The contact is still there: the foot is welded to the block top.
            this.fy[i] = ground;
        } else {
            this.planted[i] = false;
            return;
        }
        if (!this.contactReachable(i, this.fx[i], this.fy[i], this.fz[i])) {
            // The body has moved too far away from the contact. Release it instead
            // of letting the renderer bend the leg into the torso.
            this.planted[i] = false;
        }
    }

    private void fallOrCatch(int i) {
        // A loose foot swings back under its hip instead of staying frozen at a
        // stale world contact while the body walks away. Without this the IK clamps
        // the leg into a long stretched spike, or several loose legs bunch up under
        // the torso and tap in place.
        double hangX = this.mob.getX() + this.ox[i] * 0.95;
        double hangZ = this.mob.getZ() + this.oz[i] * 0.95;
        this.fx[i] += (hangX - this.fx[i]) * 0.25;
        this.fz[i] += (hangZ - this.fz[i]) * 0.25;
        double ground = this.findFooting(i, this.fx[i], this.fz[i], false);
        if (!Double.isNaN(ground) && Math.abs(this.fy[i] - ground) <= this.catchDrop) {
            this.fx[i] = this.footingX;
            this.fz[i] = this.footingZ;
            this.fy[i] = ground;
            this.planted[i] = true;
            return;
        }

        // Dangling legs hang below the hip at a natural extension. They follow the
        // body vertically, so when the body drops the leg is already reaching down
        // and can catch the next surface.
        double hang = this.mob.getY() - this.maxFootDrop * 0.75;
        double lower = this.mob.getY() - this.maxFootDrop;
        double upper = this.mob.getY() + this.maxFootRise;
        this.fy[i] = Math.clamp(this.fy[i] + (hang - this.fy[i]) * 0.25, lower, upper);
    }

    /**
     * A planned step down is only useful if the body's collision core can actually
     * lower far enough for the foot to reach the target. On a terrace edge the core
     * can still overlap the upper block while a loose leg hangs over the lower one;
     * trying to swing down there just holds, aborts and repeats (leg tap-dancing).
     */
    private boolean canDescendToTarget(int leg, double x, double ground, double z) {
        double hipX = this.mob.getX() + this.hx[leg];
        double hipZ = this.mob.getZ() + this.hz[leg];
        double hdx = x - hipX;
        double hdz = z - hipZ;
        double horizontal2 = hdx * hdx + hdz * hdz;
        if (horizontal2 >= this.contactReach * this.contactReach) {
            return false;
        }
        double maxBodyY = ground - this.hipHeight
                + Math.sqrt(this.contactReach * this.contactReach - horizontal2);
        double floor = this.bodyFloorY();
        return Double.isNaN(floor) || floor <= maxBodyY + 0.02;
    }

    private void tryStartStep(Vec3 wish, int stance, boolean turning) {
        int preferredSide = 1 - (this.lastFoot & 1);
        int best = -1;
        double bestScore = Double.NEGATIVE_INFINITY;
        double bestGround = Double.NaN;
        double bestX = 0.0;
        double bestZ = 0.0;
        int stable = this.stableStance();

        // Keep the stance symmetric: a step may only lift a leg if its side keeps at
        // least two planted feet, and at most two legs per side swing at a time. With
        // eight legs that is the classic tetrapod gait: four supports, two per side.
        int minPlantedPerSide = MIN_STANCE / 2;
        int maxSwingPerSide = 2;

        // During a turn the body keeps rotating while the foot is in the air. Aim at
        // where the body will point when the foot lands, not where it points now.
        // The lead must use the actual (shorter) turning swing duration and be capped:
        // an oversized lead swings the foot across the step edge, where it misses and
        // has to abort, which reads as rapid in-place leg tapping.
        int plannedSwingTicks = turning ? Math.max(4, this.stepTicks / 2) : this.stepTicks;
        double leadDegrees = turning
                ? Math.clamp(this.yawRate * plannedSwingTicks * 0.55, -22.0, 22.0)
                : 0.0;
        float predictedYaw = (float) ((this.mob.yBodyRot + leadDegrees) * DEG);
        float cosP = Mth.cos(predictedYaw);
        float sinP = Mth.sin(predictedYaw);

        for (int i = 0; i < this.legs; i++) {
            boolean isPlanted = this.planted[i];
            if (this.stepTick[i] >= 0 || this.cooldown[i] > 0) {
                continue;
            }
            if (isPlanted) {
                if (stable < MIN_STANCE) {
                    continue;
                }
                int side = i & 1;
                int plantedOnSide = this.countPlantedSide(side);
                // Normally keep two planted legs per side, so stepping drops the
                // stance from 5+ to 4. If only 4 planted legs are left (2 per side),
                // allow lifting one anyway; otherwise the walker freezes forever as
                // soon as any other legs dangle over a step.
                boolean tightStance = stance == MIN_STANCE && stable == MIN_STANCE;
                if (plantedOnSide < minPlantedPerSide
                        || (!tightStance && plantedOnSide <= minPlantedPerSide)) {
                    continue;
                }
                if (this.countSwingSide(side) >= maxSwingPerSide) {
                    continue;
                }
            }

            double pox = (cosP * this.layout[i * 3] + sinP * this.layout[i * 3 + 2])
                    / 16.0 * STANCE_SCALE * this.scale;
            double poz = (sinP * this.layout[i * 3] - cosP * this.layout[i * 3 + 2])
                    / 16.0 * STANCE_SCALE * this.scale;
            double idealX = this.mob.getX() + pox + wish.x * LEAD_TICKS;
            double idealZ = this.mob.getZ() + poz + wish.z * LEAD_TICKS;

            // Loose legs may plan a step down too, but only when the body core can
            // actually descend to meet the target (see canDescendToTarget).
            double ground = this.findFooting(i, idealX, idealZ, true);
            if (Double.isNaN(ground)) {
                continue;
            }

            double targetX = this.footingX;
            double targetZ = this.footingZ;
            if (ground < this.mob.getY() - this.heightEps) {
                // While climbing, the height latch will not lower the body: planning a
                // step down just holds/swings at an unreachable lower block and aborts.
                // Loose feet can hang until the body clears the step and find upper ground.
                if (this.heightMode == MODE_CLIMB
                        || !this.canDescendToTarget(i, targetX, ground, targetZ)) {
                    continue;
                }
            }
            double score;
            if (!isPlanted) {
                // A foot that lost its contact does not reduce the support, so it can
                // always try to recover, even while the body is down to two legs.
                score = 200.0 + Math.hypot(this.fx[i] - targetX, this.fz[i] - targetZ);
            } else {
                double err = Math.hypot(this.fx[i] - targetX, this.fz[i] - targetZ);
                double targetDelta = ground - this.fy[i];
                boolean forced = !this.contactReachable(i, this.fx[i], this.fy[i], this.fz[i])
                        || Math.abs(targetDelta) > this.forceStep;
                if (!forced && err < (turning ? this.stepTrigger * 0.55 : this.stepTrigger)) {
                    continue;
                }
                score = forced
                        ? 100.0 + Math.abs(targetDelta) + err * 0.1
                        : err + ((i & 1) == preferredSide ? 0.25 : 0.0);
            }

            if (score > bestScore) {
                bestScore = score;
                best = i;
                bestGround = ground;
                bestX = targetX;
                bestZ = targetZ;
            }
        }
        if (best < 0) {
            return;
        }

        this.stepTick[best] = 0;
        this.planted[best] = false;
        this.fromX[best] = this.fx[best];
        this.fromY[best] = this.fy[best];
        this.fromZ[best] = this.fz[best];
        this.toX[best] = bestX;
        this.toY[best] = bestGround;
        this.toZ[best] = bestZ;
        this.swingDuration[best] = plannedSwingTicks;
        this.turningSwing[best] = turning;
        this.lastFoot = best;
        this.sinceStep = turning ? 1 : 2;

        // Height mode is a latch, not a per-step choice. While the body is climbing
        // onto a step, the other side's feet still walk on the lower level and their
        // in-place steps must not flip the body back into descent (and vice versa).
        // A real reversal starts once the feet have levelled out and the mode resets.
        double delta = bestGround - this.mob.getY();
        if (delta > this.heightEps) {
            if (this.heightMode != MODE_DESCEND) {
                if (this.heightMode != MODE_CLIMB) {
                    this.heightLatchTicks = 0;
                }
                this.heightMode = MODE_CLIMB;
            }
        } else if (delta < -this.heightEps) {
            if (this.heightMode != MODE_CLIMB) {
                if (this.heightMode != MODE_DESCEND) {
                    this.heightLatchTicks = 0;
                }
                this.heightMode = MODE_DESCEND;
            }
        }

        if (DevourerDebug.ENABLED) {
            DevourerDebug.log("LEG", "t=" + this.mob.tickCount
                    + " id=" + this.mob.getId()
                    + " leg=" + best
                    + " event=STEP"
                    + " from=" + v(this.fromX[best], this.fromY[best], this.fromZ[best])
                    + " to=" + v(this.toX[best], this.toY[best], this.toZ[best])
                    + " stance=" + stance
                    + " mode=" + this.heightMode);
        }
    }

    private int countStance() {
        int n = 0;
        for (int i = 0; i < this.legs; i++) {
            if (this.planted[i] && this.stepTick[i] < 0) {
                n++;
            }
        }
        return n;
    }

    private int countSwinging() {
        int n = 0;
        for (int i = 0; i < this.legs; i++) {
            if (this.stepTick[i] >= 0) {
                n++;
            }
        }
        return n;
    }

    private int countDangling() {
        int n = 0;
        for (int i = 0; i < this.legs; i++) {
            if (!this.planted[i] && this.stepTick[i] < 0) {
                n++;
            }
        }
        return n;
    }

    /** Planted feet on one side. Layout order alternates right/left, so parity is the side. */
    private int countPlantedSide(int parity) {
        int n = 0;
        for (int i = parity; i < this.legs; i += 2) {
            if (this.planted[i] && this.stepTick[i] < 0) {
                n++;
            }
        }
        return n;
    }

    private int countSwingSide(int parity) {
        int n = 0;
        for (int i = parity; i < this.legs; i += 2) {
            if (this.stepTick[i] >= 0) {
                n++;
            }
        }
        return n;
    }

    /**
     * Supports that actually form a stance: matched pairs, two per side. Four planted
     * legs on one side and none on the other count as zero stable supports.
     */
    private int stableStance() {
        return 2 * Math.min(this.countPlantedSide(1), this.countPlantedSide(0));
    }

    // ---------------------------------------------------------------------
    // Body
    // ---------------------------------------------------------------------

    private void driveBody(Vec3 wish, int stance) {
        double supportX = 0.0;
        double supportZ = 0.0;
        int supports = 0;
        for (int i = 0; i < this.legs; i++) {
            if (this.planted[i] && this.stepTick[i] < 0) {
                supportX += this.fx[i] - this.ox[i];
                supportZ += this.fz[i] - this.oz[i];
                supports++;
            }
        }
        if (supports > 0) {
            supportX /= supports;
            supportZ /= supports;
        }

        boolean wantsToMove = wish.lengthSqr() > 1.0E-4;
        double control = stance >= 6 ? 1.0 : stance >= 4 ? 0.6 : stance >= 2 ? 0.22 : 0.0;
        // At a roof edge a giant can end up with three feet on one side and the
        // other five dangling over the drop. That is not "stable" in the tetrapod
        // sense, but freezing with zero control leaves it posing forever. Let it
        // scramble toward the target and walk/fall off the ledge.
        // The same fallback applies with zero planted feet at all (e.g. a giant
        // whose wide stance does not fit on a roof): crawl on the collision core
        // toward the goal instead of standing frozen until the end of time.
        if (control <= 0.0 && wantsToMove) {
            control = supports > 0 ? 0.18 : 0.20;
        }
        boolean leaping = this.leapTicks > 0;
        if (leaping && supports > 0) {
            // Feet found the higher ledge while airborne: stop the ballistic part
            // and let the normal support spring pull the body up onto it.
            double caught = this.committedHeight();
            if (!Double.isNaN(caught) && caught > this.mob.getY() + 0.25) {
                this.leapTicks = 0;
                leaping = false;
            }
        }
        if (leaping) {
            control = Math.max(control, 0.35);
        }
        this.debugControl = control;
        this.debugSupports = supports;

        Vec3 vel = this.mob.getDeltaMovement();
        double ax = (wish.x - vel.x) * 0.24 * control;
        double az = (wish.z - vel.z) * 0.24 * control;
        if (supports > 0) {
            // Balance: the contact polygon pulls the centre of mass back inside itself.
            // The pull is capped so a mob at a ledge cannot be frozen in a stalemate:
            // it may still commit to walking off a drop instead of vibrating in place.
            double balanceX = Math.clamp((supportX - this.mob.getX()) * 0.025 * control, -0.012 * this.scale, 0.012 * this.scale);
            double balanceZ = Math.clamp((supportZ - this.mob.getZ()) * 0.025 * control, -0.012 * this.scale, 0.012 * this.scale);
            ax += balanceX;
            az += balanceZ;
        }
        double vx = vel.x + ax;
        double vz = vel.z + az;
        if (leaping && wish.lengthSqr() < 1.0E-4) {
            vx = vel.x + (this.leapDirX * this.maxSpeed - vel.x) * 0.2;
            vz = vel.z + (this.leapDirZ * this.maxSpeed - vel.z) * 0.2;
        }
        if (control <= 0.0) {
            vx *= 0.65;
            vz *= 0.65;
        }
        double horizontal = Math.hypot(vx, vz);
        double maxHorizontal = this.maxSpeed * 1.35;
        if (horizontal > maxHorizontal) {
            vx *= maxHorizontal / horizontal;
            vz *= maxHorizontal / horizontal;
        }

        // Feet on the ground are friction, not skates. With six or more contacts
        // an idle body stops immediately; with fewer it still sheds momentum fast.
        // This also prevents the balance spring from making a standing mob drift.
        if (wish.lengthSqr() < 1.0E-4) {
            if (supports > 0 && stance >= 6) {
                vx = 0.0;
                vz = 0.0;
            } else {
                vx *= 0.35;
                vz *= 0.35;
                if (Math.hypot(vx, vz) < 0.005) {
                    vx = 0.0;
                    vz = 0.0;
                }
            }
        }
        // A body resting on a block with no reachable feet is standing on its
        // collision box, not on legs. It must not skate around in that state,
        // but it still needs to be able to crawl toward its goal (see above).
        if (supports == 0 && this.mob.onGround()) {
            double damp = wantsToMove ? 0.85 : 0.25;
            vx *= damp;
            vz *= damp;
            double stop = wantsToMove ? 0.004 : 0.01;
            if (Math.hypot(vx, vz) < stop) {
                vx = 0.0;
                vz = 0.0;
            }
        }

        double targetY = Double.NaN;
        double vy;
        if (supports > 0 && !leaping) {
            targetY = this.committedHeight();
            // The contact solver must never lower the torso through the block under
            // it. A small core (not the full giant hitbox) is sampled, so overhangs
            // and stairs still work without the old boat-like auto-step.
            double floor = this.bodyFloorY();
            if (!Double.isNaN(floor) && floor > targetY) {
                targetY = floor;
            }
            this.bodyTargetY = targetY;
            double err = targetY - this.mob.getY();
            double desired = err * 0.30;
            desired = Math.clamp(desired, -this.descendSpeed, this.climbSpeed);
            if (Math.abs(err) < 1.0E-3) {
                desired = 0.0;
            }
            vy = vel.y + (desired - vel.y) * 0.55;
            // Never overshoot the support plane: the legs carry the body, they do not
            // throw it past the contacts.
            if (vy > 0.0) {
                vy = Math.min(vy, Math.max(0.0, targetY - this.mob.getY()));
            } else {
                vy = Math.max(vy, Math.min(0.0, targetY - this.mob.getY()));
            }
        } else {
            this.bodyTargetY = Double.NaN;
            if (!leaping) {
                this.heightMode = MODE_LEVEL;
            }
            vy = vel.y - this.mob.gravity();
        }

        this.peerBlockedThisTick = false;
        // Do not step into another devourer at all: check the destination box first.
        // Post-hoc separation cannot rescue two giants wedged between trees.
        if (this.blockedByPeer(vx, vy, vz)) {
            vx = 0.0;
            vz = 0.0;
            this.peerBlockedThisTick = true;
        }

        Vec3 before = this.mob.position();
        this.mob.setDeltaMovement(vx, vy, vz);
        if (supports > 0 && !leaping) {
            this.moveSupportedBody(vx, vy, vz, targetY);
            // The body is carried by its contacts, so vanilla gravity is not the
            // thing keeping it on the ground. Keep the mob grounded for AI/animation.
            this.mob.setOnGround(true);
            this.mob.resetFallDistance();
        } else {
            this.moveFreeBody(vx, vy, vz);
            if (leaping) {
                this.mob.resetFallDistance();
            }
        }
        // Store what the tick actually did. This keeps debug output, client
        // interpolation and the next tick's momentum in sync after collisions.
        this.mob.setDeltaMovement(this.mob.position().subtract(before));
    }

    private void moveSupportedBody(double vx, double vy, double vz, double targetY) {
        this.mob.beginLeggedMove();
        try {
            if (vy > 0.0) {
                this.mob.move(MoverType.SELF, new Vec3(0.0, vy, 0.0));
            }
            this.mob.move(MoverType.SELF, new Vec3(vx, 0.0, vz));
            if (vy < 0.0) {
                // Lowering the body through its contact plane is deliberately not a
                // vanilla downward move: the large torso would catch the ledge behind
                // it and turn every step down into a boat-like float.
                double newY = Math.max(this.mob.getY() + vy, targetY);
                this.mob.setPos(this.mob.getX(), newY, this.mob.getZ());
            }
        } finally {
            this.mob.endLeggedMove();
        }
    }

    private void moveFreeBody(double vx, double vy, double vz) {
        this.mob.beginLeggedMove();
        try {
            this.mob.move(MoverType.SELF, new Vec3(vx, vy, vz));
        } finally {
            this.mob.endLeggedMove();
        }
    }

    private void updateStuckState(Vec3 wish) {
        if (this.leapTicks > 0) {
            this.stuckTicks = 0;
            return;
        }
        boolean pushing = wish.lengthSqr() > 1.0E-4;
        boolean climbing = Math.abs(this.mob.getDeltaMovement().y) >= 0.01;
        boolean moving = Math.hypot(this.mob.getDeltaMovement().x, this.mob.getDeltaMovement().z) >= 0.01;
        // Being blocked by another devourer zeroes the velocity before move(), so
        // vanilla horizontalCollision stays false; count it as stuck explicitly
        // or two big devourers can stare at each other frozen forever.
        if (pushing && (this.mob.horizontalCollision || this.peerBlockedThisTick) && !climbing && !moving
                && this.heightMode == MODE_LEVEL) {
            this.stuckTicks++;
            net.minecraft.world.entity.LivingEntity target = this.mob.getTarget();
            if (this.stuckTicks > 4 && target != null && target.isAlive()
                    && target.getY() > this.mob.getY() + 0.75
                    && this.jumpCooldown == 0 && this.countStance() > 0) {
                // A small hop lets short-legged mobs reach a two-block ledge:
                // while airborne the leg planner can put a foot on top and the
                // normal support spring then pulls the body up.
                this.startLeap(wish);
                this.stuckTicks = 0;
                return;
            }
            if (this.stuckTicks > 10) {
                // A wall needs a short pause for the legs to settle; a peer block is
                // better solved by immediately sliding sideways past it.
                this.blockedTicks = this.peerBlockedThisTick ? 0 : 12;
                this.stuckTicks = 0;
                if (target != null) {
                    this.detourCount++;
                    this.detourSign = (this.detourCount & 1) == 0 ? 1 : -1;
                    this.detourTicks = 28;
                }
            }
        } else {
            this.stuckTicks = 0;
        }
    }

    private void startLeap(Vec3 wish) {
        double dx = wish.x;
        double dz = wish.z;
        double length = Math.hypot(dx, dz);
        if (length < 1.0E-4) {
            net.minecraft.world.entity.LivingEntity target = this.mob.getTarget();
            if (target != null) {
                dx = target.getX() - this.mob.getX();
                dz = target.getZ() - this.mob.getZ();
                length = Math.hypot(dx, dz);
            }
        }
        if (length < 1.0E-4) {
            float yaw = this.mob.yBodyRot * DEG;
            dx = -Mth.sin(yaw);
            dz = Mth.cos(yaw);
            length = 1.0;
        }
        this.leapDirX = dx / length;
        this.leapDirZ = dz / length;
        this.leapTicks = 16;
        this.jumpCooldown = 28;
        // High enough to clear a two-block ledge with a running hop, capped so a
        // 4x giant does not launch itself over a house.
        double jumpVelocity = 0.62 * Math.sqrt(Math.min(2.0, this.scale));
        this.mob.setOnGround(false);
        this.mob.setDeltaMovement(this.leapDirX * this.maxSpeed * 1.4, jumpVelocity,
                this.leapDirZ * this.maxSpeed * 1.4);
    }

    /**
     * Highest collision top under a small central core of the torso. This is what
     * stops a leg-driven body from being lowered into the block it is standing on
     * when the surrounding contacts are lower. The core is deliberately much
     * smaller than the hitbox: the torso may overhang a stair, but it may not sink.
     */
    private double bodyFloorY() {
        // Match the walker's compact collision half-width in Devourer#getDimensions
        // (0.9 * scale total width). Then the body is allowed to start lowering
        // exactly when its collision core has cleared the ledge, not earlier.
        double core = 0.45 * this.scale;
        double x = this.mob.getX();
        double z = this.mob.getZ();
        double best = Double.NaN;
        best = maxGround(best, this.bodyGroundAt(x, z));
        best = maxGround(best, this.bodyGroundAt(x + core, z));
        best = maxGround(best, this.bodyGroundAt(x - core, z));
        best = maxGround(best, this.bodyGroundAt(x, z + core));
        best = maxGround(best, this.bodyGroundAt(x, z - core));
        return best;
    }

    private static double maxGround(double a, double b) {
        if (Double.isNaN(a)) {
            return b;
        }
        if (Double.isNaN(b)) {
            return a;
        }
        return Math.max(a, b);
    }

    /**
     * First exposed solid top below the torso core. Starts just above the current
     * body level, so a canopy/ceiling above the mob is not mistaken for the floor.
     */
    private double bodyGroundAt(double x, double z) {
        Level level = this.mob.level();
        BlockPos.MutableBlockPos pos = this.bodyProbePos;
        int bx = Mth.floor(x);
        int bz = Mth.floor(z);
        int start = Mth.floor(this.mob.getY() + 0.51 * this.scale);
        int end = Mth.floor(this.mob.getY() - 2.0 * this.scale) - 1;
        boolean inSolid = false;
        for (int y = start; y >= end; y--) {
            pos.set(bx, y, bz);
            BlockState state = level.getBlockState(pos);
            VoxelShape shape = state.getCollisionShape(level, pos);
            boolean solid = !shape.isEmpty();
            if (solid && !inSolid) {
                return y + shape.max(Direction.Axis.Y);
            }
            if (!solid) {
                inSolid = false;
            } else {
                inSolid = true;
            }
        }
        return Double.NaN;
    }

    private double committedHeight() {
        double plantedMax = Double.NEGATIVE_INFINITY;
        double plantedMin = Double.POSITIVE_INFINITY;
        double plantedSum = 0.0;
        int plantedCount = 0;
        double swingMax = Double.NEGATIVE_INFINITY;
        double swingMin = Double.POSITIVE_INFINITY;

        for (int i = 0; i < this.legs; i++) {
            if (this.stepTick[i] >= 0) {
                swingMax = Math.max(swingMax, this.toY[i]);
                swingMin = Math.min(swingMin, this.toY[i]);
            } else if (this.planted[i]) {
                plantedMax = Math.max(plantedMax, this.fy[i]);
                plantedMin = Math.min(plantedMin, this.fy[i]);
                plantedSum += this.fy[i];
                plantedCount++;
            }
        }
        if (plantedCount == 0) {
            return this.mob.getY();
        }
        return switch (this.heightMode) {
            case MODE_CLIMB -> Math.max(plantedMax, swingMax);
            case MODE_DESCEND -> Math.min(plantedMin, swingMin);
            default -> plantedSum / plantedCount;
        };
    }

    private void updateHeightMode() {
        if (this.countStance() == 0) {
            this.heightMode = MODE_LEVEL;
            this.heightLatchTicks = 0;
            return;
        }
        if (this.heightMode == MODE_LEVEL) {
            this.heightLatchTicks = 0;
        }
        if (this.countSwinging() > 0) {
            return;
        }
        double max = Double.NEGATIVE_INFINITY;
        double min = Double.POSITIVE_INFINITY;
        for (int i = 0; i < this.legs; i++) {
            if (this.planted[i]) {
                max = Math.max(max, this.fy[i]);
                min = Math.min(min, this.fy[i]);
            }
        }
        if (max - min <= LEVEL_EPS * this.scale) {
            this.heightMode = MODE_LEVEL;
            this.heightLatchTicks = 0;
            return;
        }
        if (this.heightMode == MODE_LEVEL) {
            return;
        }
        // Feet straddle two levels. If the body reached the committed height for
        // this mode (or has been latched here too long without progress), the
        // climb/descent is done: release the trailing feet on the old level so
        // they can re-plant, and clear the latch. Otherwise the walker can stay
        // in CLIMB/DESCEND forever with both levels' feet planted and never start
        // another step (the "big devourer stands still doing nothing" freeze).
        double target = this.committedHeight();
        boolean settled = this.heightMode == MODE_CLIMB
                ? this.mob.getY() >= target - 0.05 * this.scale
                : this.mob.getY() <= target + 0.05 * this.scale;
        this.heightLatchTicks++;
        if (settled || this.heightLatchTicks > 40) {
            double eps = LEVEL_EPS * this.scale;
            for (int i = 0; i < this.legs; i++) {
                if (!this.planted[i]) {
                    continue;
                }
                if (this.heightMode == MODE_CLIMB ? this.fy[i] < max - eps : this.fy[i] > min + eps) {
                    this.planted[i] = false;
                }
            }
            this.heightMode = MODE_LEVEL;
            this.heightLatchTicks = 0;
        }
    }

    private boolean blockedByPeer(double vx, double vy, double vz) {
        AABB moved = this.mob.getBoundingBox().move(vx, vy, vz).inflate(-0.02);
        for (Devourer other : this.mob.level().getEntitiesOfClass(Devourer.class,
                moved.inflate(0.5), e -> e != this.mob && e.isAlive())) {
            if (moved.intersects(other.getBoundingBox().inflate(-0.02))) {
                return true;
            }
        }
        return false;
    }

    private void updateWeight(int stance) {
        double supportX = 0.0;
        double supportZ = 0.0;
        int supports = 0;
        for (int i = 0; i < this.legs; i++) {
            if (this.planted[i] && this.stepTick[i] < 0) {
                supportX += this.fx[i] - this.ox[i];
                supportZ += this.fz[i] - this.oz[i];
                supports++;
            }
        }

        double shiftLimit = 0.18 * this.scale;
        double targetShiftX = 0.0;
        double targetShiftZ = 0.0;
        if (supports > 0) {
            targetShiftX = Math.clamp((supportX / supports - this.mob.getX()) * 0.7, -shiftLimit, shiftLimit);
            targetShiftZ = Math.clamp((supportZ / supports - this.mob.getZ()) * 0.7, -shiftLimit, shiftLimit);
        }
        this.shiftX += (targetShiftX - this.shiftX) * 0.20;
        this.shiftZ += (targetShiftZ - this.shiftZ) * 0.20;

        double sagTarget = (stance >= 6 ? 0.0 : stance >= 4 ? -0.04 : stance >= 2 ? -0.09 : -0.17) * this.scale;
        this.sag += (sagTarget - this.sag) * 0.22;
        // The visible torso has only a few model units of ground clearance. A deep
        // weight sag made it clip into the block below and looked like sinking.
        this.sag = Math.max(this.sag, -0.10 * this.scale);

        // Body attitude is driven by where the contacts actually are. If all support
        // is on one side, gravity tips the body to the unsupported side and the legs
        // there reach downwards instead of sticking out horizontally.
        double rightHeight = 0.0;
        double leftHeight = 0.0;
        double frontHeight = 0.0;
        double backHeight = 0.0;
        int rightCount = 0;
        int leftCount = 0;
        int frontCount = 0;
        int backCount = 0;
        for (int i = 0; i < this.legs; i++) {
            if (!this.planted[i] || this.stepTick[i] >= 0) {
                continue;
            }
            double dy = this.fy[i] - this.mob.getY();
            if (this.layout[i * 3] > 0.0F) {
                rightHeight += dy;
                rightCount++;
            } else {
                leftHeight += dy;
                leftCount++;
            }
            if (this.layout[i * 3 + 2] > 0.0F) {
                backHeight += dy;
                backCount++;
            } else {
                frontHeight += dy;
                frontCount++;
            }
        }

        double rollTarget = 0.0;
        if (rightCount > 0 && leftCount > 0) {
            rollTarget += (leftHeight / leftCount - rightHeight / rightCount) / this.scale * 0.45;
        }
        int sideTotal = leftCount + rightCount;
        if (sideTotal > 0) {
            rollTarget += (leftCount - rightCount) / (double) sideTotal * 0.40;
        }
        rollTarget = Math.clamp(rollTarget, -0.20, 0.20);

        double pitchTarget = 0.0;
        if (frontCount > 0 && backCount > 0) {
            pitchTarget += (frontHeight / frontCount - backHeight / backCount) / this.scale * 0.40;
        }
        int lengthTotal = frontCount + backCount;
        if (lengthTotal > 0) {
            pitchTarget += (frontCount - backCount) / (double) lengthTotal * 0.22;
        }
        pitchTarget = Math.clamp(pitchTarget, -0.15, 0.15);

        this.roll += (rollTarget - this.roll) * 0.15;
        this.pitch += (pitchTarget - this.pitch) * 0.15;
    }

    private void publishFeet() {
        double ex = this.mob.getX();
        double ey = this.mob.getY();
        double ez = this.mob.getZ();
        for (int i = 0; i < this.legs; i++) {
            this.mob.setFootData(i, this.fx[i] - ex, this.fy[i] - ey, this.fz[i] - ez);
        }
        this.mob.setBodyShiftData((float) this.shiftX, (float) this.sag, (float) this.shiftZ);
        this.mob.setBodyTiltData((float) this.roll, (float) this.pitch);
    }

    private void publishDebug(int stance, int stable, int swinging) {
        if (!DevourerDebug.ENABLED || this.mob.tickCount % DevourerDebug.WALK_LOG_INTERVAL != 0) {
            return;
        }

        double supportX = 0.0;
        double supportZ = 0.0;
        int supports = 0;
        for (int i = 0; i < this.legs; i++) {
            if (this.planted[i] && this.stepTick[i] < 0) {
                supportX += this.fx[i] - this.ox[i];
                supportZ += this.fz[i] - this.oz[i];
                supports++;
            }
        }
        if (supports > 0) {
            supportX /= supports;
            supportZ /= supports;
        }

        StringBuilder line = new StringBuilder(640);
        line.append("t=").append(this.mob.tickCount)
                .append(" id=").append(this.mob.getId())
                .append(" ").append(this.mob.getClass().getSimpleName())
                .append(" pos=").append(v(this.mob.getX(), this.mob.getY(), this.mob.getZ()))
                .append(" vel=").append(v(this.mob.getDeltaMovement().x, this.mob.getDeltaMovement().y, this.mob.getDeltaMovement().z))
                .append(" yaw=").append(f(this.mob.getYRot()))
                .append(" bodyYaw=").append(f(this.mob.yBodyRot))
                .append(" ground=").append(this.mob.onGround())
                .append(" hitWall=").append(this.mob.horizontalCollision)
                .append(" hp=").append(f(this.mob.getHealth())).append(" scale=").append(f(this.scale))
                .append(" wish=").append(v(this.debugWish.x, 0.0, this.debugWish.z))
                .append(" control=").append(f(this.debugControl))
                .append(" supports=").append(this.debugSupports)
                .append(" target=").append(this.describeTarget());
        DevourerDebug.log("WALK", line.toString());

        StringBuilder body = new StringBuilder(320);
        body.append("t=").append(this.mob.tickCount)
                .append(" id=").append(this.mob.getId())
                .append(" shift=").append(v(this.shiftX, this.sag, this.shiftZ))
                .append(" roll=").append(f(this.roll))
                .append(" pitch=").append(f(this.pitch))
                .append(" yawRate=").append(f(this.yawRate))
                .append(" stance=").append(stance)
                .append(" sidesLR=").append(this.countPlantedSide(1)).append("/").append(this.countPlantedSide(0))
                .append(" stable=").append(stable)
                .append(" swing=").append(swinging)
                .append(" mode=").append(this.heightMode)
                .append(" bodyTarget=").append(f(this.bodyTargetY))
                .append(" support=").append(v(supportX, 0.0, supportZ));
        DevourerDebug.log("BODY", body.toString());

        StringBuilder legs = new StringBuilder(640);
        legs.append("t=").append(this.mob.tickCount)
                .append(" id=").append(this.mob.getId());
        for (int i = 0; i < this.legs; i++) {
            legs.append(" L").append(i).append('=');
            if (this.stepTick[i] >= 0) {
                legs.append('S').append(f(this.stepTick[i] / (float) this.stepTicks));
            } else if (this.planted[i]) {
                legs.append('P');
            } else {
                legs.append('D');
            }
            legs.append('(')
                    .append(f(this.fx[i] - this.mob.getX())).append(',')
                    .append(f(this.fy[i] - this.mob.getY())).append(',')
                    .append(f(this.fz[i] - this.mob.getZ()))
                    .append(')');
        }
        DevourerDebug.log("LEGS", legs.toString());
    }

    private String describeTarget() {
        net.minecraft.world.entity.LivingEntity target = this.mob.getTarget();
        return target == null
                ? "-"
                : target.getClass().getSimpleName() + "#" + target.getId()
                        + "@" + f(this.mob.distanceTo(target))
                        + v(target.getX(), target.getY(), target.getZ());
    }

    private static String v(double x, double y, double z) {
        return "(" + f(x) + "," + f(y) + "," + f(z) + ")";
    }

    private static String f(double value) {
        return String.format(java.util.Locale.ROOT, "%.3f", value);
    }

    // ---------------------------------------------------------------------
    // Helpers
    // ---------------------------------------------------------------------

    private Vec3 wishVelocity(Vec3 input) {
        double length = Math.hypot(input.x, input.z);
        if (length < 1.0E-4) {
            return Vec3.ZERO;
        }
        float yaw = this.mob.yBodyRot * DEG;
        float sin = Mth.sin(yaw);
        float cos = Mth.cos(yaw);
        double nx = input.x / length;
        double nz = input.z / length;
        double speed = this.maxSpeed * Math.min(1.0, length / 0.22);
        return new Vec3((nx * cos - nz * sin) * speed, 0.0, (nz * cos + nx * sin) * speed);
    }

    /**
     * The vanilla pathfinder refuses to plan a route for a giant when its 8-block
     * body does not fit between village roofs, so the attack goal simply stands
     * there. Whenever the goal gives no movement but the target is out of reach,
     * walk straight at it and let the legs find an edge or a way down. This is
     * what gets a giant off a roof instead of leaving it posing on the shingles.
     */
    private Vec3 pursuitWish(Vec3 wish) {
        net.minecraft.world.entity.LivingEntity target = this.mob.getTarget();
        Vec3 velocity = this.mob.getDeltaMovement();
        boolean standingStill = Math.hypot(velocity.x, velocity.z) < Math.max(0.006, this.maxSpeed * 0.10);
        if (standingStill && target != null && target.isAlive() && this.mob.isWithinMeleeAttackRange(target)) {
            // Already in bite range and standing: the melee goal still repaths every few
            // ticks and briefly hands the walker a wish, which used to make the devourer
            // take one nibbling step and stop again (twitching legs while standing).
            // Only suppress the wish while actually stationary: an approaching walker
            // keeps following its path through the range boundary, otherwise chasing a
            // moving target stutters every time the target moves in and out of reach.
            return Vec3.ZERO;
        }
        if (wish.lengthSqr() >= 1.0E-6) {
            if (this.detourTicks > 0) {
                // Navigation still points into whatever blocked us: slide sideways for
                // the duration of the detour instead of pushing straight into it again.
                double length = Math.hypot(wish.x, wish.z);
                double sideX = -wish.z / length * this.detourSign;
                double sideZ = wish.x / length * this.detourSign;
                return new Vec3(sideX * length, 0.0, sideZ * length);
            }
            return wish;
        }
        if (target == null || !target.isAlive() || this.mob.isWithinMeleeAttackRange(target)) {
            return wish;
        }
        double dx = target.getX() - this.mob.getX();
        double dz = target.getZ() - this.mob.getZ();
        double horizontal = Math.hypot(dx, dz);
        if (horizontal < 0.5) {
            // Directly underneath/above: keep walking along the current facing
            // until an edge or a climbable step appears.
            float yaw = this.mob.yBodyRot * DEG;
            dx = -Mth.sin(yaw);
            dz = Mth.cos(yaw);
            horizontal = 1.0;
        }
        if (this.detourTicks > 0) {
            // The straight line is blocked by a wall/roof face. Slide along it
            // (alternating sides) looking for stairs, a ledge, or an open route
            // instead of repeatedly pushing into the same block.
            double sideX = -dz * this.detourSign;
            double sideZ = dx * this.detourSign;
            dx = sideX;
            dz = sideZ;
        }
        double speed = this.maxSpeed * (horizontal > 3.0 ? 1.0 : 0.65);
        return new Vec3(dx / horizontal * speed, 0.0, dz / horizontal * speed);
    }

    private double groundAt(double x, double z) {
        return this.groundAt(x, this.mob.getY(), z);
    }

    /**
     * Finds a reachable contact for a foot near the desired point. If the requested
     * spot hangs over air (giant on a narrow path), points progressively closer to
     * the body are tried, but never closer than the hip hinge: a foot planted under
     * the torso folds the whole leg into the body.
     *
     * <p>{@code allowPlanDown} lets a foot commit to a step down that is currently
     * out of reach. The body height controller then lowers the body during the
     * swing, and the foot waits at the target until it can plant. This is what turns
     * stairs down from a boat-like drop into a normal legged step.</p>
     */
    private double findFooting(int leg, double desiredX, double desiredZ, boolean allowPlanDown) {
        double bx = this.mob.getX();
        double bz = this.mob.getZ();
        double dx = desiredX - bx;
        double dz = desiredZ - bz;
        double length = Math.hypot(dx, dz);
        for (double fraction : FOOTING_FRACTIONS) {
            double radius = Math.max(this.minFootRadius, length * fraction);
            double x = length < 1.0E-6 ? desiredX : bx + dx / length * radius;
            double z = length < 1.0E-6 ? desiredZ : bz + dz / length * radius;
            double ground = this.groundAt(x, z);
            if (Double.isNaN(ground)) {
                continue;
            }

            double hipX = this.mob.getX() + this.hx[leg];
            double hipZ = this.mob.getZ() + this.hz[leg];
            double hdx = x - hipX;
            double hdz = z - hipZ;
            double horizontal2 = hdx * hdx + hdz * hdz;
            if (horizontal2 < this.minHipSpread * this.minHipSpread) {
                continue;
            }

            double vertical = ground - (this.mob.getY() + this.hipHeight);
            boolean up = vertical >= 0.0;
            if (!allowPlanDown || up) {
                // A step up (or an ordinary contact) must be reachable right now.
                if (horizontal2 + vertical * vertical > this.extendedReach * this.extendedReach) {
                    continue;
                }
            } else {
                // A planned step down needs a reachable pose once the body has
                // lowered to that surface, and it cannot be an outright cliff.
                if (this.mob.getY() - ground > this.maxStepDown) {
                    continue;
                }
                double dropReach2 = horizontal2 + this.hipHeight * this.hipHeight;
                if (dropReach2 > this.extendedReach * this.extendedReach) {
                    continue;
                }
            }

            this.footingX = x;
            this.footingZ = z;
            return ground;
        }
        return Double.NaN;
    }

    /**
     * Finds the exposed top of the first solid surface below a point. Solid columns
     * are skipped as a whole, so an overhang above the body (a tree canopy, a
     * ceiling) is not mistaken for the ground.
     */
    private double groundAt(double x, double refY, double z) {
        Level level = this.mob.level();
        BlockPos.MutableBlockPos pos = this.groundProbePos;
        int bx = Mth.floor(x);
        int bz = Mth.floor(z);
        int start = Mth.floor(refY + this.reachUp);
        int end = Mth.floor(refY - this.maxStepDown) - 1;
        boolean inSolid = false;
        for (int y = start; y >= end; y--) {
            pos.set(bx, y, bz);
            BlockState state = level.getBlockState(pos);
            VoxelShape shape = state.getCollisionShape(level, pos);
            boolean solid = !shape.isEmpty();
            if (solid && !inSolid) {
                double top = y + shape.max(Direction.Axis.Y);
                if (top >= refY - this.maxStepDown - 0.51 && top <= refY + this.maxFootRise + 1.0E-4) {
                    return top;
                }
                inSolid = true;
            } else if (!solid) {
                inSolid = false;
            }
        }
        return Double.NaN;
    }

    private boolean contactReachable(int leg, double x, double y, double z) {
        double dx = x - (this.mob.getX() + this.hx[leg]);
        double dz = z - (this.mob.getZ() + this.hz[leg]);
        double dy = y - (this.mob.getY() + this.hipHeight);
        double horizontal2 = dx * dx + dz * dz;
        if (horizontal2 < this.minHipSpread * this.minHipSpread * 0.25) {
            return false;
        }
        return horizontal2 + dy * dy <= this.contactReach * this.contactReach;
    }

    private void reset() {
        double newBodyYaw = this.mob.yBodyRot;
        this.yawRate = Mth.wrapDegrees(newBodyYaw - this.lastBodyYaw);
        boolean turning = Math.abs(this.yawRate) > 0.6;

        float bodyYaw = this.mob.yBodyRot * DEG;
        float cos = Mth.cos(bodyYaw);
        float sin = Mth.sin(bodyYaw);
        this.updateLegOffsets(cos, sin);
        double ex = this.mob.getX();
        double ey = this.mob.getY();
        double ez = this.mob.getZ();

        for (int i = 0; i < this.legs; i++) {
            double x = ex + this.ox[i];
            double z = ez + this.oz[i];
            double ground = this.findFooting(i, x, z, false);
            if (Double.isNaN(ground)) {
                this.fx[i] = x;
                this.fz[i] = z;
                this.fy[i] = ey;
                this.planted[i] = false;
            } else {
                this.fx[i] = this.footingX;
                this.fz[i] = this.footingZ;
                this.fy[i] = ground;
                this.planted[i] = true;
            }
            this.stepTick[i] = -1;
            this.cooldown[i] = 0;
        }

        this.shiftX = 0.0;
        this.shiftZ = 0.0;
        this.sag = 0.0;
        this.roll = 0.0;
        this.pitch = 0.0;
        this.lastBodyYaw = this.mob.yBodyRot;
        this.yawRate = 0.0;
        this.lastFoot = 1;
        this.sinceStep = 0;
        this.heightLatchTicks = 0;
        this.stuckTicks = 0;
        this.blockedTicks = 0;
        this.detourTicks = 0;
        this.detourSign = 1;
        this.detourCount = 0;
        this.leapTicks = 0;
        this.jumpCooldown = 0;
        this.leapDirX = 0.0;
        this.leapDirZ = 0.0;
        this.ready = true;

        double max = Double.NEGATIVE_INFINITY;
        double min = Double.POSITIVE_INFINITY;
        for (int i = 0; i < this.legs; i++) {
            if (this.planted[i]) {
                max = Math.max(max, this.fy[i]);
                min = Math.min(min, this.fy[i]);
            }
        }
        if (max > min) {
            if (max - min <= this.heightEps) {
                if (max > ey + this.heightEps) {
                    this.heightMode = MODE_CLIMB;
                } else if (min < ey - this.heightEps) {
                    this.heightMode = MODE_DESCEND;
                } else {
                    this.heightMode = MODE_LEVEL;
                }
            } else {
                // Feet already straddle a step on spawn. Settle the torso on the lower
                // contacts instead of levitating onto the highest foot, which leaves
                // half the legs dangling and triggers abort/tap loops when walking.
                this.heightMode = MODE_DESCEND;
            }
        } else {
            this.heightMode = MODE_LEVEL;
        }
        this.bodyTargetY = ey;
        this.publishFeet();
    }
}
