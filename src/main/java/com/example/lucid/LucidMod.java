package com.example.lucid;

import org.slf4j.Logger;

import com.mojang.logging.LogUtils;
import com.mojang.serialization.MapCodec;

import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

import com.example.lucid.entity.SlashFieldEntity;
import com.example.lucid.entity.WindigoEntity;
import com.example.lucid.entity.GrapplingHookEntity;
import com.example.lucid.entity.ManikinEntity;
import com.example.lucid.entity.BallProjectileEntity;
import com.example.lucid.entity.BubblebearEntity;
import com.example.lucid.entity.FruitFemmeEntity;
import com.example.lucid.entity.YhvhEntity;
import com.example.lucid.item.GrapplingGunItem;
import com.example.lucid.item.ExpansionPouchItem;
import com.example.lucid.item.BallWandItem;
import com.example.lucid.item.HealingFoodItem;
import com.example.lucid.item.DormantPendantItem;
import com.example.lucid.item.EmptyCapsuleItem;
import com.example.lucid.item.GarbItem;
import com.example.lucid.item.GarbSlot;
import com.example.lucid.item.RosaryItem;
import com.example.lucid.item.HateWandItem;
import com.example.lucid.progression.LucidStat;
import com.example.lucid.block.AcceloBlock;
import com.example.lucid.block.ApotheosisTableBlock;
import com.example.lucid.block.BlessingCubeBlock;
import com.example.lucid.block.CacheCubeBlock;
import com.example.lucid.block.ClonaqualiaBlock;
import com.example.lucid.block.GuardCubeBlock;
import com.example.lucid.block.FruitPlantBlock;
import com.example.lucid.block.RejuvenationAnchorBlock;
import com.example.lucid.block.RevelationBlock;
import com.example.lucid.block.JanqualiaBlock;
import com.example.lucid.block.entity.CacheCubeBlockEntity;
import com.example.lucid.menu.ApotheosisMenu;
import com.example.lucid.menu.BloomingMenu;
import com.example.lucid.menu.ParaphernaliaMenu;
import com.example.lucid.worldgen.RosarySurfaceFeature;
import com.example.lucid.worldgen.AbbleSurfaceFeature;
import com.example.lucid.worldgen.AlgaeSurfaceFeature;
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
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.equipment.ArmorMaterials;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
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
    private static final ResourceKey<EquipmentAsset> WINDIGO_ARMOR_ASSET = ResourceKey.create(
            EquipmentAssets.ROOT_ID,
            Identifier.fromNamespaceAndPath(MODID, "windigo_armor"));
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
    public static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(Registries.MENU, MODID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITY_TYPES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, MODID);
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

    public static final DeferredBlock<ApotheosisTableBlock> APOTHEOSIS_TABLE = BLOCKS.registerBlock(
            "apotheosis_table",
            ApotheosisTableBlock::new,
            properties -> properties.mapColor(MapColor.COLOR_CYAN).strength(3.0F).sound(SoundType.AMETHYST));
    public static final DeferredItem<BlockItem> APOTHEOSIS_TABLE_ITEM = ITEMS.registerSimpleBlockItem(
            "apotheosis_table", APOTHEOSIS_TABLE);
    public static final DeferredItem<Item> WOODEN_PICK = ITEMS.registerSimpleItem(
            "wooden_pick", properties -> properties.pickaxe(ToolMaterial.WOOD, 1.0F, -2.8F));
    public static final DeferredItem<Item> BONE_PICK = ITEMS.registerSimpleItem(
            "bone_pick", properties -> properties.pickaxe(ToolMaterial.WOOD, 3.0F, -2.8F).durability(212));
    public static final DeferredItem<Item> AMETHYST_KNIFE = ITEMS.registerSimpleItem(
            "amethyst_knife", properties -> properties.sword(ToolMaterial.STONE, 3.0F, -2.0F).durability(65));
    public static final DeferredItem<Item> CYST = ITEMS.registerSimpleItem("cyst");
    public static final DeferredItem<Item> CLAY_LUMP = ITEMS.registerSimpleItem("clay_lump");
    public static final DeferredItem<Item> BALLOON = ITEMS.registerSimpleItem("balloon");
    public static final DeferredItem<Item> MAGNETITE = ITEMS.registerSimpleItem("magnetite");
    public static final DeferredItem<Item> GEAR = ITEMS.registerSimpleItem("gear");
    public static final DeferredItem<Item> DOUGH_RING = ITEMS.registerSimpleItem("dough_ring");
    public static final DeferredItem<GarbItem> BUBBLE_HAT = ITEMS.registerItem(
            "bubble_hat", properties -> new GarbItem(bubbleHatProperties(properties), GarbSlot.HEAD,
                    Map.of(LucidStat.HEART, 3.0, LucidStat.LUNG, 3.0)));
    public static final DeferredItem<Item> BUBBLEBEAR_FLESH = ITEMS.registerSimpleItem(
            "bubblebear_flesh", properties -> properties.food(new FoodProperties.Builder()
                    .nutrition(3).saturationModifier(0.3F).build()));
    public static final DeferredItem<Item> COOKED_BUBBLE_FLESH = ITEMS.registerSimpleItem(
            "cooked_bubble_flesh", properties -> properties.food(new FoodProperties.Builder()
                    .nutrition(7).saturationModifier(0.75F).build()));
    public static final DeferredItem<Item> MYSTERY_SYNTHESIS = ITEMS.registerSimpleItem(
            "mystery_synthesis", properties -> properties.stacksTo(1));
    public static final DeferredHolder<MenuType<?>, MenuType<ApotheosisMenu>> APOTHEOSIS_MENU = MENUS.register(
            "apotheosis", () -> new MenuType<>(ApotheosisMenu::new, FeatureFlags.VANILLA_SET));
    public static final DeferredHolder<MenuType<?>, MenuType<BloomingMenu>> BLOOMING_MENU = MENUS.register(
            "blooming", () -> new MenuType<>(BloomingMenu::new, FeatureFlags.VANILLA_SET));
    public static final DeferredHolder<MenuType<?>, MenuType<ParaphernaliaMenu>> PARAPHERNALIA_MENU = MENUS.register(
            "paraphernalia", () -> new MenuType<>(ParaphernaliaMenu::new, FeatureFlags.VANILLA_SET));
    public static final DeferredBlock<CacheCubeBlock> CACHE_CUBE = BLOCKS.registerBlock(
            "cache_cube", CacheCubeBlock::new,
            properties -> properties.mapColor(MapColor.COLOR_MAGENTA).strength(3.0F, 1200.0F).sound(SoundType.GLASS));
    public static final DeferredItem<BlockItem> CACHE_CUBE_ITEM = ITEMS.registerSimpleBlockItem("cache_cube", CACHE_CUBE);
    public static final DeferredBlock<BlessingCubeBlock> BLESSING_CUBE = BLOCKS.registerBlock(
            "blessing_cube", BlessingCubeBlock::new,
            properties -> properties.mapColor(MapColor.COLOR_LIGHT_BLUE).strength(0.5F).sound(SoundType.GLASS));
    public static final DeferredItem<BlockItem> BLESSING_CUBE_ITEM = ITEMS.registerSimpleBlockItem("blessing_cube", BLESSING_CUBE);
    public static final DeferredBlock<GuardCubeBlock> GUARD_CUBE = BLOCKS.registerBlock(
            "guard_cube", GuardCubeBlock::new,
            properties -> properties.mapColor(MapColor.STONE).strength(7.0F, 1200.0F).sound(SoundType.DEEPSLATE));
    public static final DeferredItem<BlockItem> GUARD_CUBE_ITEM = ITEMS.registerSimpleBlockItem("guard_cube", GUARD_CUBE);
    public static final DeferredBlock<ClonaqualiaBlock> CLONAQUALIA_BLOCK = BLOCKS.registerBlock(
            "clonaqualia_block", ClonaqualiaBlock::new,
            properties -> properties.mapColor(MapColor.COLOR_CYAN).strength(4.0F, 1200.0F).lightLevel(state -> 10).sound(SoundType.AMETHYST));
    public static final DeferredItem<BlockItem> CLONAQUALIA_BLOCK_ITEM = ITEMS.registerSimpleBlockItem(
            "clonaqualia_block", CLONAQUALIA_BLOCK);
    public static final DeferredBlock<JanqualiaBlock> JANQUALIA_BLOCK = BLOCKS.registerBlock(
            "janqualia_block", JanqualiaBlock::new,
            properties -> properties.mapColor(MapColor.COLOR_LIGHT_BLUE).strength(4.0F, 1200.0F)
                    .lightLevel(state -> 11).sound(SoundType.AMETHYST));
    public static final DeferredItem<BlockItem> JANQUALIA_BLOCK_ITEM = ITEMS.registerSimpleBlockItem(
            "janqualia_block", JANQUALIA_BLOCK);
    public static final DeferredBlock<Block> OSMIUM_BLOCK = BLOCKS.registerSimpleBlock(
            "osmium_block", properties -> properties.mapColor(MapColor.METAL).strength(5.0F, 12.0F).sound(SoundType.METAL));
    public static final DeferredItem<BlockItem> OSMIUM_BLOCK_ITEM = ITEMS.registerSimpleBlockItem(
            "osmium_block", OSMIUM_BLOCK);
    public static final DeferredBlock<Block> ESSENCE_BLOCK = BLOCKS.registerSimpleBlock(
            "essence_block", properties -> properties.mapColor(MapColor.SNOW).strength(2.5F)
                    .lightLevel(state -> 6).sound(SoundType.AMETHYST));
    public static final DeferredItem<BlockItem> ESSENCE_BLOCK_ITEM = ITEMS.registerSimpleBlockItem(
            "essence_block", ESSENCE_BLOCK);
    public static final DeferredBlock<Block> PLASTER_BLOCK = BLOCKS.registerSimpleBlock(
            "plaster_block", properties -> properties.mapColor(MapColor.SNOW).strength(1.2F).sound(SoundType.CALCITE));
    public static final DeferredItem<BlockItem> PLASTER_BLOCK_ITEM = ITEMS.registerSimpleBlockItem(
            "plaster_block", PLASTER_BLOCK);
    public static final DeferredBlock<Block> DIVINE_GROUND = BLOCKS.registerSimpleBlock(
            "divine_ground", properties -> properties.mapColor(MapColor.SNOW).strength(-1.0F, 3600000.0F)
                    .lightLevel(state -> 15).sound(SoundType.GLASS));
    public static final DeferredItem<BlockItem> DIVINE_GROUND_ITEM = ITEMS.registerSimpleBlockItem(
            "divine_ground", DIVINE_GROUND);
    public static final DeferredBlock<AcceloBlock> ACCELO_BLOCK = BLOCKS.registerBlock(
            "accelo_block", AcceloBlock::new,
            properties -> properties.mapColor(MapColor.COLOR_LIGHT_BLUE).strength(2.0F).noOcclusion().sound(SoundType.GLASS));
    public static final DeferredItem<BlockItem> ACCELO_BLOCK_ITEM = ITEMS.registerSimpleBlockItem(
            "accelo_block", ACCELO_BLOCK);
    public static final DeferredBlock<Block> TILE_BLOCK = BLOCKS.registerSimpleBlock(
            "tile_block", properties -> properties.mapColor(MapColor.STONE).strength(4.0F).sound(SoundType.STONE));
    public static final DeferredItem<BlockItem> TILE_BLOCK_ITEM = ITEMS.registerSimpleBlockItem("tile_block", TILE_BLOCK);
    public static final DeferredBlock<Block> PIMBLE_BLOCK = BLOCKS.registerSimpleBlock(
            "pimble_block", properties -> properties.mapColor(MapColor.COLOR_PURPLE).strength(1.0F).sound(SoundType.WOOD));
    public static final DeferredItem<BlockItem> PIMBLE_BLOCK_ITEM = ITEMS.registerSimpleBlockItem("pimble_block", PIMBLE_BLOCK);
    public static final DeferredBlock<Block> ABBLE_BLOCK = BLOCKS.registerSimpleBlock(
            "abble_block", properties -> properties.mapColor(MapColor.COLOR_PURPLE).strength(1.0F).sound(SoundType.WOOD));
    public static final DeferredItem<BlockItem> ABBLE_BLOCK_ITEM = ITEMS.registerSimpleBlockItem("abble_block", ABBLE_BLOCK);
    public static final DeferredBlock<Block> COMB_BLOCK = BLOCKS.registerSimpleBlock(
            "comb_block", properties -> properties.mapColor(MapColor.COLOR_YELLOW).strength(0.8F).sound(SoundType.CORAL_BLOCK));
    public static final DeferredItem<BlockItem> COMB_BLOCK_ITEM = ITEMS.registerSimpleBlockItem("comb_block", COMB_BLOCK);
    public static final DeferredBlock<Block> PULP_BLOCK = BLOCKS.registerSimpleBlock(
            "pulp_block", properties -> properties.mapColor(MapColor.COLOR_LIGHT_GREEN).strength(0.7F).sound(SoundType.STEM));
    public static final DeferredItem<BlockItem> PULP_BLOCK_ITEM = ITEMS.registerSimpleBlockItem("pulp_block", PULP_BLOCK);
    public static final DeferredBlock<Block> BLUE_PLASTIC_BLOCK = BLOCKS.registerSimpleBlock(
            "blue_plastic_block", properties -> properties.mapColor(MapColor.COLOR_BLUE).strength(1.0F).sound(SoundType.GLASS));
    public static final DeferredItem<BlockItem> BLUE_PLASTIC_BLOCK_ITEM = ITEMS.registerSimpleBlockItem(
            "blue_plastic_block", BLUE_PLASTIC_BLOCK);
    public static final DeferredBlock<Block> LIMESTONE_BLOCK = BLOCKS.registerSimpleBlock(
            "limestone_block", properties -> properties.mapColor(MapColor.STONE).strength(1.6F).sound(SoundType.CALCITE));
    public static final DeferredItem<BlockItem> LIMESTONE_BLOCK_ITEM = ITEMS.registerSimpleBlockItem(
            "limestone_block", LIMESTONE_BLOCK);
    public static final DeferredBlock<Block> LIMESTONE_TILE_BLOCK = BLOCKS.registerSimpleBlock(
            "limestone_tile_block", properties -> properties.mapColor(MapColor.COLOR_LIGHT_GRAY).strength(2.1F).sound(SoundType.STONE));
    public static final DeferredItem<BlockItem> LIMESTONE_TILE_BLOCK_ITEM = ITEMS.registerSimpleBlockItem(
            "limestone_tile_block", LIMESTONE_TILE_BLOCK);
    public static final DeferredBlock<Block> GRASS_GRASS_BLOCK = BLOCKS.registerSimpleBlock(
            "grass_grass_block", properties -> properties.mapColor(MapColor.COLOR_GREEN).strength(0.7F).sound(SoundType.GRASS));
    public static final DeferredItem<BlockItem> GRASS_GRASS_BLOCK_ITEM = ITEMS.registerSimpleBlockItem(
            "grass_grass_block", GRASS_GRASS_BLOCK);
    public static final DeferredBlock<FruitPlantBlock> FRUIT_PLANT = BLOCKS.registerBlock(
            "fruit_plant", FruitPlantBlock::new,
            properties -> properties.mapColor(MapColor.PLANT).noCollision().randomTicks().instabreak().sound(SoundType.CROP));
    public static final DeferredItem<BlockItem> FRUIT_SEED_ITEM = ITEMS.registerSimpleBlockItem(
            "fruit_seed", FRUIT_PLANT);
    public static final DeferredBlock<Block> MOSS_BLOCK = BLOCKS.registerSimpleBlock(
            "moss_block", properties -> properties.mapColor(MapColor.COLOR_GREEN)
                    .strength(0.3F).sound(SoundType.MOSS));
    public static final DeferredItem<BlockItem> MOSS_BLOCK_ITEM = ITEMS.registerSimpleBlockItem(
            "moss_block", MOSS_BLOCK);
    public static final DeferredItem<HealingFoodItem> NUT = ITEMS.registerItem(
            "nut", properties -> new HealingFoodItem(properties, 3.0F),
            properties -> properties.food(new FoodProperties.Builder()
                    .nutrition(0).saturationModifier(0.0F).alwaysEdible().build()));
    public static final DeferredItem<HealingFoodItem> REVELATION_NUT = ITEMS.registerItem(
            "revelation_nut", properties -> new HealingFoodItem(properties, 9.0F),
            properties -> properties.stacksTo(5).food(new FoodProperties.Builder()
                    .nutrition(0).saturationModifier(0.0F).alwaysEdible().build()));
    public static final DeferredItem<Item> POPSICLE = ITEMS.registerSimpleItem(
            "popsicle", properties -> properties.food(new FoodProperties.Builder()
                    .nutrition(7).saturationModifier(0.45F).build()));
    public static final DeferredItem<GarbItem> SNORKEL = ITEMS.registerItem(
            "snorkel", properties -> new GarbItem(snorkelProperties(properties), GarbSlot.FACE,
                    Map.of(LucidStat.LUNG, 20.0)));
    public static final DeferredItem<GarbItem> FLIPPERS = ITEMS.registerItem(
            "flippers", properties -> new GarbItem(flippersProperties(properties), GarbSlot.FEET,
                    Map.of(LucidStat.FLUID, 5.0)));
    public static final DeferredBlock<RejuvenationAnchorBlock> REJUVENATION_ANCHOR = BLOCKS.registerBlock(
            "rejuvenation_anchor", RejuvenationAnchorBlock::new,
            properties -> properties.mapColor(MapColor.COLOR_LIGHT_BLUE).strength(4.0F, 1200.0F)
                    .lightLevel(state -> 9).sound(SoundType.AMETHYST));
    public static final DeferredItem<BlockItem> REJUVENATION_ANCHOR_ITEM = ITEMS.registerSimpleBlockItem(
            "rejuvenation_anchor", REJUVENATION_ANCHOR);
    public static final DeferredBlock<RevelationBlock> REVELATION_BLOCK = BLOCKS.registerBlock(
            "revelation_block", RevelationBlock::new,
            properties -> properties.mapColor(MapColor.SNOW).strength(-1.0F, 3600000.0F)
                    .lightLevel(state -> 15).sound(SoundType.AMETHYST));
    public static final DeferredItem<BlockItem> REVELATION_BLOCK_ITEM = ITEMS.registerSimpleBlockItem(
            "revelation_block", REVELATION_BLOCK);
    public static final DeferredBlock<Block> LAVENDER_BLOCK = BLOCKS.registerSimpleBlock(
            "lavender_block", properties -> properties.mapColor(MapColor.COLOR_PURPLE)
                    .strength(-1.0F, 3600000.0F).sound(SoundType.AMETHYST));
    public static final DeferredItem<BlockItem> LAVENDER_BLOCK_ITEM = ITEMS.registerSimpleBlockItem(
            "lavender_block", LAVENDER_BLOCK);
    public static final DeferredItem<DormantPendantItem> DORMANT_PENDANT = ITEMS.registerItem(
            "dormant_pendant", DormantPendantItem::new);
    public static final DeferredItem<EmptyCapsuleItem> EMPTY_CAPSULE = ITEMS.registerItem(
            "empty_capsule", EmptyCapsuleItem::new);
    public static final DeferredItem<RosaryItem> ROSARY = ITEMS.registerItem(
            "rosary", RosaryItem::new);
    public static final DeferredItem<HateWandItem> HATE_WAND = ITEMS.registerItem(
            "hate_wand", HateWandItem::new);
    public static final DeferredItem<GarbItem> DYBBUK_NECKLACE = ITEMS.registerItem(
            "dybbuk_necklace",
            properties -> new GarbItem(properties, GarbSlot.NECK, Map.of(LucidStat.FAITH, 1.0)));
    public static final DeferredItem<GarbItem> RIBBON = registerGarb(
            "ribbon", GarbSlot.HEAD, Map.of(LucidStat.HEART, 1.0));
    public static final DeferredItem<GarbItem> BUNNY_EARS = registerGarb(
            "bunny_ears", GarbSlot.HEAD, Map.of(LucidStat.LEAP, 2.0));
    public static final DeferredItem<GarbItem> ARM_EXTENSION = registerGarb(
            "arm_extension", GarbSlot.HAND, Map.of(LucidStat.SPAN, 3.0));
    public static final DeferredItem<GarbItem> THORN_TALISMAN = registerGarb(
            "thorn_talisman", GarbSlot.NECK, Map.of(LucidStat.POWER, 2.0, LucidStat.HEART, 2.0));
    public static final DeferredItem<GarbItem> LOCKET = registerGarb(
            "locket", GarbSlot.NECK, Map.of(LucidStat.HEART, 2.0));
    public static final DeferredItem<GarbItem> AGATE_ARMOR = registerGarb(
            "agate_armor", GarbSlot.BODY, Map.of(LucidStat.HEART, 4.0, LucidStat.MASS, 2.0));
    public static final DeferredItem<GarbItem> SQUIRREL_RING = registerGarb(
            "squirrel_ring", GarbSlot.RING, Map.of(LucidStat.LEAP, 2.0));
    public static final DeferredItem<GarbItem> BUG_RING = registerGarb(
            "bug_ring", GarbSlot.RING, Map.of(LucidStat.SPEED, 3.0));
    public static final DeferredItem<GarbItem> SERPENT_RING = registerGarb(
            "serpent_ring", GarbSlot.RING, Map.of(LucidStat.SLIP, 3.0));
    public static final DeferredItem<GarbItem> PURITY_RING = registerGarb(
            "purity_ring", GarbSlot.RING, Map.of(LucidStat.HEART, 2.0));
    public static final DeferredItem<GarbItem> LOVE_RING = registerGarb(
            "love_ring", GarbSlot.RING, Map.of(LucidStat.HEART, 2.0));
    public static final DeferredItem<GarbItem> STRING_BRACELET = registerGarb(
            "string_bracelet", GarbSlot.WRIST, Map.of(LucidStat.HEART, 1.0));
    public static final DeferredItem<GarbItem> DUCK_BRACELET = registerGarb(
            "duck_bracelet", GarbSlot.WRIST, Map.of(LucidStat.HEART, 2.0, LucidStat.LUNG, 2.0));
    public static final DeferredItem<GarbItem> BEAD_BRACELET = registerGarb(
            "bead_bracelet", GarbSlot.WRIST, Map.of(LucidStat.HEART, 2.0));
    public static final DeferredItem<GarbItem> HAIR_CLIP = registerGarb(
            "hair_clip", GarbSlot.HEAD, Map.of(LucidStat.HEART, 1.0));
    public static final DeferredItem<GarbItem> FLOWER_EARRING = registerGarb(
            "flower_earring", GarbSlot.EAR, Map.of(LucidStat.HEART, 1.0));
    public static final DeferredItem<GarbItem> DUCK_EARRING = registerGarb(
            "duck_earring", GarbSlot.EAR, Map.of(LucidStat.HEART, 2.0, LucidStat.LUNG, 2.0));
    public static final DeferredItem<GarbItem> BERRY_EARRING = registerGarb(
            "berry_earring", GarbSlot.EAR, Map.of(LucidStat.HEART, 1.0));
    public static final DeferredItem<GarbItem> GOLDEN_BOOTS = registerGarb(
            "golden_boots", GarbSlot.FEET, Map.of(LucidStat.HEART, 2.0, LucidStat.MASS, 3.0));
    public static final DeferredItem<GarbItem> HEAVY_BOOTS = registerGarb(
            "heavy_boots", GarbSlot.FEET, Map.of(LucidStat.HEART, 2.0, LucidStat.MASS, 5.0));
    public static final DeferredItem<GarbItem> SPONGE_SHOES = registerGarb(
            "sponge_shoes", GarbSlot.FEET, Map.of(LucidStat.MUSH, 5.0));
    public static final DeferredItem<GarbItem> ICE_SHOES = registerGarb(
            "ice_shoes", GarbSlot.FEET, Map.of(LucidStat.SPEED, 2.0, LucidStat.SLIP, 5.0));
    public static final DeferredItem<GarbItem> VOCAL_STRING = registerGarb(
            "vocal_string", GarbSlot.NECK, Map.of(LucidStat.HEART, 2.0));
    public static final DeferredItem<GarbItem> OMNI_HAT = registerGarb(
            "omni_hat", GarbSlot.HEAD, Map.of(LucidStat.FAITH, 2.0));
    public static final DeferredItem<GarbItem> CHOKER = registerGarb(
            "choker", GarbSlot.NECK, Map.of(LucidStat.POWER, 3.0));
    public static final DeferredItem<GarbItem> HALLEL_TORUS = registerGarb(
            "hallel_torus", GarbSlot.HEAD, Map.of(LucidStat.HEART, 4.0, LucidStat.FAITH, 2.0));
    public static final DeferredItem<Item> STYLE_SEED = ITEMS.registerSimpleItem("style_seed");
    public static final DeferredItem<ExpansionPouchItem> EXPANSION_POUCH = ITEMS.registerItem(
            "expansion_pouch", ExpansionPouchItem::new, properties -> properties.stacksTo(1));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CacheCubeBlockEntity>> CACHE_CUBE_BLOCK_ENTITY =
            BLOCK_ENTITY_TYPES.register("cache_cube", () -> new BlockEntityType<>(CacheCubeBlockEntity::new, CACHE_CUBE.get()));
    public static final DeferredHolder<Feature<?>, RosarySurfaceFeature> ROSARY_SURFACE = FEATURES.register(
            "rosary_surface", () -> new RosarySurfaceFeature(NoneFeatureConfiguration.CODEC));
    public static final DeferredHolder<Feature<?>, AbbleSurfaceFeature> ABBLE_SURFACE = FEATURES.register(
            "abble_surface", () -> new AbbleSurfaceFeature(NoneFeatureConfiguration.CODEC));
    public static final DeferredHolder<Feature<?>, AlgaeSurfaceFeature> ALGAE_SURFACE = FEATURES.register(
            "algae_surface", () -> new AlgaeSurfaceFeature(NoneFeatureConfiguration.CODEC));

    public static final DeferredHolder<EntityType<?>, EntityType<WindigoEntity>> WINDIGO = ENTITIES.registerEntityType(
            "windigo", WindigoEntity::new, MobCategory.MONSTER,
            builder -> builder.sized(1.25F, 3.1F).clientTrackingRange(10));
    public static final DeferredHolder<EntityType<?>, EntityType<ManikinEntity>> MANIKIN = ENTITIES.registerEntityType(
            "manikin", ManikinEntity::new, MobCategory.MONSTER,
            builder -> builder.sized(0.82F, 2.15F).clientTrackingRange(10));
    public static final DeferredHolder<EntityType<?>, EntityType<BubblebearEntity>> BUBBLEBEAR = ENTITIES.registerEntityType(
            "bubblebear", BubblebearEntity::new, MobCategory.CREATURE,
            builder -> builder.sized(0.72F, 1.05F).eyeHeight(0.78F).clientTrackingRange(8));
    public static final DeferredHolder<EntityType<?>, EntityType<FruitFemmeEntity>> FRUIT_FEMME = ENTITIES.registerEntityType(
            "fruit_femme", FruitFemmeEntity::new, MobCategory.CREATURE,
            builder -> builder.sized(0.78F, 1.48F).eyeHeight(0.55F).clientTrackingRange(8));
    public static final DeferredHolder<EntityType<?>, EntityType<YhvhEntity>> YHVH = ENTITIES.registerEntityType(
            "yhvh", YhvhEntity::new, MobCategory.MONSTER,
            builder -> builder.sized(2.2F, 5.4F).eyeHeight(4.6F).clientTrackingRange(16));
    public static final DeferredHolder<EntityType<?>, EntityType<SlashFieldEntity>> WINDIGO_SLASH_FIELD = ENTITIES.registerEntityType(
            "windigo_slash_field", SlashFieldEntity::new, MobCategory.MISC,
            builder -> builder.sized(6.5F, 1.0F).clientTrackingRange(10).updateInterval(1).noSave().noSummon());
    public static final DeferredHolder<EntityType<?>, EntityType<GrapplingHookEntity>> GRAPPLING_HOOK = ENTITIES.registerEntityType(
            "grappling_hook", GrapplingHookEntity::new, MobCategory.MISC,
            builder -> builder.sized(0.35F, 0.35F).clientTrackingRange(12).updateInterval(1).noSave().noSummon());
    public static final DeferredHolder<EntityType<?>, EntityType<BallProjectileEntity>> BALL_PROJECTILE = ENTITIES.registerEntityType(
            "ball_projectile", BallProjectileEntity::new, MobCategory.MISC,
            builder -> builder.sized(0.28F, 0.28F).clientTrackingRange(10).updateInterval(1).noSave().noSummon());
    public static final DeferredItem<SpawnEggItem> WINDIGO_SPAWN_EGG = ITEMS.registerItem(
            "windigo_spawn_egg", SpawnEggItem::new, properties -> properties.spawnEgg(WINDIGO.get()));
    public static final DeferredItem<SpawnEggItem> MANIKIN_SPAWN_EGG = ITEMS.registerItem(
            "manikin_spawn_egg", SpawnEggItem::new, properties -> properties.spawnEgg(MANIKIN.get()));
    public static final DeferredItem<SpawnEggItem> BUBBLEBEAR_EGG = ITEMS.registerItem(
            "bubblebear_egg", SpawnEggItem::new, properties -> properties.spawnEgg(BUBBLEBEAR.get()));
    public static final DeferredItem<SpawnEggItem> FRUIT_FEMME_SPAWN_EGG = ITEMS.registerItem(
            "fruit_femme_spawn_egg", SpawnEggItem::new, properties -> properties.spawnEgg(FRUIT_FEMME.get()));
    public static final DeferredItem<Item> WINDIGO_LEATHER = ITEMS.registerSimpleItem("windigo_leather");
    public static final DeferredItem<Item> WINDIGO_BOOTS = ITEMS.registerSimpleItem(
            "windigo_boots", LucidMod::windigoBootProperties);
    public static final DeferredItem<Item> WINDIGO_HELMET = ITEMS.registerSimpleItem(
            "windigo_helmet", LucidMod::windigoHelmetProperties);
    public static final DeferredItem<Item> WINDIGO_CHESTPLATE = ITEMS.registerSimpleItem(
            "windigo_chestplate", LucidMod::windigoChestplateProperties);
    public static final DeferredItem<Item> WINDIGO_LEGGINGS = ITEMS.registerSimpleItem(
            "windigo_leggings", LucidMod::windigoLeggingsProperties);
    public static final DeferredItem<GrapplingGunItem> GRAPPLING_GUN = ITEMS.registerItem(
            "grappling_gun", GrapplingGunItem::new, properties -> properties.stacksTo(1));
    public static final DeferredItem<BallWandItem> BALL_WAND = ITEMS.registerItem(
            "ball_wand", BallWandItem::new, properties -> properties.stacksTo(1));
    public static final DeferredItem<Item> BALL_PROJECTILE_ITEM = ITEMS.registerSimpleItem(
            "ball_projectile", properties -> properties.stacksTo(1));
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
                output.accept(MANIKIN_SPAWN_EGG.get());
                output.accept(BUBBLEBEAR_EGG.get());
                output.accept(FRUIT_FEMME_SPAWN_EGG.get());
                output.accept(BUBBLEBEAR_FLESH.get());
                output.accept(COOKED_BUBBLE_FLESH.get());
                output.accept(WINDIGO_LEATHER.get());
                output.accept(WINDIGO_HELMET.get());
                output.accept(WINDIGO_CHESTPLATE.get());
                output.accept(WINDIGO_LEGGINGS.get());
                output.accept(WINDIGO_BOOTS.get());
                output.accept(GRAPPLING_GUN.get());
                output.accept(BALL_WAND.get());
                output.accept(AMETHYST_KNIFE.get());
                output.accept(ACCELO_BLOCK_ITEM.get());
                output.accept(CYST.get());
                output.accept(CLAY_LUMP.get());
                output.accept(BALLOON.get());
                output.accept(MAGNETITE.get());
                output.accept(GEAR.get());
                output.accept(DOUGH_RING.get());
                output.accept(BUBBLE_HAT.get());
                output.accept(TILE_BLOCK_ITEM.get());
                output.accept(PIMBLE_BLOCK_ITEM.get());
                output.accept(ABBLE_BLOCK_ITEM.get());
                output.accept(COMB_BLOCK_ITEM.get());
                output.accept(PULP_BLOCK_ITEM.get());
                output.accept(BLUE_PLASTIC_BLOCK_ITEM.get());
                output.accept(LIMESTONE_BLOCK_ITEM.get());
                output.accept(LIMESTONE_TILE_BLOCK_ITEM.get());
                output.accept(GRASS_GRASS_BLOCK_ITEM.get());
                output.accept(MOSS_BLOCK_ITEM.get());
                output.accept(FRUIT_SEED_ITEM.get());
                output.accept(NUT.get());
                output.accept(REVELATION_NUT.get());
                output.accept(POPSICLE.get());
                output.accept(SNORKEL.get());
                output.accept(FLIPPERS.get());
                output.accept(REJUVENATION_ANCHOR_ITEM.get());
                output.accept(REVELATION_BLOCK_ITEM.get());
                output.accept(LAVENDER_BLOCK_ITEM.get());
                output.accept(DORMANT_PENDANT.get());
                output.accept(EMPTY_CAPSULE.get());
                output.accept(ROSARY.get());
                output.accept(HATE_WAND.get());
                output.accept(DYBBUK_NECKLACE.get());
                output.accept(RIBBON.get());
                output.accept(BUNNY_EARS.get());
                output.accept(ARM_EXTENSION.get());
                output.accept(THORN_TALISMAN.get());
                output.accept(LOCKET.get());
                output.accept(AGATE_ARMOR.get());
                output.accept(SQUIRREL_RING.get());
                output.accept(BUG_RING.get());
                output.accept(SERPENT_RING.get());
                output.accept(PURITY_RING.get());
                output.accept(LOVE_RING.get());
                output.accept(STRING_BRACELET.get());
                output.accept(DUCK_BRACELET.get());
                output.accept(BEAD_BRACELET.get());
                output.accept(HAIR_CLIP.get());
                output.accept(FLOWER_EARRING.get());
                output.accept(DUCK_EARRING.get());
                output.accept(BERRY_EARRING.get());
                output.accept(GOLDEN_BOOTS.get());
                output.accept(HEAVY_BOOTS.get());
                output.accept(SPONGE_SHOES.get());
                output.accept(ICE_SHOES.get());
                output.accept(VOCAL_STRING.get());
                output.accept(OMNI_HAT.get());
                output.accept(CHOKER.get());
                output.accept(HALLEL_TORUS.get());
                output.accept(STYLE_SEED.get());
                output.accept(APOTHEOSIS_TABLE_ITEM.get());
                output.accept(WOODEN_PICK.get());
                output.accept(BONE_PICK.get());
                output.accept(CACHE_CUBE_ITEM.get());
                output.accept(BLESSING_CUBE_ITEM.get());
                output.accept(GUARD_CUBE_ITEM.get());
                output.accept(CLONAQUALIA_BLOCK_ITEM.get());
                output.accept(JANQUALIA_BLOCK_ITEM.get());
                output.accept(OSMIUM_BLOCK_ITEM.get());
                output.accept(ESSENCE_BLOCK_ITEM.get());
                output.accept(PLASTER_BLOCK_ITEM.get());
                output.accept(DIVINE_GROUND_ITEM.get());
                output.accept(EXPANSION_POUCH.get());
            }).build());

    // GameTest functions registered under lucid namespace for runGameTestServer
    public static final DeferredHolder<Consumer<GameTestHelper>, Consumer<GameTestHelper>> TRIVIAL_ADDITION =
            TEST_FUNCTIONS.register("trivial_addition", () -> ExampleGameTests::trivialAddition);
    public static final DeferredHolder<Consumer<GameTestHelper>, Consumer<GameTestHelper>> TRIVIAL_MULTIPLICATION =
            TEST_FUNCTIONS.register("trivial_multiplication", () -> ExampleGameTests::trivialMultiplication);
    public static final DeferredHolder<Consumer<GameTestHelper>, Consumer<GameTestHelper>> WINDIGO_DASH_BEHAVIOR =
            TEST_FUNCTIONS.register("windigo_dash_behavior", () -> ExampleGameTests::windigoDashTracksTargetAndStaggersTrail);
    public static final DeferredHolder<Consumer<GameTestHelper>, Consumer<GameTestHelper>> APOTHEOSIS_RECIPES =
            TEST_FUNCTIONS.register("apotheosis_recipes", () -> ExampleGameTests::apotheosisRecipesMatchExactInputs);
    public static final DeferredHolder<Consumer<GameTestHelper>, Consumer<GameTestHelper>> LUCID_SYSTEMS_CONTRACTS =
            TEST_FUNCTIONS.register("lucid_systems_contracts", () -> ExampleGameTests::lucidSystemsContracts);
    public static final DeferredHolder<Consumer<GameTestHelper>, Consumer<GameTestHelper>> MANIKIN_CONTRACTS =
            TEST_FUNCTIONS.register("manikin_contracts", () -> ExampleGameTests::manikinContracts);
    public static final DeferredHolder<Consumer<GameTestHelper>, Consumer<GameTestHelper>> WINDIGO_ARMOR_CONTRACTS =
            TEST_FUNCTIONS.register("windigo_armor_contracts", () -> ExampleGameTests::windigoArmorContracts);
    public static final DeferredHolder<Consumer<GameTestHelper>, Consumer<GameTestHelper>> WIKI_FEATURE_CONTRACTS =
            TEST_FUNCTIONS.register("wiki_feature_contracts", () -> ExampleGameTests::wikiFeatureContracts);
    public static final DeferredHolder<Consumer<GameTestHelper>, Consumer<GameTestHelper>> CORE_PROGRESSION_CONTRACTS =
            TEST_FUNCTIONS.register("core_progression_contracts", () -> ExampleGameTests::coreProgressionContracts);
    public static final DeferredHolder<Consumer<GameTestHelper>, Consumer<GameTestHelper>> PLAYER_DATA_GARB_CONTRACTS =
            TEST_FUNCTIONS.register("player_data_garb_contracts", () -> ExampleGameTests::playerDataAndGarbContracts);
    public static final DeferredHolder<Consumer<GameTestHelper>, Consumer<GameTestHelper>> BLOOMING_OPTION_CONTRACTS =
            TEST_FUNCTIONS.register("blooming_option_contracts", () -> ExampleGameTests::bloomingOptionContracts);
    public static final DeferredHolder<Consumer<GameTestHelper>, Consumer<GameTestHelper>> NEW_ITEM_ENTITY_MECHANICS =
            TEST_FUNCTIONS.register("new_item_entity_mechanics", () -> ExampleGameTests::newItemAndEntityMechanics);
    public static final DeferredHolder<Consumer<GameTestHelper>, Consumer<GameTestHelper>> NEW_BLOCK_TIAMANA_MECHANICS =
            TEST_FUNCTIONS.register("new_block_tiamana_mechanics", () -> ExampleGameTests::newBlockAndTiamanaMechanics);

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
        MENUS.register(modEventBus);
        BLOCK_ENTITY_TYPES.register(modEventBus);
        // Register the Deferred Register to the mod event bus so tabs get registered
        CREATIVE_MODE_TABS.register(modEventBus);
        // Register the Deferred Register to the mod event bus so game test functions get registered
        TEST_FUNCTIONS.register(modEventBus);

        // Register ourselves for server and other game events we are interested in.
        // Note that this is necessary if and only if we want *this* class (LucidMod) to respond directly to events.
        // Do not add this line if there are no @SubscribeEvent-annotated functions in this class, like onServerStarting() below.
        NeoForge.EVENT_BUS.register(this);
        NeoForge.EVENT_BUS.register(new LucidGameplayEvents());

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
        event.put(MANIKIN.get(), ManikinEntity.createAttributes().build());
        event.put(BUBBLEBEAR.get(), BubblebearEntity.createAttributes().build());
        event.put(FRUIT_FEMME.get(), FruitFemmeEntity.createAttributes().build());
        event.put(YHVH.get(), YhvhEntity.createAttributes().build());
    }

    private void registerSpawnPlacements(RegisterSpawnPlacementsEvent event) {
        event.register(
                WINDIGO.get(),
                SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                WindigoEntity::checkSpawnRules,
                RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(
                MANIKIN.get(),
                SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                ManikinEntity::checkSpawnRules,
                RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(
                BUBBLEBEAR.get(),
                SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                BubblebearEntity::checkSpawnRules,
                RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(
                FRUIT_FEMME.get(),
                SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                FruitFemmeEntity::checkSpawnRules,
                RegisterSpawnPlacementsEvent.Operation.REPLACE);
    }

    private static DeferredHolder<SoundEvent, SoundEvent> registerSound(String name, float range) {
        Identifier id = Identifier.fromNamespaceAndPath(MODID, name);
        return SOUND_EVENTS.register(name, () -> SoundEvent.createFixedRangeEvent(id, range));
    }

    private static DeferredItem<GarbItem> registerGarb(
            String name, GarbSlot slot, Map<LucidStat, Double> modifiers) {
        return ITEMS.registerItem(name, properties -> new GarbItem(properties, slot, modifiers));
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

    private static Item.Properties bubbleHatProperties(Item.Properties properties) {
        ItemAttributeModifiers attributes = ArmorMaterials.LEATHER.createAttributes(ArmorType.HELMET)
                .withModifierAdded(
                        Attributes.MAX_HEALTH,
                        new AttributeModifier(
                                Identifier.fromNamespaceAndPath(MODID, "bubble_hat.max_health"),
                                6.0,
                                AttributeModifier.Operation.ADD_VALUE),
                        EquipmentSlotGroup.HEAD)
                .withModifierAdded(
                        Attributes.OXYGEN_BONUS,
                        new AttributeModifier(
                                Identifier.fromNamespaceAndPath(MODID, "bubble_hat.oxygen_bonus"),
                                3.0,
                                AttributeModifier.Operation.ADD_VALUE),
                        EquipmentSlotGroup.HEAD);
        return properties.humanoidArmor(ArmorMaterials.LEATHER, ArmorType.HELMET).attributes(attributes);
    }

    private static Item.Properties snorkelProperties(Item.Properties properties) {
        ItemAttributeModifiers attributes = ItemAttributeModifiers.builder()
                .add(
                        Attributes.OXYGEN_BONUS,
                        new AttributeModifier(
                                Identifier.fromNamespaceAndPath(MODID, "snorkel.oxygen_bonus"),
                                20.0,
                                AttributeModifier.Operation.ADD_VALUE),
                        EquipmentSlotGroup.HEAD)
                .build();
        return properties.stacksTo(1)
                .attributes(attributes)
                .component(DataComponents.EQUIPPABLE, Equippable.builder(EquipmentSlot.HEAD).build());
    }

    private static Item.Properties flippersProperties(Item.Properties properties) {
        ItemAttributeModifiers attributes = ItemAttributeModifiers.builder()
                .add(
                        Attributes.WATER_MOVEMENT_EFFICIENCY,
                        new AttributeModifier(
                                Identifier.fromNamespaceAndPath(MODID, "flippers.water_movement_efficiency"),
                                1.0,
                                AttributeModifier.Operation.ADD_VALUE),
                        EquipmentSlotGroup.FEET)
                .build();
        return properties.stacksTo(1)
                .attributes(attributes)
                .component(DataComponents.EQUIPPABLE, Equippable.builder(EquipmentSlot.FEET).build());
    }

    private static Item.Properties windigoHelmetProperties(Item.Properties properties) {
        return windigoArmorProperties(properties, ArmorType.HELMET, EquipmentSlot.HEAD,
                EquipmentSlotGroup.HEAD, 0.0, 0.0);
    }

    private static Item.Properties windigoChestplateProperties(Item.Properties properties) {
        return windigoArmorProperties(properties, ArmorType.CHESTPLATE, EquipmentSlot.CHEST,
                EquipmentSlotGroup.CHEST, 4.0, 2.0);
    }

    private static Item.Properties windigoLeggingsProperties(Item.Properties properties) {
        return windigoArmorProperties(properties, ArmorType.LEGGINGS, EquipmentSlot.LEGS,
                EquipmentSlotGroup.LEGS, -1.0, 0.0);
    }

    private static Item.Properties windigoArmorProperties(
            Item.Properties properties,
            ArmorType armorType,
            EquipmentSlot equipmentSlot,
            EquipmentSlotGroup slotGroup,
            double armorAdjustment,
            double toughnessAdjustment) {
        ItemAttributeModifiers attributes = ArmorMaterials.IRON.createAttributes(armorType);
        if (armorAdjustment != 0.0) {
            attributes = attributes.withModifierAdded(
                    Attributes.ARMOR,
                    new AttributeModifier(
                            Identifier.fromNamespaceAndPath(MODID, "windigo_armor." + armorType.getName() + ".armor"),
                            armorAdjustment,
                            AttributeModifier.Operation.ADD_VALUE),
                    slotGroup);
        }
        if (toughnessAdjustment != 0.0) {
            attributes = attributes.withModifierAdded(
                    Attributes.ARMOR_TOUGHNESS,
                    new AttributeModifier(
                            Identifier.fromNamespaceAndPath(MODID, "windigo_armor." + armorType.getName() + ".toughness"),
                            toughnessAdjustment,
                            AttributeModifier.Operation.ADD_VALUE),
                    slotGroup);
        }

        return properties.humanoidArmor(ArmorMaterials.IRON, armorType)
                .attributes(attributes)
                .component(
                        DataComponents.EQUIPPABLE,
                        Equippable.builder(equipmentSlot)
                                .setEquipSound(ArmorMaterials.IRON.equipSound())
                                .setAsset(WINDIGO_ARMOR_ASSET)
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
            event.accept(MANIKIN_SPAWN_EGG);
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
        event.registerTest(
                Identifier.fromNamespaceAndPath(MODID, "apotheosis_recipes"),
                new FunctionGameTestInstance(APOTHEOSIS_RECIPES.getKey(), trivialData)
        );
        event.registerTest(
                Identifier.fromNamespaceAndPath(MODID, "lucid_systems_contracts"),
                new FunctionGameTestInstance(LUCID_SYSTEMS_CONTRACTS.getKey(), trivialData)
        );
        event.registerTest(
                Identifier.fromNamespaceAndPath(MODID, "manikin_contracts"),
                new FunctionGameTestInstance(MANIKIN_CONTRACTS.getKey(), trivialData)
        );
        event.registerTest(
                Identifier.fromNamespaceAndPath(MODID, "windigo_armor_contracts"),
                new FunctionGameTestInstance(WINDIGO_ARMOR_CONTRACTS.getKey(), trivialData)
        );
        event.registerTest(
                Identifier.fromNamespaceAndPath(MODID, "wiki_feature_contracts"),
                new FunctionGameTestInstance(WIKI_FEATURE_CONTRACTS.getKey(), trivialData)
        );
        event.registerTest(
                Identifier.fromNamespaceAndPath(MODID, "core_progression_contracts"),
                new FunctionGameTestInstance(CORE_PROGRESSION_CONTRACTS.getKey(), trivialData)
        );
        event.registerTest(
                Identifier.fromNamespaceAndPath(MODID, "player_data_garb_contracts"),
                new FunctionGameTestInstance(PLAYER_DATA_GARB_CONTRACTS.getKey(), trivialData)
        );
        event.registerTest(
                Identifier.fromNamespaceAndPath(MODID, "blooming_option_contracts"),
                new FunctionGameTestInstance(BLOOMING_OPTION_CONTRACTS.getKey(), trivialData)
        );
        event.registerTest(
                Identifier.fromNamespaceAndPath(MODID, "new_item_entity_mechanics"),
                new FunctionGameTestInstance(NEW_ITEM_ENTITY_MECHANICS.getKey(), trivialData)
        );
        event.registerTest(
                Identifier.fromNamespaceAndPath(MODID, "new_block_tiamana_mechanics"),
                new FunctionGameTestInstance(NEW_BLOCK_TIAMANA_MECHANICS.getKey(), trivialData)
        );
    }
}
