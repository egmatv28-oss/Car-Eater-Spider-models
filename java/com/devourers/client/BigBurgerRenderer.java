package com.devourers.client;

import com.devourers.Devourers;
import com.devourers.entity.BigBurgerDevourer;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;

public class BigBurgerRenderer extends MobRenderer<BigBurgerDevourer, DevourerRenderState, BurgerModel> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(Devourers.MODID, "textures/entity/burger_devourer.png");

    public BigBurgerRenderer(EntityRendererProvider.Context context) {
        super(context, new BurgerModel(BurgerModel.createBodyLayer().bakeRoot()), 1.2F);
    }

    @Override
    public DevourerRenderState createRenderState() {
        return new DevourerRenderState();
    }

    @Override
    public void extractRenderState(BigBurgerDevourer entity, DevourerRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.attackProgress = entity.getAttackProgress(partialTicks);
        this.model.updateGait(entity, state, partialTicks);
    }

    @Override
    public Identifier getTextureLocation(DevourerRenderState state) {
        return TEXTURE;
    }
}
