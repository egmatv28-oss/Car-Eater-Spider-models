package com.devourers;

import com.devourers.client.ClientSetup;
import com.devourers.entity.BigBurgerDevourer;
import com.devourers.entity.BigCarEaterSpider;
import com.devourers.entity.BigRivalRacerBeetle;
import com.devourers.entity.BigColaCanDevourer;
import com.devourers.entity.BigExcavatorDevourer;
import com.devourers.entity.BigHippieVanCentipede;
import com.devourers.entity.BigHarvesterCombine;
import com.devourers.entity.BigForkliftCrab;
import com.devourers.entity.BigIphoneDevourer;
import com.devourers.entity.BigKamazDevourer;
import com.devourers.entity.BigLightningRacerSpider;
import com.devourers.entity.BigLighthouseDevourer;
import com.devourers.entity.BigTowTruckSpider;
import com.devourers.entity.BigPazikDevourer;
import com.devourers.entity.BigPoopDevourer;
import com.devourers.entity.BurgerDevourer;
import com.devourers.entity.CarEaterSpider;
import com.devourers.entity.RivalRacerBeetle;
import com.devourers.entity.ColaCanDevourer;
import com.devourers.entity.ExcavatorDevourer;
import com.devourers.entity.HippieVanCentipede;
import com.devourers.entity.HarvesterCombine;
import com.devourers.entity.ForkliftCrab;
import com.devourers.entity.IphoneDevourer;
import com.devourers.entity.KamazDevourer;
import com.devourers.entity.LightningRacerSpider;
import com.devourers.entity.LighthouseDevourer;
import com.devourers.entity.TowTruckSpider;
import com.devourers.entity.PazikDevourer;
import com.devourers.entity.PoopDevourer;

import com.mojang.logging.LogUtils;
import org.slf4j.Logger;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod(Devourers.MODID)
public class Devourers {
    public static final String MODID = "devourers";
    private static final Logger LOGGER = LogUtils.getLogger();

    public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(Registries.ENTITY_TYPE, MODID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MODID);

    public static final DeferredHolder<EntityType<?>, EntityType<BurgerDevourer>> BURGER = ENTITIES.register(
            "burger_devourer",
            () -> EntityType.Builder.of(BurgerDevourer::new, MobCategory.MONSTER)
                    .sized(2.1F, 2.2F)
                    .eyeHeight(1.8F)
                    .clientTrackingRange(10)
                    .updateInterval(1)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(MODID, "burger_devourer"))));

    public static final DeferredHolder<EntityType<?>, EntityType<PoopDevourer>> POOP = ENTITIES.register(
            "poop_devourer",
            () -> EntityType.Builder.of(PoopDevourer::new, MobCategory.MONSTER)
                    .sized(1.9F, 1.9F)
                    .eyeHeight(1.4F)
                    .clientTrackingRange(10)
                    .updateInterval(1)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(MODID, "poop_devourer"))));

    public static final DeferredHolder<EntityType<?>, EntityType<BigBurgerDevourer>> BIG_BURGER = ENTITIES.register(
            "big_burger_devourer",
            () -> EntityType.Builder.of(BigBurgerDevourer::new, MobCategory.MONSTER)
                    .sized(2.1F, 2.2F)
                    .eyeHeight(1.8F)
                    .clientTrackingRange(14)
                    .updateInterval(1)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(MODID, "big_burger_devourer"))));

    public static final DeferredHolder<EntityType<?>, EntityType<BigPoopDevourer>> BIG_POOP = ENTITIES.register(
            "big_poop_devourer",
            () -> EntityType.Builder.of(BigPoopDevourer::new, MobCategory.MONSTER)
                    .sized(1.9F, 1.9F)
                    .eyeHeight(1.4F)
                    .clientTrackingRange(14)
                    .updateInterval(1)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(MODID, "big_poop_devourer"))));

    public static final DeferredHolder<EntityType<?>, EntityType<TowTruckSpider>> TOW_TRUCK = ENTITIES.register(
            "tow_truck_spider",
            () -> EntityType.Builder.of(TowTruckSpider::new, MobCategory.MONSTER)
                    .sized(1.95F, 1.87F)
                    .eyeHeight(1.40F)
                    .clientTrackingRange(10)
                    .updateInterval(1)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(MODID, "tow_truck_spider"))));

    public static final DeferredHolder<EntityType<?>, EntityType<LightningRacerSpider>> LIGHTNING_RACER = ENTITIES.register(
            "lightning_racer_spider",
            () -> EntityType.Builder.of(LightningRacerSpider::new, MobCategory.MONSTER)
                    .sized(1.95F, 1.90F)
                    .eyeHeight(1.42F)
                    .clientTrackingRange(10)
                    .updateInterval(1)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(MODID, "lightning_racer_spider"))));

    public static final DeferredHolder<EntityType<?>, EntityType<IphoneDevourer>> IPHONE = ENTITIES.register(
            "iphone_devourer",
            () -> EntityType.Builder.of(IphoneDevourer::new, MobCategory.MONSTER)
                    .sized(1.15F, 2.40F)
                    .eyeHeight(1.80F)
                    .clientTrackingRange(10)
                    .updateInterval(1)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(MODID, "iphone_devourer"))));

    public static final DeferredHolder<EntityType<?>, EntityType<ForkliftCrab>> FORKLIFT = ENTITIES.register(
            "forklift_crab",
            () -> EntityType.Builder.of(ForkliftCrab::new, MobCategory.MONSTER)
                    .sized(1.25F, 2.14F)
                    .eyeHeight(1.60F)
                    .clientTrackingRange(10)
                    .updateInterval(1)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(MODID, "forklift_crab"))));

    public static final DeferredHolder<EntityType<?>, EntityType<HarvesterCombine>> HARVESTER = ENTITIES.register(
            "harvester_combine",
            () -> EntityType.Builder.of(HarvesterCombine::new, MobCategory.MONSTER)
                    .sized(2.02F, 2.25F)
                    .eyeHeight(1.69F)
                    .clientTrackingRange(10)
                    .updateInterval(1)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(MODID, "harvester_combine"))));

    public static final DeferredHolder<EntityType<?>, EntityType<HippieVanCentipede>> HIPPIE_VAN = ENTITIES.register(
            "hippie_van_centipede",
            () -> EntityType.Builder.of(HippieVanCentipede::new, MobCategory.MONSTER)
                    .sized(1.56F, 1.97F)
                    .eyeHeight(1.48F)
                    .clientTrackingRange(10)
                    .updateInterval(1)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(MODID, "hippie_van_centipede"))));

    public static final DeferredHolder<EntityType<?>, EntityType<RivalRacerBeetle>> RIVAL_RACER = ENTITIES.register(
            "rival_racer_beetle",
            () -> EntityType.Builder.of(RivalRacerBeetle::new, MobCategory.MONSTER)
                    .sized(1.95F, 1.84F)
                    .eyeHeight(1.38F)
                    .clientTrackingRange(10)
                    .updateInterval(1)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(MODID, "rival_racer_beetle"))));

    public static final DeferredHolder<EntityType<?>, EntityType<BigTowTruckSpider>> BIG_TOW_TRUCK = ENTITIES.register(
            "big_tow_truck_spider",
            () -> EntityType.Builder.of(BigTowTruckSpider::new, MobCategory.MONSTER)
                    .sized(1.95F, 1.87F)
                    .eyeHeight(1.40F)
                    .clientTrackingRange(14)
                    .updateInterval(1)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(MODID, "big_tow_truck_spider"))));

    public static final DeferredHolder<EntityType<?>, EntityType<BigLightningRacerSpider>> BIG_LIGHTNING_RACER = ENTITIES.register(
            "big_lightning_racer_spider",
            () -> EntityType.Builder.of(BigLightningRacerSpider::new, MobCategory.MONSTER)
                    .sized(1.95F, 1.90F)
                    .eyeHeight(1.42F)
                    .clientTrackingRange(14)
                    .updateInterval(1)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(MODID, "big_lightning_racer_spider"))));

    public static final DeferredHolder<EntityType<?>, EntityType<BigIphoneDevourer>> BIG_IPHONE = ENTITIES.register(
            "big_iphone_devourer",
            () -> EntityType.Builder.of(BigIphoneDevourer::new, MobCategory.MONSTER)
                    .sized(1.15F, 2.40F)
                    .eyeHeight(1.80F)
                    .clientTrackingRange(14)
                    .updateInterval(1)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(MODID, "big_iphone_devourer"))));

    public static final DeferredHolder<EntityType<?>, EntityType<BigForkliftCrab>> BIG_FORKLIFT = ENTITIES.register(
            "big_forklift_crab",
            () -> EntityType.Builder.of(BigForkliftCrab::new, MobCategory.MONSTER)
                    .sized(1.25F, 2.14F)
                    .eyeHeight(1.60F)
                    .clientTrackingRange(14)
                    .updateInterval(1)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(MODID, "big_forklift_crab"))));

    public static final DeferredHolder<EntityType<?>, EntityType<BigHarvesterCombine>> BIG_HARVESTER = ENTITIES.register(
            "big_harvester_combine",
            () -> EntityType.Builder.of(BigHarvesterCombine::new, MobCategory.MONSTER)
                    .sized(2.02F, 2.25F)
                    .eyeHeight(1.69F)
                    .clientTrackingRange(14)
                    .updateInterval(1)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(MODID, "big_harvester_combine"))));

    public static final DeferredHolder<EntityType<?>, EntityType<BigHippieVanCentipede>> BIG_HIPPIE_VAN = ENTITIES.register(
            "big_hippie_van_centipede",
            () -> EntityType.Builder.of(BigHippieVanCentipede::new, MobCategory.MONSTER)
                    .sized(1.56F, 1.97F)
                    .eyeHeight(1.48F)
                    .clientTrackingRange(14)
                    .updateInterval(1)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(MODID, "big_hippie_van_centipede"))));

    public static final DeferredHolder<EntityType<?>, EntityType<BigRivalRacerBeetle>> BIG_RIVAL_RACER = ENTITIES.register(
            "big_rival_racer_beetle",
            () -> EntityType.Builder.of(BigRivalRacerBeetle::new, MobCategory.MONSTER)
                    .sized(1.95F, 1.84F)
                    .eyeHeight(1.38F)
                    .clientTrackingRange(14)
                    .updateInterval(1)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(MODID, "big_rival_racer_beetle"))));

    public static final DeferredHolder<EntityType<?>, EntityType<ColaCanDevourer>> COLA_CAN = ENTITIES.register(
            "cola_can_devourer",
            () -> EntityType.Builder.of(ColaCanDevourer::new, MobCategory.MONSTER)
                    .sized(1.18F, 2.60F)
                    .eyeHeight(1.95F)
                    .clientTrackingRange(10)
                    .updateInterval(1)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(MODID, "cola_can_devourer"))));

    public static final DeferredHolder<EntityType<?>, EntityType<BigColaCanDevourer>> BIG_COLA_CAN = ENTITIES.register(
            "big_cola_can_devourer",
            () -> EntityType.Builder.of(BigColaCanDevourer::new, MobCategory.MONSTER)
                    .sized(1.18F, 2.60F)
                    .eyeHeight(1.95F)
                    .clientTrackingRange(14)
                    .updateInterval(1)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(MODID, "big_cola_can_devourer"))));

    public static final DeferredHolder<EntityType<?>, EntityType<LighthouseDevourer>> LIGHTHOUSE = ENTITIES.register(
            "lighthouse_devourer",
            () -> EntityType.Builder.of(LighthouseDevourer::new, MobCategory.MONSTER)
                    .sized(1.32F, 3.45F)
                    .eyeHeight(2.35F)
                    .clientTrackingRange(10)
                    .updateInterval(1)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(MODID, "lighthouse_devourer"))));

    public static final DeferredHolder<EntityType<?>, EntityType<BigLighthouseDevourer>> BIG_LIGHTHOUSE = ENTITIES.register(
            "big_lighthouse_devourer",
            () -> EntityType.Builder.of(BigLighthouseDevourer::new, MobCategory.MONSTER)
                    .sized(1.32F, 3.45F)
                    .eyeHeight(2.35F)
                    .clientTrackingRange(14)
                    .updateInterval(1)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(MODID, "big_lighthouse_devourer"))));

    public static final DeferredHolder<EntityType<?>, EntityType<ExcavatorDevourer>> EXCAVATOR = ENTITIES.register(
            "excavator_devourer",
            () -> EntityType.Builder.of(ExcavatorDevourer::new, MobCategory.MONSTER)
                    .sized(1.54F, 2.24F)
                    .eyeHeight(1.68F)
                    .clientTrackingRange(10)
                    .updateInterval(1)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(MODID, "excavator_devourer"))));

    public static final DeferredHolder<EntityType<?>, EntityType<BigExcavatorDevourer>> BIG_EXCAVATOR = ENTITIES.register(
            "big_excavator_devourer",
            () -> EntityType.Builder.of(BigExcavatorDevourer::new, MobCategory.MONSTER)
                    .sized(1.54F, 2.24F)
                    .eyeHeight(1.68F)
                    .clientTrackingRange(14)
                    .updateInterval(1)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(MODID, "big_excavator_devourer"))));

    public static final DeferredHolder<EntityType<?>, EntityType<PazikDevourer>> PAZIK = ENTITIES.register(
            "pazik_devourer",
            () -> EntityType.Builder.of(PazikDevourer::new, MobCategory.MONSTER)
                    .sized(1.57F, 1.71F)
                    .eyeHeight(1.28F)
                    .clientTrackingRange(10)
                    .updateInterval(1)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(MODID, "pazik_devourer"))));

    public static final DeferredHolder<EntityType<?>, EntityType<BigPazikDevourer>> BIG_PAZIK = ENTITIES.register(
            "big_pazik_devourer",
            () -> EntityType.Builder.of(BigPazikDevourer::new, MobCategory.MONSTER)
                    .sized(1.57F, 1.71F)
                    .eyeHeight(1.28F)
                    .clientTrackingRange(14)
                    .updateInterval(1)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(MODID, "big_pazik_devourer"))));

    public static final DeferredHolder<EntityType<?>, EntityType<CarEaterSpider>> CAR_EATER_SPIDER = ENTITIES.register(
            "car_eater_spider",
            () -> EntityType.Builder.of(CarEaterSpider::new, MobCategory.MONSTER)
                    .sized(2.06F, 1.56F)
                    .eyeHeight(1.17F)
                    .clientTrackingRange(10)
                    .updateInterval(1)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(MODID, "car_eater_spider"))));

    public static final DeferredHolder<EntityType<?>, EntityType<BigCarEaterSpider>> BIG_CAR_EATER_SPIDER = ENTITIES.register(
            "big_car_eater_spider",
            () -> EntityType.Builder.of(BigCarEaterSpider::new, MobCategory.MONSTER)
                    .sized(2.06F, 1.56F)
                    .eyeHeight(1.17F)
                    .clientTrackingRange(14)
                    .updateInterval(1)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(MODID, "big_car_eater_spider"))));

    public static final DeferredHolder<EntityType<?>, EntityType<KamazDevourer>> KAMAZ = ENTITIES.register(
            "kamaz_devourer",
            () -> EntityType.Builder.of(KamazDevourer::new, MobCategory.MONSTER)
                    .sized(2.35F, 2.15F)
                    .eyeHeight(1.65F)
                    .clientTrackingRange(10)
                    .updateInterval(1)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(MODID, "kamaz_devourer"))));

    public static final DeferredHolder<EntityType<?>, EntityType<BigKamazDevourer>> BIG_KAMAZ = ENTITIES.register(
            "big_kamaz_devourer",
            () -> EntityType.Builder.of(BigKamazDevourer::new, MobCategory.MONSTER)
                    .sized(2.35F, 2.15F)
                    .eyeHeight(1.65F)
                    .clientTrackingRange(14)
                    .updateInterval(1)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(MODID, "big_kamaz_devourer"))));

    public static final DeferredItem<SpawnEggItem> BURGER_SPAWN_EGG = ITEMS.registerItem(
            "burger_spawn_egg", SpawnEggItem::new, p -> p.spawns(BURGER.get()));

    public static final DeferredItem<SpawnEggItem> POOP_SPAWN_EGG = ITEMS.registerItem(
            "poop_spawn_egg", SpawnEggItem::new, p -> p.spawns(POOP.get()));

    public static final DeferredItem<SpawnEggItem> BIG_BURGER_SPAWN_EGG = ITEMS.registerItem(
            "big_burger_spawn_egg", SpawnEggItem::new, p -> p.spawns(BIG_BURGER.get()));

    public static final DeferredItem<SpawnEggItem> BIG_POOP_SPAWN_EGG = ITEMS.registerItem(
            "big_poop_spawn_egg", SpawnEggItem::new, p -> p.spawns(BIG_POOP.get()));

    public static final DeferredItem<SpawnEggItem> TOW_TRUCK_SPAWN_EGG = ITEMS.registerItem(
            "tow_truck_spawn_egg", SpawnEggItem::new, p -> p.spawns(TOW_TRUCK.get()));

    public static final DeferredItem<SpawnEggItem> LIGHTNING_RACER_SPAWN_EGG = ITEMS.registerItem(
            "lightning_racer_spawn_egg", SpawnEggItem::new, p -> p.spawns(LIGHTNING_RACER.get()));

    public static final DeferredItem<SpawnEggItem> IPHONE_SPAWN_EGG = ITEMS.registerItem(
            "iphone_spawn_egg", SpawnEggItem::new, p -> p.spawns(IPHONE.get()));

    public static final DeferredItem<SpawnEggItem> FORKLIFT_SPAWN_EGG = ITEMS.registerItem(
            "forklift_spawn_egg", SpawnEggItem::new, p -> p.spawns(FORKLIFT.get()));

    public static final DeferredItem<SpawnEggItem> HARVESTER_SPAWN_EGG = ITEMS.registerItem(
            "harvester_spawn_egg", SpawnEggItem::new, p -> p.spawns(HARVESTER.get()));

    public static final DeferredItem<SpawnEggItem> HIPPIE_VAN_SPAWN_EGG = ITEMS.registerItem(
            "hippie_van_spawn_egg", SpawnEggItem::new, p -> p.spawns(HIPPIE_VAN.get()));

    public static final DeferredItem<SpawnEggItem> RIVAL_RACER_SPAWN_EGG = ITEMS.registerItem(
            "rival_racer_spawn_egg", SpawnEggItem::new, p -> p.spawns(RIVAL_RACER.get()));

    public static final DeferredItem<SpawnEggItem> BIG_TOW_TRUCK_SPAWN_EGG = ITEMS.registerItem(
            "big_tow_truck_spawn_egg", SpawnEggItem::new, p -> p.spawns(BIG_TOW_TRUCK.get()));

    public static final DeferredItem<SpawnEggItem> BIG_LIGHTNING_RACER_SPAWN_EGG = ITEMS.registerItem(
            "big_lightning_racer_spawn_egg", SpawnEggItem::new, p -> p.spawns(BIG_LIGHTNING_RACER.get()));

    public static final DeferredItem<SpawnEggItem> BIG_IPHONE_SPAWN_EGG = ITEMS.registerItem(
            "big_iphone_spawn_egg", SpawnEggItem::new, p -> p.spawns(BIG_IPHONE.get()));

    public static final DeferredItem<SpawnEggItem> BIG_FORKLIFT_SPAWN_EGG = ITEMS.registerItem(
            "big_forklift_spawn_egg", SpawnEggItem::new, p -> p.spawns(BIG_FORKLIFT.get()));

    public static final DeferredItem<SpawnEggItem> BIG_HARVESTER_SPAWN_EGG = ITEMS.registerItem(
            "big_harvester_spawn_egg", SpawnEggItem::new, p -> p.spawns(BIG_HARVESTER.get()));

    public static final DeferredItem<SpawnEggItem> BIG_HIPPIE_VAN_SPAWN_EGG = ITEMS.registerItem(
            "big_hippie_van_spawn_egg", SpawnEggItem::new, p -> p.spawns(BIG_HIPPIE_VAN.get()));

    public static final DeferredItem<SpawnEggItem> BIG_RIVAL_RACER_SPAWN_EGG = ITEMS.registerItem(
            "big_rival_racer_spawn_egg", SpawnEggItem::new, p -> p.spawns(BIG_RIVAL_RACER.get()));

    public static final DeferredItem<SpawnEggItem> COLA_SPAWN_EGG = ITEMS.registerItem(
            "cola_spawn_egg", SpawnEggItem::new, p -> p.spawns(COLA_CAN.get()));

    public static final DeferredItem<SpawnEggItem> BIG_COLA_SPAWN_EGG = ITEMS.registerItem(
            "big_cola_spawn_egg", SpawnEggItem::new, p -> p.spawns(BIG_COLA_CAN.get()));

    public static final DeferredItem<SpawnEggItem> LIGHTHOUSE_SPAWN_EGG = ITEMS.registerItem(
            "lighthouse_spawn_egg", SpawnEggItem::new, p -> p.spawns(LIGHTHOUSE.get()));

    public static final DeferredItem<SpawnEggItem> BIG_LIGHTHOUSE_SPAWN_EGG = ITEMS.registerItem(
            "big_lighthouse_spawn_egg", SpawnEggItem::new, p -> p.spawns(BIG_LIGHTHOUSE.get()));

    public static final DeferredItem<SpawnEggItem> EXCAVATOR_SPAWN_EGG = ITEMS.registerItem(
            "excavator_spawn_egg", SpawnEggItem::new, p -> p.spawns(EXCAVATOR.get()));

    public static final DeferredItem<SpawnEggItem> BIG_EXCAVATOR_SPAWN_EGG = ITEMS.registerItem(
            "big_excavator_spawn_egg", SpawnEggItem::new, p -> p.spawns(BIG_EXCAVATOR.get()));

    public static final DeferredItem<SpawnEggItem> PAZIK_SPAWN_EGG = ITEMS.registerItem(
            "pazik_spawn_egg", SpawnEggItem::new, p -> p.spawns(PAZIK.get()));

    public static final DeferredItem<SpawnEggItem> BIG_PAZIK_SPAWN_EGG = ITEMS.registerItem(
            "big_pazik_spawn_egg", SpawnEggItem::new, p -> p.spawns(BIG_PAZIK.get()));

    public static final DeferredItem<SpawnEggItem> CAR_EATER_SPIDER_SPAWN_EGG = ITEMS.registerItem(
            "car_eater_spider_spawn_egg", SpawnEggItem::new, p -> p.spawns(CAR_EATER_SPIDER.get()));

    public static final DeferredItem<SpawnEggItem> BIG_CAR_EATER_SPIDER_SPAWN_EGG = ITEMS.registerItem(
            "big_car_eater_spider_spawn_egg", SpawnEggItem::new, p -> p.spawns(BIG_CAR_EATER_SPIDER.get()));

    public static final DeferredItem<SpawnEggItem> KAMAZ_SPAWN_EGG = ITEMS.registerItem(
            "kamaz_spawn_egg", SpawnEggItem::new, p -> p.spawns(KAMAZ.get()));

    public static final DeferredItem<SpawnEggItem> BIG_KAMAZ_SPAWN_EGG = ITEMS.registerItem(
            "big_kamaz_spawn_egg", SpawnEggItem::new, p -> p.spawns(BIG_KAMAZ.get()));

    public Devourers(IEventBus modEventBus, ModContainer modContainer) {
        DevourerDebug.log("SESSION", "mod loaded at " + java.time.LocalDateTime.now());
        ENTITIES.register(modEventBus);
        ITEMS.register(modEventBus);

        modEventBus.addListener(this::addCreative);
        modEventBus.addListener(this::registerAttributes);

        if (FMLEnvironment.getDist() == Dist.CLIENT) {
            ClientSetup.init(modEventBus);
        }
    }

    private void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.SPAWN_EGGS) {
            event.accept(BURGER_SPAWN_EGG.get());
            event.accept(POOP_SPAWN_EGG.get());
            event.accept(BIG_BURGER_SPAWN_EGG.get());
            event.accept(BIG_POOP_SPAWN_EGG.get());
            event.accept(TOW_TRUCK_SPAWN_EGG.get());
            event.accept(LIGHTNING_RACER_SPAWN_EGG.get());
            event.accept(IPHONE_SPAWN_EGG.get());
            event.accept(FORKLIFT_SPAWN_EGG.get());
            event.accept(HARVESTER_SPAWN_EGG.get());
            event.accept(HIPPIE_VAN_SPAWN_EGG.get());
            event.accept(RIVAL_RACER_SPAWN_EGG.get());
            event.accept(BIG_TOW_TRUCK_SPAWN_EGG.get());
            event.accept(BIG_LIGHTNING_RACER_SPAWN_EGG.get());
            event.accept(BIG_IPHONE_SPAWN_EGG.get());
            event.accept(BIG_FORKLIFT_SPAWN_EGG.get());
            event.accept(BIG_HARVESTER_SPAWN_EGG.get());
            event.accept(BIG_HIPPIE_VAN_SPAWN_EGG.get());
            event.accept(BIG_RIVAL_RACER_SPAWN_EGG.get());
            event.accept(COLA_SPAWN_EGG.get());
            event.accept(BIG_COLA_SPAWN_EGG.get());
            event.accept(LIGHTHOUSE_SPAWN_EGG.get());
            event.accept(BIG_LIGHTHOUSE_SPAWN_EGG.get());
            event.accept(EXCAVATOR_SPAWN_EGG.get());
            event.accept(BIG_EXCAVATOR_SPAWN_EGG.get());
            event.accept(PAZIK_SPAWN_EGG.get());
            event.accept(BIG_PAZIK_SPAWN_EGG.get());
            event.accept(CAR_EATER_SPIDER_SPAWN_EGG.get());
            event.accept(BIG_CAR_EATER_SPIDER_SPAWN_EGG.get());
            event.accept(KAMAZ_SPAWN_EGG.get());
            event.accept(BIG_KAMAZ_SPAWN_EGG.get());
        }
    }

    private void registerAttributes(EntityAttributeCreationEvent event) {
        LOGGER.info("Registering devourer attributes");
        event.put(BURGER.get(), BurgerDevourer.createAttributes().build());
        event.put(POOP.get(), PoopDevourer.createAttributes().build());
        event.put(BIG_BURGER.get(), BigBurgerDevourer.createAttributes().build());
        event.put(BIG_POOP.get(), BigPoopDevourer.createAttributes().build());
        event.put(TOW_TRUCK.get(), TowTruckSpider.createAttributes().build());
        event.put(LIGHTNING_RACER.get(), LightningRacerSpider.createAttributes().build());
        event.put(IPHONE.get(), IphoneDevourer.createAttributes().build());
        event.put(FORKLIFT.get(), ForkliftCrab.createAttributes().build());
        event.put(HARVESTER.get(), HarvesterCombine.createAttributes().build());
        event.put(HIPPIE_VAN.get(), HippieVanCentipede.createAttributes().build());
        event.put(RIVAL_RACER.get(), RivalRacerBeetle.createAttributes().build());
        event.put(BIG_TOW_TRUCK.get(), BigTowTruckSpider.createAttributes().build());
        event.put(BIG_LIGHTNING_RACER.get(), BigLightningRacerSpider.createAttributes().build());
        event.put(BIG_IPHONE.get(), BigIphoneDevourer.createAttributes().build());
        event.put(BIG_FORKLIFT.get(), BigForkliftCrab.createAttributes().build());
        event.put(BIG_HARVESTER.get(), BigHarvesterCombine.createAttributes().build());
        event.put(BIG_HIPPIE_VAN.get(), BigHippieVanCentipede.createAttributes().build());
        event.put(BIG_RIVAL_RACER.get(), BigRivalRacerBeetle.createAttributes().build());
        event.put(COLA_CAN.get(), ColaCanDevourer.createAttributes().build());
        event.put(BIG_COLA_CAN.get(), BigColaCanDevourer.createAttributes().build());
        event.put(LIGHTHOUSE.get(), LighthouseDevourer.createAttributes().build());
        event.put(BIG_LIGHTHOUSE.get(), BigLighthouseDevourer.createAttributes().build());
        event.put(EXCAVATOR.get(), ExcavatorDevourer.createAttributes().build());
        event.put(BIG_EXCAVATOR.get(), BigExcavatorDevourer.createAttributes().build());
        event.put(PAZIK.get(), PazikDevourer.createAttributes().build());
        event.put(BIG_PAZIK.get(), BigPazikDevourer.createAttributes().build());
        event.put(CAR_EATER_SPIDER.get(), CarEaterSpider.createAttributes().build());
        event.put(BIG_CAR_EATER_SPIDER.get(), BigCarEaterSpider.createAttributes().build());
        event.put(KAMAZ.get(), KamazDevourer.createAttributes().build());
        event.put(BIG_KAMAZ.get(), BigKamazDevourer.createAttributes().build());
    }
}
