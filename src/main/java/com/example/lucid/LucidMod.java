package com.example.lucid;

import org.slf4j.Logger;

import com.mojang.logging.LogUtils;
import com.mojang.serialization.MapCodec;

import java.util.List;
import java.util.function.Consumer;

import com.example.lucid.entity.SlashFieldEntity;
import com.example.lucid.entity.WindigoEntity;
import com.example.lucid.entity.GrapplingHookEntity;
import com.example.lucid.item.GrapplingGunItem;
import com.example.lucid.worldgen.WindigoMountainBiomeSource;
import com.example.lucid.worldgen.WindigoMountainDensityFunction;
import com.example.lucid.worldgen.WindigoRuinedHutFeature;

import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.FunctionGameTestInstance;
import net.minecraft.gametest.framework.GameTestEnvironments;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.GameTestInstance;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.equipment.ArmorMaterials;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

// The value here should match an entry in the META-INF/neoforge.mods.toml file
@Mod(LucidMod.MODID)
public class LucidMod {
    // Define mod id in a common place for everything to reference
    public static final String MODID = "lucid";
    // Directly reference a slf4j logger
    public static final Logger LOGGER = LogUtils.getLogger();
    private static final ResourceKey<EquipmentAsset> WINDIGO_BOOTS_ASSET = ResourceKey.create(
            EquipmentAssets.ROOT_ID,
            Identifier.fromNamespaceAndPath(MODID, "windigo_boots"));
    // Create a Deferred Register to hold Blocks which will all be registered under the "testmod" namespace
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(MODID);
    // Create a Deferred Register to hold Items which will all be registered under the "testmod" namespace
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MODID);
    public static final DeferredRegister.Entities ENTITIES = DeferredRegister.createEntities(MODID);
    public static final DeferredRegister<SoundEvent> SOUND_EVENTS =
            DeferredRegister.create(Registries.SOUND_EVENT, MODID);
    public static final DeferredRegister<MapCodec<? extends BiomeSource>> BIOME_SOURCES =
            DeferredRegister.create(Registries.BIOME_SOURCE, MODID);
    public static final DeferredRegister<MapCodec<? extends DensityFunction>> DENSITY_FUNCTION_TYPES =
            DeferredRegister.create(Registries.DENSITY_FUNCTION_TYPE, MODID);
    public static final DeferredRegister<Feature<?>> FEATURES =
            DeferredRegister.create(Registries.FEATURE, MODID);
    // Create a Deferred Register to hold CreativeModeTabs which will all be registered under the "testmod" namespace
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MODID);
    // Create a Deferred Register to hold GameTest functions which will all be registered under the "testmod" namespace
    public static final DeferredRegister<Consumer<GameTestHelper>> TEST_FUNCTIONS = DeferredRegister.create(Registries.TEST_FUNCTION, MODID);

    // Creates a new Block with the id "testmod:example_block", combining the namespace and path
    public static final DeferredBlock<Block> EXAMPLE_BLOCK = BLOCKS.registerSimpleBlock("example_block", p -> p.mapColor(MapColor.STONE));
    // Creates a new BlockItem with the id "testmod:example_block", combining the namespace and path
    public static final DeferredItem<BlockItem> EXAMPLE_BLOCK_ITEM = ITEMS.registerSimpleBlockItem("example_block", EXAMPLE_BLOCK);

    // Creates a new food item with the id "testmod:example_id", nutrition 1 and saturation 2
    public static final DeferredItem<Item> EXAMPLE_ITEM = ITEMS.registerSimpleItem("example_item", p -> p.food(new FoodProperties.Builder()
            .alwaysEdible().nutrition(1).saturationModifier(2f).build()));

    public static final DeferredHolder<EntityType<?>, EntityType<WindigoEntity>> WINDIGO = ENTITIES.registerEntityType(
            "windigo", WindigoEntity::new, MobCategory.MONSTER,
            builder -> builder.sized(1.25F, 3.1F).clientTrackingRange(10));
    public static final DeferredHolder<EntityType<?>, EntityType<SlashFieldEntity>> WINDIGO_SLASH_FIELD = ENTITIES.registerEntityType(
            "windigo_slash_field", SlashFieldEntity::new, MobCategory.MISC,
            builder -> builder.sized(6.5F, 1.0F).clientTrackingRange(10).updateInterval(1).noSave().noSummon());
    public static final DeferredHolder<EntityType<?>, EntityType<GrapplingHookEntity>> GRAPPLING_HOOK = ENTITIES.registerEntityType(
            "grappling_hook", GrapplingHookEntity::new, MobCategory.MISC,
            builder -> builder.sized(0.35F, 0.35F).clientTrackingRange(12).updateInterval(1).noSave().noSummon());
    public static final DeferredItem<SpawnEggItem> WINDIGO_SPAWN_EGG = ITEMS.registerItem(
            "windigo_spawn_egg", SpawnEggItem::new, properties -> properties.spawnEgg(WINDIGO.get()));
    public static final DeferredItem<Item> WINDIGO_LEATHER = ITEMS.registerSimpleItem("windigo_leather");
    public static final DeferredItem<Item> WINDIGO_BOOTS = ITEMS.registerSimpleItem(
            "windigo_boots", LucidMod::windigoBootProperties);
    public static final DeferredItem<GrapplingGunItem> GRAPPLING_GUN = ITEMS.registerItem(
            "grappling_gun", GrapplingGunItem::new, properties -> properties.stacksTo(1));
    public static final DeferredHolder<SoundEvent, SoundEvent> WINDIGO_AGGRO =
            registerSound("windigo_aggro", 80.0F);
    public static final DeferredHolder<SoundEvent, SoundEvent> WINDIGO_CALL =
            registerSound("windigo_call", 64.0F);
    public static final DeferredHolder<SoundEvent, SoundEvent> WINDIGO_CALM =
            registerSound("windigo_calm", 32.0F);
    public static final DeferredHolder<SoundEvent, SoundEvent> WINDIGO_LONG_ROAR =
            registerSound("windigo_long_roar", 100.0F);
    public static final DeferredHolder<SoundEvent, SoundEvent> WINDIGO_ROAR_2 =
            registerSound("windigo_roar_2", 64.0F);
    public static final DeferredHolder<SoundEvent, SoundEvent> WINDIGO_ROAR_3 =
            registerSound("windigo_roar_3", 64.0F);
    public static final DeferredHolder<SoundEvent, SoundEvent> WINDIGO_SCREECH =
            registerSound("windigo_screech", 72.0F);
    public static final DeferredHolder<MapCodec<? extends BiomeSource>, MapCodec<WindigoMountainBiomeSource>>
            WINDIGO_MOUNTAIN_BIOME_SOURCE = BIOME_SOURCES.register(
                    "windigo_mountains", () -> WindigoMountainBiomeSource.CODEC);
    public static final DeferredHolder<MapCodec<? extends DensityFunction>, MapCodec<WindigoMountainDensityFunction>>
            WINDIGO_MOUNTAIN_DENSITY = DENSITY_FUNCTION_TYPES.register(
                    "windigo_mountain", () -> WindigoMountainDensityFunction.CODEC.codec());
    public static final DeferredHolder<Feature<?>, WindigoRuinedHutFeature> WINDIGO_RUINED_HUT =
            FEATURES.register("windigo_ruined_hut", WindigoRuinedHutFeature::new);

    // Creates a creative tab with the id "testmod:example_tab" for the example item, that is placed after the combat tab
    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> EXAMPLE_TAB = CREATIVE_MODE_TABS.register("example_tab", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.lucid")) //The language key for the title of your CreativeModeTab
            .withTabsBefore(CreativeModeTabs.COMBAT)
            .icon(() -> EXAMPLE_ITEM.get().getDefaultInstance())
            .displayItems((parameters, output) -> {
                output.accept(EXAMPLE_ITEM.get()); // Add the example item to the tab. For your own tabs, this method is preferred over the event
                output.accept(WINDIGO_SPAWN_EGG.get());
                output.accept(WINDIGO_LEATHER.get());
                output.accept(WINDIGO_BOOTS.get());
                output.accept(GRAPPLING_GUN.get());
            }).build());

    // GameTest functions registered under lucid namespace for runGameTestServer
    public static final DeferredHolder<Consumer<GameTestHelper>, Consumer<GameTestHelper>> TRIVIAL_ADDITION =
            TEST_FUNCTIONS.register("trivial_addition", () -> ExampleGameTests::trivialAddition);
    public static final DeferredHolder<Consumer<GameTestHelper>, Consumer<GameTestHelper>> TRIVIAL_MULTIPLICATION =
            TEST_FUNCTIONS.register("trivial_multiplication", () -> ExampleGameTests::trivialMultiplication);
    public static final DeferredHolder<Consumer<GameTestHelper>, Consumer<GameTestHelper>> WINDIGO_DASH_BEHAVIOR =
            TEST_FUNCTIONS.register("windigo_dash_behavior", () -> ExampleGameTests::windigoDashTracksTargetAndStaggersTrail);

    // The constructor for the mod class is the first code that is run when your mod is loaded.
    // FML will recognize some parameter types like IEventBus or ModContainer and pass them in automatically.
    public LucidMod(IEventBus modEventBus, ModContainer modContainer) {
        // Register the commonSetup method for modloading
        modEventBus.addListener(this::commonSetup);

        // Register the Deferred Register to the mod event bus so blocks get registered
        BLOCKS.register(modEventBus);
        // Register the Deferred Register to the mod event bus so items get registered
        ITEMS.register(modEventBus);
        ENTITIES.register(modEventBus);
        SOUND_EVENTS.register(modEventBus);
        BIOME_SOURCES.register(modEventBus);
        DENSITY_FUNCTION_TYPES.register(modEventBus);
        FEATURES.register(modEventBus);
        // Register the Deferred Register to the mod event bus so tabs get registered
        CREATIVE_MODE_TABS.register(modEventBus);
        // Register the Deferred Register to the mod event bus so game test functions get registered
        TEST_FUNCTIONS.register(modEventBus);

        // Register ourselves for server and other game events we are interested in.
        // Note that this is necessary if and only if we want *this* class (LucidMod) to respond directly to events.
        // Do not add this line if there are no @SubscribeEvent-annotated functions in this class, like onServerStarting() below.
        NeoForge.EVENT_BUS.register(this);

        // Register the item to a creative tab
        modEventBus.addListener(this::addCreative);
        // Register game test instances for runGameTestServer
        modEventBus.addListener(this::registerGameTests);
        modEventBus.addListener(this::registerEntityAttributes);
        modEventBus.addListener(this::registerSpawnPlacements);

        // Register our mod's ModConfigSpec so that FML can create and load the config file for us
        modContainer.registerConfig(ModConfig.Type.COMMON, Config.SPEC);
    }

    private void registerEntityAttributes(EntityAttributeCreationEvent event) {
        event.put(WINDIGO.get(), WindigoEntity.createAttributes().build());
    }

    private void registerSpawnPlacements(RegisterSpawnPlacementsEvent event) {
        event.register(
                WINDIGO.get(),
                SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                WindigoEntity::checkSpawnRules,
                RegisterSpawnPlacementsEvent.Operation.REPLACE);
    }

    private static DeferredHolder<SoundEvent, SoundEvent> registerSound(String name, float range) {
        Identifier id = Identifier.fromNamespaceAndPath(MODID, name);
        return SOUND_EVENTS.register(name, () -> SoundEvent.createFixedRangeEvent(id, range));
    }

    private static Item.Properties windigoBootProperties(Item.Properties properties) {
        ItemAttributeModifiers attributes = ArmorMaterials.IRON.createAttributes(ArmorType.BOOTS)
                .withModifierAdded(
                        Attributes.KNOCKBACK_RESISTANCE,
                        new AttributeModifier(
                                Identifier.fromNamespaceAndPath(MODID, "windigo_boots.knockback_resistance"),
                                1.0,
                                AttributeModifier.Operation.ADD_VALUE),
                        EquipmentSlotGroup.FEET)
                .withModifierAdded(
                        Attributes.EXPLOSION_KNOCKBACK_RESISTANCE,
                        new AttributeModifier(
                                Identifier.fromNamespaceAndPath(MODID, "windigo_boots.explosion_knockback_resistance"),
                                1.0,
                                AttributeModifier.Operation.ADD_VALUE),
                        EquipmentSlotGroup.FEET)
                .withModifierAdded(
                        Attributes.MOVEMENT_SPEED,
                        new AttributeModifier(
                                Identifier.fromNamespaceAndPath(MODID, "windigo_boots.movement_speed"),
                                0.08,
                                AttributeModifier.Operation.ADD_MULTIPLIED_BASE),
                        EquipmentSlotGroup.FEET);

        return properties.humanoidArmor(ArmorMaterials.IRON, ArmorType.BOOTS)
                .attributes(attributes)
                .component(
                        DataComponents.EQUIPPABLE,
                        Equippable.builder(EquipmentSlot.FEET)
                                .setEquipSound(ArmorMaterials.IRON.equipSound())
                                .setAsset(WINDIGO_BOOTS_ASSET)
                                .build());
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        // Some common setup code
        LOGGER.info("HELLO FROM COMMON SETUP");

        if (Config.LOG_DIRT_BLOCK.getAsBoolean()) {
            LOGGER.info("DIRT BLOCK >> {}", BuiltInRegistries.BLOCK.getKey(Blocks.DIRT));
        }

        LOGGER.info("{}{}", Config.MAGIC_NUMBER_INTRODUCTION.get(), Config.MAGIC_NUMBER.getAsInt());

        Config.ITEM_STRINGS.get().forEach((item) -> LOGGER.info("ITEM >> {}", item));
    }

    // Add the example block item to the building blocks tab
    private void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.BUILDING_BLOCKS) {
            event.accept(EXAMPLE_BLOCK_ITEM);
        }
        if (event.getTabKey() == CreativeModeTabs.SPAWN_EGGS) {
            event.accept(WINDIGO_SPAWN_EGG);
        }
    }

    // You can use SubscribeEvent and let the Event Bus discover methods to call
    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event) {
        // Do something when the server starts
        LOGGER.info("HELLO from server starting");
    }

    private void registerGameTests(RegisterGameTestsEvent event) {
        // Register a trivial test environment using empty AllOf definition to mimic old batch="trivial"
        Holder<TestEnvironmentDefinition<?>> trivialEnv = event.registerEnvironment(
                Identifier.fromNamespaceAndPath(MODID, "trivial"),
                new TestEnvironmentDefinition.AllOf(List.of())
        );

        // Common TestData: using minecraft:empty structure, 100 max ticks, 0 setup, required true, no rotation, not manual only, 1 attempt, 1 success, no sky access, 0 padding
        TestData<Holder<TestEnvironmentDefinition<?>>> trivialData = new TestData<Holder<TestEnvironmentDefinition<?>>>(
                trivialEnv,
                Identifier.fromNamespaceAndPath("minecraft", "empty"),
                100,
                0,
                true,
                Rotation.NONE,
                false,
                1,
                1,
                false,
                0
        );

        // Register test instances pointing at our registered test functions
        event.registerTest(
                Identifier.fromNamespaceAndPath(MODID, "trivial_addition"),
                new FunctionGameTestInstance(TRIVIAL_ADDITION.getKey(), trivialData)
        );
        event.registerTest(
                Identifier.fromNamespaceAndPath(MODID, "trivial_multiplication"),
                new FunctionGameTestInstance(TRIVIAL_MULTIPLICATION.getKey(), trivialData)
        );
        event.registerTest(
                Identifier.fromNamespaceAndPath(MODID, "windigo_dash_behavior"),
                new FunctionGameTestInstance(WINDIGO_DASH_BEHAVIOR.getKey(), trivialData)
        );
    }
}
