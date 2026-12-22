package com.devourers.client;

import org.joml.Quaternionf;
import org.joml.Vector3f;

import com.devourers.Devourers;
import com.devourers.entity.LighthouseDevourer;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BeaconRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class LighthouseRenderer extends MobRenderer<LighthouseDevourer, DevourerRenderState, LighthouseModel> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(
            Devourers.MODID, "textures/entity/lighthouse_devourer.png");
    /** Warm burning amber beam, rendered with the vanilla beacon-beam texture/shader. */
    private static final int BEAM_COLOR = 0xFFFFB347;

    public LighthouseRenderer(EntityRendererProvider.Context context) {
        super(context, new LighthouseModel(LighthouseModel.createBodyLayer().bakeRoot()), 1.0F);
    }

    @Override
    public DevourerRenderState createRenderState() {
        return new DevourerRenderState();
    }

    @Override
    public void extractRenderState(LighthouseDevourer entity, DevourerRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.attackProgress = entity.getAttackProgress(partialTicks);
        state.lighthouseTopYaw = entity.getTopYaw(partialTicks);
        state.lighthouseCharge = entity.getChargeProgress(partialTicks);
        state.lighthouseBeamActive = entity.isBeaming();
        if (state.lighthouseBeamActive) {
            Vec3 end = entity.getBeamEnd(partialTicks);
            state.lighthouseBeamEndX = (float) end.x;
            state.lighthouseBeamEndY = (float) end.y;
            state.lighthouseBeamEndZ = (float) end.z;
        }
        this.model.updateGait(entity, state, partialTicks);
    }

    @Override
    public Identifier getTextureLocation(DevourerRenderState state) {
        return TEXTURE;
    }

    @Override
    protected AABB getBoundingBoxForCulling(LighthouseDevourer entity, float partialTicks) {
        AABB box = super.getBoundingBoxForCulling(entity, partialTicks);
        if (entity.isBeaming()) {
            Vec3 end = entity.getBeamEnd(partialTicks);
            box = box.expandTowards(end.x - entity.getX(), end.y - entity.getY(), end.z - entity.getZ()).inflate(1.0D);
        }
        return box;
    }

    @Override
    public void submit(DevourerRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        super.submit(state, poseStack, collector, camera);
        if (state.lighthouseBeamActive) {
            this.submitLighthouseBeam(state, poseStack, collector);
        }
    }

    private void submitLighthouseBeam(DevourerRenderState state, PoseStack poseStack, SubmitNodeCollector collector) {
        float scale = Math.max(0.5F, state.scale);
        float yaw = (state.bodyRot + state.lighthouseTopYaw) * ((float) Math.PI / 180.0F);
        float fx = -Mth.sin(yaw);
        float fz = Mth.cos(yaw);
        float lampDistance = 6.25F / 16.0F * scale;
        float startX = fx * lampDistance;
        float startY = state.eyeHeight;
        float startZ = fz * lampDistance;
        float endX = state.lighthouseBeamEndX - (float) state.x;
        float endY = state.lighthouseBeamEndY - (float) state.y;
        float endZ = state.lighthouseBeamEndZ - (float) state.z;
        float dx = endX - startX;
        float dy = endY - startY;
        float dz = endZ - startZ;
        float length = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (length < 0.05F) {
            return;
        }
        float inv = 1.0F / length;
        Vector3f direction = new Vector3f(dx * inv, dy * inv, dz * inv);
        Quaternionf rotation = new Quaternionf().rotationTo(new Vector3f(0.0F, 1.0F, 0.0F), direction);
        int beamHeight = Math.max(1, Mth.ceil(length));
        float thickness = (float) Math.sqrt(Math.max(1.0F, scale));
        float throb = 1.0F + 0.10F * Mth.sin(state.ageInTicks * 1.5F);
        float solidRadius = 0.12F * thickness * throb;
        float glowRadius = 0.28F * thickness * throb;
        float animationTime = state.ageInTicks * 1.6F;

        poseStack.pushPose();
        // Point the vanilla vertical beacon beam from the lamp window at the target.
        poseStack.translate(startX, startY, startZ);
        poseStack.rotate(rotation);
        // Cancel BeaconRenderer's internal (0.5, 0, 0.5) axis offset in the rotated frame.
        poseStack.translate(-0.5F, 0.0F, -0.5F);
        poseStack.scale(1.0F, length / (float) beamHeight, 1.0F);
        BeaconRenderer.submitBeaconBeam(poseStack, collector, BeaconRenderer.BEAM_LOCATION,
                1.0F, animationTime, 0, beamHeight, BEAM_COLOR, solidRadius, glowRadius);
        poseStack.popPose();
    }
}
