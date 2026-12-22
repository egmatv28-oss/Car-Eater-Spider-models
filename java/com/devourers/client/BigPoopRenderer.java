package com.devourers.client;

import com.devourers.Devourers;
import com.devourers.entity.BigPoopDevourer;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;

public class BigPoopRenderer extends MobRenderer<BigPoopDevourer, DevourerRenderState, PoopModel> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(Devourers.MODID, "textures/entity/poop_devourer.png");

    public BigPoopRenderer(EntityRendererProvider.Context context) {
        super(context, new PoopModel(PoopModel.createBodyLayer().bakeRoot()), 1.0F);
    }

    @Override
    public DevourerRenderState createRenderState() {
        return new DevourerRenderState();
    }

    @Override
    public void extractRenderState(BigPoopDevourer entity, DevourerRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.attackProgress = entity.getAttackProgress(partialTicks);
        this.model.updateGait(entity, state, partialTicks);
    }

    @Override
    public Identifier getTextureLocation(DevourerRenderState state) {
        return TEXTURE;
    }
}
