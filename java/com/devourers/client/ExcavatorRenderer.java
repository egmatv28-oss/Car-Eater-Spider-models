package com.devourers.client;

import com.devourers.Devourers;
import com.devourers.entity.ExcavatorDevourer;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.AABB;

public class ExcavatorRenderer extends MobRenderer<ExcavatorDevourer, DevourerRenderState, ExcavatorModel> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(
            Devourers.MODID, "textures/entity/excavator_devourer.png");

    public ExcavatorRenderer(EntityRendererProvider.Context context) {
        super(context, new ExcavatorModel(ExcavatorModel.createBodyLayer().bakeRoot()), 1.0F);
    }

    @Override
    public DevourerRenderState createRenderState() {
        return new DevourerRenderState();
    }

    @Override
    public void extractRenderState(ExcavatorDevourer entity, DevourerRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.attackProgress = entity.getAttackProgress(partialTicks);
        state.excavatorDigging = entity.isDigging();
        state.excavatorDigPhase = entity.getDigProgress(partialTicks);
        state.excavatorCarrying = entity.isCarryingDirt();
        state.excavatorTurretYaw = entity.getTurretYaw(partialTicks);
        this.model.updateGait(entity, state, partialTicks);
    }

    @Override
    public Identifier getTextureLocation(DevourerRenderState state) {
        return TEXTURE;
    }

    @Override
    protected AABB getBoundingBoxForCulling(ExcavatorDevourer entity, float partialTicks) {
        AABB box = super.getBoundingBoxForCulling(entity, partialTicks);
        if (entity.isDigging()) {
            // The arm reaches well outside the torso hitbox while working.
            box = box.inflate(1.6D, 1.0D, 1.6D);
        }
        return box;
    }
}
