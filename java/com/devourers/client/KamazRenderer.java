package com.devourers.client;

import com.devourers.Devourers;
import com.devourers.entity.KamazDevourer;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;

public class KamazRenderer extends GenericDevourerRenderer<KamazDevourer> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(
            Devourers.MODID, "textures/entity/kamaz_devourer.png");

    public KamazRenderer(EntityRendererProvider.Context context) {
        super(context, new KamazModel(KamazModel.createBodyLayer().bakeRoot()), TEXTURE);
    }

    @Override
    public DevourerRenderState createRenderState() {
        return new DevourerRenderState();
    }

    @Override
    public void extractRenderState(KamazDevourer entity, DevourerRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.kamazBedLift = entity.getBedLift(partialTicks);
        state.kamazSandVisible = entity.isSandVisible();
    }
}
