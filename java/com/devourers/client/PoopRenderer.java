package com.devourers.client;

import com.devourers.Devourers;
import com.devourers.entity.PoopDevourer;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;

public class PoopRenderer extends MobRenderer<PoopDevourer, DevourerRenderState, PoopModel> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(Devourers.MODID, "textures/entity/poop_devourer.png");

    public PoopRenderer(EntityRendererProvider.Context context) {
        super(context, new PoopModel(PoopModel.createBodyLayer().bakeRoot()), 1.0F);
    }

    @Override
    public DevourerRenderState createRenderState() {
        return new DevourerRenderState();
    }

    @Override
    public void extractRenderState(PoopDevourer entity, DevourerRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.attackProgress = entity.getAttackProgress(partialTicks);
        this.model.updateGait(entity, state, partialTicks);
    }

    @Override
    public Identifier getTextureLocation(DevourerRenderState state) {
        return TEXTURE;
    }
}

