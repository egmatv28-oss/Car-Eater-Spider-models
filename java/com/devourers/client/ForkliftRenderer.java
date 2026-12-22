package com.devourers.client;

import java.util.List;

import org.joml.Matrix4fc;

import com.devourers.Devourers;
import com.devourers.entity.ForkliftCrab;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Forklift renderer with procedural lightning for the forklift shock attack:
 * an arc between the two fork prongs and bolts jumping to nearby struck mobs.
 */
public class ForkliftRenderer extends GenericDevourerRenderer<ForkliftCrab> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(
            Devourers.MODID, "textures/entity/forklift_crab.png");
    private static final int MAX_ZAP_TARGETS = 4;
    // Fork tip geometry in model pixels (must match ForkliftModel):
    // fork blade centre y = 14.2, tips at z = -20, prongs at x = +/-2.7.
    private static final float FORK_TIP_X = 2.7F;
    private static final float FORK_TIP_Y = 14.2F;
    private static final float FORK_TIP_Z = -20.0F;
    private static final float PIXEL = 1.0F / 16.0F;
    private static final float DEG = (float) (Math.PI / 180.0);

    public ForkliftRenderer(EntityRendererProvider.Context context) {
        super(context, new ForkliftModel(ForkliftModel.createBodyLayer().bakeRoot()), TEXTURE);
    }

    @Override
    public DevourerRenderState createRenderState() {
        return new DevourerRenderState();
    }

    @Override
    public void extractRenderState(ForkliftCrab entity, DevourerRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.forkliftLift = entity.getForkLift(partialTicks);
        state.forkliftShocking = entity.isShocking();
        state.forkliftZapCount = 0;
        if (state.forkliftShocking) {
            List<LivingEntity> targets = entity.level().getEntitiesOfClass(LivingEntity.class,
                    entity.getBoundingBox().inflate(entity.getShockRadius()), entity::canShockHit);
            Vec3 arcOrigin = new Vec3(entity.getX(), entity.getY() + entity.getBbHeight() * 0.55D, entity.getZ());
            for (LivingEntity target : targets) {
                if (state.forkliftZapCount >= MAX_ZAP_TARGETS) {
                    break;
                }
                Vec3 targetCenter = new Vec3(target.getX(), target.getY() + target.getBbHeight() * 0.55D, target.getZ());
                if (entity.level().clip(new ClipContext(arcOrigin, targetCenter,
                        ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, entity)).getType() != HitResult.Type.MISS) {
                    continue;
                }
                int i = state.forkliftZapCount++;
                state.forkliftZapX[i] = (float) (targetCenter.x - entity.getX());
                state.forkliftZapY[i] = (float) (targetCenter.y - entity.getY());
                state.forkliftZapZ[i] = (float) (targetCenter.z - entity.getZ());
            }
        }
    }

    @Override
    protected AABB getBoundingBoxForCulling(ForkliftCrab entity, float partialTicks) {
        AABB box = super.getBoundingBoxForCulling(entity, partialTicks);
        if (entity.isShocking() || entity.isShockCharging()) {
            box = box.inflate(entity.getShockRadius());
        }
        return box;
    }

    @Override
    public void submit(DevourerRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        super.submit(state, poseStack, collector, camera);
        if (!state.forkliftShocking) {
            return;
        }
        float scale = Math.max(0.5F, state.scale);
        float lift = Math.clamp(state.forkliftLift, 0.0F, 1.0F);
        float yaw = state.bodyRot * DEG;
        float cos = Mth.cos(yaw);
        float sin = Mth.sin(yaw);
        float forkY = FORK_TIP_Y - lift * ForkliftModel.FORK_LIFT_PIXELS;
        float forkHeight = (24.0F - forkY) * PIXEL * scale;
        // Model +X/+Z -> world offsets, same transform as LivingEntityRenderer.
        float leftX = (cos * -FORK_TIP_X + sin * FORK_TIP_Z) * PIXEL * scale;
        float leftZ = (sin * -FORK_TIP_X - cos * FORK_TIP_Z) * PIXEL * scale;
        float rightX = (cos * FORK_TIP_X + sin * FORK_TIP_Z) * PIXEL * scale;
        float rightZ = (sin * FORK_TIP_X - cos * FORK_TIP_Z) * PIXEL * scale;
        int tick = Mth.floor(state.ageInTicks);
        // Keep the bolt shape stable for a couple of ticks instead of flickering every frame.
        long seed = (long) state.entityId * 7919L + tick / 2;
        float width = 0.035F * Math.max(1.0F, (float) Math.sqrt(scale));
        float jitter = 0.10F * scale;
        float targetJitter = 0.22F * scale;
        int targetCount = state.forkliftZapCount;
        // Copy out of the pooled render state: the geometry node may be drawn later in the frame.
        float[] zapX = new float[targetCount];
        float[] zapY = new float[targetCount];
        float[] zapZ = new float[targetCount];
        System.arraycopy(state.forkliftZapX, 0, zapX, 0, targetCount);
        System.arraycopy(state.forkliftZapY, 0, zapY, 0, targetCount);
        System.arraycopy(state.forkliftZapZ, 0, zapZ, 0, targetCount);
        collector.submitCustomGeometry(poseStack, RenderTypes.lightning(), (pose, buffer) -> {
            RandomSource random = RandomSource.createThreadLocalInstance(seed);
            Matrix4fc matrix = pose.pose();
            addBolt(buffer, matrix, leftX, forkHeight, leftZ, rightX, forkHeight, rightZ,
                    width, 0.55F, 0.80F, 1.00F, 0.90F, random, 3, jitter);
            for (int i = 0; i < targetCount; i++) {
                float sx = (i & 1) == 0 ? leftX : rightX;
                float sz = (i & 1) == 0 ? leftZ : rightZ;
                addBolt(buffer, matrix, sx, forkHeight + 0.02F * scale, sz,
                        zapX[i], zapY[i], zapZ[i],
                        width * 1.15F, 0.65F, 0.85F, 1.00F, 0.95F, random, 5, targetJitter);
            }
        });
    }

    private static void addBolt(VertexConsumer buffer, Matrix4fc pose,
            float ax, float ay, float az, float bx, float by, float bz,
            float width, float r, float g, float b, float a,
            RandomSource random, int segments, float jitter) {
        float dx = bx - ax;
        float dy = by - ay;
        float dz = bz - az;
        float length = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (length < 1.0E-3F) {
            return;
        }
        float ux = dx / length;
        float uy = dy / length;
        float uz = dz / length;
        // Two perpendicular half-plane directions across the bolt segment.
        float rx = 0.0F;
        float ry = 1.0F;
        float rz = 0.0F;
        if (Math.abs(uy) > 0.95F) {
            rx = 1.0F;
            ry = 0.0F;
        }
        float s1x = uy * rz - uz * ry;
        float s1y = uz * rx - ux * rz;
        float s1z = ux * ry - uy * rx;
        float s1Len = (float) Math.sqrt(s1x * s1x + s1y * s1y + s1z * s1z);
        if (s1Len < 1.0E-5F) {
            return;
        }
        s1x /= s1Len;
        s1y /= s1Len;
        s1z /= s1Len;
        float s2x = uy * s1z - uz * s1y;
        float s2y = uz * s1x - ux * s1z;
        float s2z = ux * s1y - uy * s1x;

        float px = ax;
        float py = ay;
        float pz = az;
        for (int i = 1; i <= segments; i++) {
            float t = i / (float) segments;
            float envelope = Mth.sin((float) Math.PI * t) * jitter;
            float j1 = (random.nextFloat() * 2.0F - 1.0F) * envelope;
            float j2 = (random.nextFloat() * 2.0F - 1.0F) * envelope;
            float nx = ax + dx * t + s1x * j1 + s2x * j2;
            float ny = ay + dy * t + s1y * j1 + s2y * j2;
            float nz = az + dz * t + s1z * j1 + s2z * j2;
            addQuad(buffer, pose, px, py, pz, nx, ny, nz, s1x, s1y, s1z, width, r, g, b, a);
            addQuad(buffer, pose, px, py, pz, nx, ny, nz, s2x, s2y, s2z, width, r, g, b, a);
            px = nx;
            py = ny;
            pz = nz;
        }
    }

    private static void addQuad(VertexConsumer buffer, Matrix4fc pose,
            float ax, float ay, float az, float bx, float by, float bz,
            float sx, float sy, float sz, float width, float r, float g, float b, float a) {
        float ox = sx * width;
        float oy = sy * width;
        float oz = sz * width;
        // Both windings so the additive ribbon is visible from either side.
        vertex(buffer, pose, ax - ox, ay - oy, az - oz, r, g, b, a);
        vertex(buffer, pose, bx - ox, by - oy, bz - oz, r, g, b, a);
        vertex(buffer, pose, bx + ox, by + oy, bz + oz, r, g, b, a);
        vertex(buffer, pose, ax + ox, ay + oy, az + oz, r, g, b, a);

        vertex(buffer, pose, ax + ox, ay + oy, az + oz, r, g, b, a);
        vertex(buffer, pose, bx + ox, by + oy, bz + oz, r, g, b, a);
        vertex(buffer, pose, bx - ox, by - oy, bz - oz, r, g, b, a);
        vertex(buffer, pose, ax - ox, ay - oy, az - oz, r, g, b, a);
    }

    private static void vertex(VertexConsumer buffer, Matrix4fc pose, float x, float y, float z,
            float r, float g, float b, float a) {
        buffer.addVertex(pose, x, y, z).setColor(r, g, b, a);
    }
}
