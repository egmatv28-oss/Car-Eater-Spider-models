package com.devourers.client;

import java.lang.reflect.Method;

import com.devourers.Devourers;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;

public final class ClientSetup {
    // NeoForge 26.4.0.34-beta renamed DeferredClientRegister to DependentDeferredRegister.
    // Resolve the holder reflectively so one jar loads on both NeoForge builds.
    private static final Object RENDERERS = createEntityRenderers(Devourers.MODID);

    private ClientSetup() {}

    private static Object createEntityRenderers(String modId) {
        try {
            Class<?> dependent = Class.forName(
                    "net.neoforged.neoforge.client.registries.DependentDeferredRegister");
            return dependent.getMethod("createEntityRenderers", String.class).invoke(null, modId);
        } catch (ReflectiveOperationException | LinkageError ignored) {
            // NeoForge 26.4.0.0-beta and earlier.
        }
        try {
            Class<?> legacy = Class.forName(
                    "net.neoforged.neoforge.client.registries.DeferredClientRegister$EntityRenderers");
            return legacy.getConstructor(String.class).newInstance(modId);
        } catch (ReflectiveOperationException | LinkageError e) {
            throw new IllegalStateException("Unsupported NeoForge client registry API", e);
        }
    }

    private static <E extends Entity> void registerRenderer(Object renderers,
            DeferredHolder<EntityType<?>, ? extends EntityType<? extends E>> type,
            EntityRendererProvider<E> provider) {
        try {
            Method method = renderers.getClass().getMethod("registerRenderer",
                    DeferredHolder.class, EntityRendererProvider.class);
            method.invoke(renderers, type, provider);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Failed to register renderer for " + type.getId(), e);
        }
    }

    private static Identifier entityTexture(String name) {
        return Identifier.fromNamespaceAndPath(Devourers.MODID, "textures/entity/" + name + ".png");
    }

    public static void init(IEventBus modBus) {
        try {
            RENDERERS.getClass().getMethod("register", IEventBus.class).invoke(RENDERERS, modBus);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Failed to register entity renderers", e);
        }
        registerRenderer(RENDERERS, Devourers.BURGER, BurgerRenderer::new);
        registerRenderer(RENDERERS, Devourers.POOP, PoopRenderer::new);
        registerRenderer(RENDERERS, Devourers.BIG_BURGER, BigBurgerRenderer::new);
        registerRenderer(RENDERERS, Devourers.BIG_POOP, BigPoopRenderer::new);
        registerRenderer(RENDERERS, Devourers.TOW_TRUCK, TowTruckRenderer::new);
        registerRenderer(RENDERERS, Devourers.LIGHTNING_RACER, ctx -> new GenericDevourerRenderer<>(ctx,
                new LightningRacerModel(LightningRacerModel.createBodyLayer().bakeRoot()), entityTexture("lightning_racer_spider")));
        registerRenderer(RENDERERS, Devourers.IPHONE, ctx -> new GenericDevourerRenderer<>(ctx,
                new IphoneModel(IphoneModel.createBodyLayer().bakeRoot()), entityTexture("iphone_devourer")));
        registerRenderer(RENDERERS, Devourers.FORKLIFT, ForkliftRenderer::new);
        registerRenderer(RENDERERS, Devourers.HARVESTER, ctx -> new GenericDevourerRenderer<>(ctx,
                new HarvesterModel(HarvesterModel.createBodyLayer().bakeRoot()), entityTexture("harvester_combine")));
        registerRenderer(RENDERERS, Devourers.HIPPIE_VAN, ctx -> new GenericDevourerRenderer<>(ctx,
                new HippieVanModel(HippieVanModel.createBodyLayer().bakeRoot()), entityTexture("hippie_van_centipede")));
        registerRenderer(RENDERERS, Devourers.RIVAL_RACER, ctx -> new GenericDevourerRenderer<>(ctx,
                new RivalRacerModel(RivalRacerModel.createBodyLayer().bakeRoot()), entityTexture("rival_racer_beetle")));
        registerRenderer(RENDERERS, Devourers.BIG_TOW_TRUCK, TowTruckRenderer::new);
        registerRenderer(RENDERERS, Devourers.BIG_LIGHTNING_RACER, ctx -> new GenericDevourerRenderer<>(ctx,
                new LightningRacerModel(LightningRacerModel.createBodyLayer().bakeRoot()), entityTexture("lightning_racer_spider")));
        registerRenderer(RENDERERS, Devourers.BIG_IPHONE, ctx -> new GenericDevourerRenderer<>(ctx,
                new IphoneModel(IphoneModel.createBodyLayer().bakeRoot()), entityTexture("iphone_devourer")));
        registerRenderer(RENDERERS, Devourers.BIG_FORKLIFT, ForkliftRenderer::new);
        registerRenderer(RENDERERS, Devourers.BIG_HARVESTER, ctx -> new GenericDevourerRenderer<>(ctx,
                new HarvesterModel(HarvesterModel.createBodyLayer().bakeRoot()), entityTexture("harvester_combine")));
        registerRenderer(RENDERERS, Devourers.BIG_HIPPIE_VAN, ctx -> new GenericDevourerRenderer<>(ctx,
                new HippieVanModel(HippieVanModel.createBodyLayer().bakeRoot()), entityTexture("hippie_van_centipede")));
        registerRenderer(RENDERERS, Devourers.BIG_RIVAL_RACER, ctx -> new GenericDevourerRenderer<>(ctx,
                new RivalRacerModel(RivalRacerModel.createBodyLayer().bakeRoot()), entityTexture("rival_racer_beetle")));
        registerRenderer(RENDERERS, Devourers.COLA_CAN, ctx -> new GenericDevourerRenderer<>(ctx,
                new ColaCanModel(ColaCanModel.createBodyLayer().bakeRoot()), entityTexture("cola_can_devourer")));
        registerRenderer(RENDERERS, Devourers.BIG_COLA_CAN, ctx -> new GenericDevourerRenderer<>(ctx,
                new ColaCanModel(ColaCanModel.createBodyLayer().bakeRoot()), entityTexture("cola_can_devourer")));
        registerRenderer(RENDERERS, Devourers.LIGHTHOUSE, LighthouseRenderer::new);
        registerRenderer(RENDERERS, Devourers.BIG_LIGHTHOUSE, LighthouseRenderer::new);
        registerRenderer(RENDERERS, Devourers.EXCAVATOR, ExcavatorRenderer::new);
        registerRenderer(RENDERERS, Devourers.BIG_EXCAVATOR, ExcavatorRenderer::new);
        registerRenderer(RENDERERS, Devourers.PAZIK, ctx -> new GenericDevourerRenderer<>(ctx,
                new PazikModel(PazikModel.createBodyLayer().bakeRoot()), entityTexture("pazik_devourer")));
        registerRenderer(RENDERERS, Devourers.BIG_PAZIK, ctx -> new GenericDevourerRenderer<>(ctx,
                new PazikModel(PazikModel.createBodyLayer().bakeRoot()), entityTexture("pazik_devourer")));
        registerRenderer(RENDERERS, Devourers.CAR_EATER_SPIDER, ctx -> new GenericDevourerRenderer<>(ctx,
                new CarEaterSpiderModel(CarEaterSpiderModel.createBodyLayer().bakeRoot()), entityTexture("car_eater_spider")));
        registerRenderer(RENDERERS, Devourers.BIG_CAR_EATER_SPIDER, ctx -> new GenericDevourerRenderer<>(ctx,
                new CarEaterSpiderModel(CarEaterSpiderModel.createBodyLayer().bakeRoot()), entityTexture("car_eater_spider")));
        registerRenderer(RENDERERS, Devourers.KAMAZ, KamazRenderer::new);
        registerRenderer(RENDERERS, Devourers.BIG_KAMAZ, KamazRenderer::new);
    }
}
