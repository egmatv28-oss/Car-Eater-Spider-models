package com.devourers.client;

import com.devourers.entity.Devourer;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;

/** One renderer class for every devourer that only differs by model and texture. */
public class GenericDevourerRenderer<T extends Devourer> extends MobRenderer<T, DevourerRenderState, DevourerModel> {
    private final Identifier texture;

    public GenericDevourerRenderer(EntityRendererProvider.Context context, DevourerModel model, Identifier texture) {
        super(context, model, 1.0F);
        this.texture = texture;
    }

    @Override
    public DevourerRenderState createRenderState() {
        return new DevourerRenderState();
    }

    @Override
    public void extractRenderState(T entity, DevourerRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.attackProgress = entity.getAttackProgress(partialTicks);
        this.model.updateGait(entity, state, partialTicks);
    }

    @Override
    public Identifier getTextureLocation(DevourerRenderState state) {
        return this.texture;
    }
}
