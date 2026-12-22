package com.devourers.client;

import com.devourers.Devourers;
import com.devourers.entity.TowTruckSpider;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Tow Truck renderer with a live boom-cable and flying hook overlay. */
public class TowTruckRenderer extends GenericDevourerRenderer<TowTruckSpider> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(
            Devourers.MODID, "textures/entity/tow_truck_spider.png");

    // Boom arm pivot in model space: pixel (0, 4, 8) -> 0.5 blocks behind the
    // entity center and 1.251 blocks above its feet; the arm is 16 px long.
    private static final float BOOM_PIVOT_REAR = 8.0F / 16.0F;
    private static final float BOOM_PIVOT_UP = 1.501F - 4.0F / 16.0F;
    private static final float BOOM_LENGTH = 1.0F;

    private final ModelPart hookRoot;

    public TowTruckRenderer(EntityRendererProvider.Context context) {
        super(context, new TowTruckModel(TowTruckModel.createBodyLayer().bakeRoot()), TEXTURE);
        this.hookRoot = createHookModel();
    }

    private static ModelPart createHookModel() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("claw", CubeListBuilder.create().texOffs(0, 384)
                        .addBox(-2.0F, -0.9F, -0.15F, 4.0F, 1.8F, 1.0F)
                        .addBox(-2.0F, 0.9F, -0.15F, 1.2F, 1.3F, 0.8F),
                PartPose.ZERO);
        return LayerDefinition.create(mesh, TowTruckModel.TEX_WIDTH, TowTruckModel.TEX_HEIGHT).bakeRoot();
    }

    @Override
    public DevourerRenderState createRenderState() {
        return new DevourerRenderState();
    }

    @Override
    public void extractRenderState(TowTruckSpider entity, DevourerRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.towHookActive = entity.isHookActive();
        state.towBoomPitch = (float) Math.toRadians(entity.getBoomPitchDeg(partialTicks));
        if (state.towHookActive) {
            Vec3 end = entity.getHookEnd(partialTicks);
            state.towHookEndX = (float) end.x;
            state.towHookEndY = (float) end.y;
            state.towHookEndZ = (float) end.z;
        }
    }

    @Override
    public Identifier getTextureLocation(DevourerRenderState state) {
        return TEXTURE;
    }

    @Override
    protected AABB getBoundingBoxForCulling(TowTruckSpider entity, float partialTicks) {
        AABB box = super.getBoundingBoxForCulling(entity, partialTicks);
        if (entity.isHookActive()) {
            Vec3 end = entity.getHookEnd(partialTicks);
            box = box.expandTowards(end.x - entity.getX(), end.y - entity.getY(), end.z - entity.getZ()).inflate(1.0D);
        }
        return box;
    }

    @Override
    public void submit(DevourerRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        super.submit(state, poseStack, collector, camera);
        if (state.towHookActive) {
            this.submitHook(state, poseStack, collector);
        }
    }

    private void submitHook(DevourerRenderState state, PoseStack poseStack, SubmitNodeCollector collector) {
        float scale = Math.max(0.5F, state.scale);
        float yawRad = state.bodyRot * ((float) Math.PI / 180.0F);
        float sin = Mth.sin(yawRad);
        float cos = Mth.cos(yawRad);

        // Camera-relative positions: poseStack is already translated to the entity.
        // The boom arm hinges in its vertical plane; the cable starts at the live tip.
        float boomCos = Mth.cos(state.towBoomPitch);
        float boomSin = Mth.sin(state.towBoomPitch);
        float boomReach = BOOM_PIVOT_REAR + boomCos * BOOM_LENGTH;
        float boomRelX = sin * boomReach * scale;
        float boomRelY = (BOOM_PIVOT_UP + boomSin * BOOM_LENGTH) * scale;
        float boomRelZ = -cos * boomReach * scale;
        float hookRelX = state.towHookEndX - (float) state.x;
        float hookRelY = state.towHookEndY - (float) state.y;
        float hookRelZ = state.towHookEndZ - (float) state.z;

        // Cable from boom tip to the hook, using the vanilla leash rope renderer.
        // Scaling its pose around the entity origin thickens the cable for giant
        // Tow Trucks; offset and delta are divided by the same scale so the endpoints
        // stay exactly on the boom tip and hook.
        float invScale = 1.0F / scale;
        EntityRenderState.LeashState leash = new EntityRenderState.LeashState();
        leash.offset = new Vec3(boomRelX * invScale, boomRelY * invScale, boomRelZ * invScale);
        leash.start = Vec3.ZERO;
        leash.end = new Vec3((hookRelX - boomRelX) * invScale,
                (hookRelY - boomRelY) * invScale,
                (hookRelZ - boomRelZ) * invScale);
        leash.startBlockLight = 15;
        leash.endBlockLight = 15;
        leash.startSkyLight = 15;
        leash.endSkyLight = 15;
        leash.slack = false;
        poseStack.pushPose();
        poseStack.scale(scale, scale, scale);
        collector.submitLeash(poseStack, leash);
        poseStack.popPose();

        // Spinning claw at the hook tip.
        poseStack.pushPose();
        poseStack.translate(hookRelX, hookRelY, hookRelZ);
        poseStack.rotate(Axis.YP.rotationDegrees(-state.bodyRot + state.ageInTicks * 20.0F));
        poseStack.scale(scale, scale, scale);
        collector.submitModelPart(this.hookRoot, poseStack, RenderTypes.entityCutout(TEXTURE),
                state.lightCoords, OverlayTexture.NO_OVERLAY, null);
        poseStack.popPose();
    }
}
