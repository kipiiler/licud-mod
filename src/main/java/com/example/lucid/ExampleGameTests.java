package com.example.lucid;

import java.io.IOException;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import com.example.lucid.entity.SlashFieldEntity;
import com.example.lucid.entity.BallProjectileEntity;
import com.example.lucid.entity.WindigoEntity;
import com.example.lucid.entity.ManikinEntity;
import com.example.lucid.entity.FruitFemmeEntity;
import com.example.lucid.menu.ApotheosisMenu;
import com.example.lucid.block.entity.CacheCubeBlockEntity;
import com.example.lucid.world.QualiaTravel;
import com.example.lucid.item.WindigoArmorSet;
import com.example.lucid.item.GarbItem;
import com.example.lucid.item.GarbSlot;
import com.example.lucid.menu.ParaphernaliaMenu;
import com.example.lucid.progression.ApotheosisEngine;
import com.example.lucid.progression.BloomingSystem;
import com.example.lucid.progression.GarbSystem;
import com.example.lucid.progression.LucidPlayerData;
import com.example.lucid.progression.LucidStat;
import com.example.lucid.progression.LucidStats;
import com.example.lucid.progression.TiamanaSystem;
import com.example.lucid.block.AcceloBlock;
import com.example.lucid.block.FruitPlantBlock;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.RegistryOps;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.InteractionHand;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.GameType;
import net.minecraft.world.entity.animal.cow.Cow;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Trivial GameTests for Modernity sandbox validation.
 * These tests do not require world structures and serve as a sanity check
 * that the GameTest harness is wired correctly via runGameTestServer.
 *
 * NeoForge 26+ uses registry-based GameTest registration, not annotations.
 * See LucidMod.java for DeferredRegister and RegisterGameTestsEvent wiring.
 */
public class ExampleGameTests {

    public static void wikiFeatureContracts(GameTestHelper helper) {
        ServerPlayer player = (ServerPlayer) helper.makeMockServerPlayer(GameType.SURVIVAL);
        player.setDeltaMovement(Vec3.ZERO);
        AcceloBlock.launch(helper.getLevel(), helper.absolutePos(new BlockPos(2, 1, 2)), player);
        helper.assertTrue(player.getDeltaMovement().y == AcceloBlock.LAUNCH_VELOCITY,
                "Accelo Block should apply its seven-block launch velocity");

        ItemStack knife = new ItemStack(LucidMod.AMETHYST_KNIFE.get());
        helper.assertTrue(knife.getMaxDamage() == 65,
                "Amethyst Knife should have the wiki-defined 65 durability");

        var zombie = helper.spawn(EntityTypes.ZOMBIE, new Vec3(3.5, 2.0, 3.5), EntitySpawnReason.TRIGGERED);
        var cow = helper.spawn(EntityTypes.COW, new Vec3(5.5, 2.0, 3.5), EntitySpawnReason.TRIGGERED);
        BallProjectileEntity projectile = new BallProjectileEntity(
                LucidMod.BALL_PROJECTILE.get(), player, helper.getLevel());
        float zombieHealth = zombie.getHealth();
        float cowHealth = cow.getHealth();
        helper.assertTrue(projectile.damageVermin(zombie),
                "Ball Wand projectile should damage hostile vermin");
        helper.assertTrue(zombie.getHealth() < zombieHealth,
                "Ball Wand projectile should reduce hostile health after armor mitigation");
        helper.assertFalse(projectile.damageVermin(cow),
                "Ball Wand projectile should not damage passive creatures");
        helper.assertTrue(cow.getHealth() == cowHealth,
                "passive creature health changed after Ball Wand hit");

        FruitFemmeEntity fruitFemme = helper.spawn(
                LucidMod.FRUIT_FEMME.get(), new Vec3(7.5, 2.0, 3.5), EntitySpawnReason.TRIGGERED);
        helper.assertTrue(fruitFemme.getMaxHealth() == 11.0F,
                "Fruit Femme should have the wiki-defined 11 health");
        helper.assertTrue(fruitFemme.getAttributeValue(Attributes.STEP_HEIGHT) == 0.0,
                "Fruit Femme should slide without stepping up full blocks");

        ItemStack snorkel = new ItemStack(LucidMod.SNORKEL.get());
        ItemAttributeModifiers snorkelAttributes = snorkel.getOrDefault(
                DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY);
        helper.assertTrue(snorkelAttributes.compute(Attributes.OXYGEN_BONUS, 0.0, EquipmentSlot.HEAD) == 20.0,
                "Snorkel should grant the wiki-defined twenty lung");

        ItemStack flippers = new ItemStack(LucidMod.FLIPPERS.get());
        ItemAttributeModifiers flipperAttributes = flippers.getOrDefault(
                DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY);
        helper.assertTrue(flipperAttributes.compute(
                        Attributes.WATER_MOVEMENT_EFFICIENCY, 0.0, EquipmentSlot.FEET) == 1.0,
                "Flippers should grant full water movement efficiency for the wiki fluid bonus");

        ItemStack revelationNut = new ItemStack(LucidMod.REVELATION_NUT.get());
        helper.assertTrue(revelationNut.getMaxStackSize() == 5,
                "Revelation Nuts should have the wiki-defined stack limit of five");
        player.setHealth(1.0F);
        revelationNut.finishUsingItem(helper.getLevel(), player);
        helper.assertTrue(player.getHealth() == 10.0F,
                "Revelation Nut should heal the wiki-defined nine health");

        player.setHealth(1.0F);
        new ItemStack(LucidMod.NUT.get()).finishUsingItem(helper.getLevel(), player);
        helper.assertTrue(player.getHealth() == 4.0F,
                "Nut should heal the wiki-defined three health");

        FoodProperties popsicleFood = new ItemStack(LucidMod.POPSICLE.get()).get(DataComponents.FOOD);
        helper.assertTrue(popsicleFood != null && popsicleFood.nutrition() == 7,
                "Popsicle should restore the wiki-defined seven hunger");

        BlockPos plantPos = new BlockPos(8, 2, 2);
        helper.setBlock(plantPos, LucidMod.FRUIT_PLANT.get().defaultBlockState()
                .setValue(FruitPlantBlock.AGE, 3));
        helper.assertTrue(helper.getBlockState(plantPos).getValue(FruitPlantBlock.AGE) == 3,
                "Fruit Seeds should expose a harvestable mature growth stage");
        helper.succeed();
    }

    public static void windigoArmorContracts(GameTestHelper helper) {
        ServerPlayer player = (ServerPlayer) helper.makeMockServerPlayer(GameType.SURVIVAL);
        player.setItemSlot(EquipmentSlot.HEAD, new ItemStack(LucidMod.WINDIGO_HELMET.get()));
        player.setItemSlot(EquipmentSlot.CHEST, new ItemStack(LucidMod.WINDIGO_CHESTPLATE.get()));
        player.setItemSlot(EquipmentSlot.LEGS, new ItemStack(LucidMod.WINDIGO_LEGGINGS.get()));
        helper.assertFalse(WindigoArmorSet.hasFullSet(player),
                "three armor pieces must not activate Windigo set powers");
        player.setItemSlot(EquipmentSlot.FEET, new ItemStack(LucidMod.WINDIGO_BOOTS.get()));
        helper.assertTrue(WindigoArmorSet.hasFullSet(player),
                "all four Windigo armor pieces should activate set powers");

        player.setPos(helper.absoluteVec(new Vec3(2.5, 2.0, 2.5)));
        player.setYRot(0.0F);
        helper.assertTrue(WindigoArmorSet.tryDash(player),
                "a fully equipped player should be able to dash");
        helper.assertTrue(player.getDeltaMovement().horizontalDistanceSqr() > 4.0,
                "Windigo dash should apply a strong horizontal burst");
        AABB slashBounds = player.getBoundingBox().inflate(4.0);
        helper.assertTrue(!helper.getLevel().getEntitiesOfClass(SlashFieldEntity.class, slashBounds).isEmpty(),
                "Windigo armor dash should create a slash field at takeoff");
        Vec3 takeoff = player.position();
        player.setPos(takeoff.add(0.0, 0.0, 3.0));
        WindigoArmorSet.tickDashTrail(player);
        player.setPos(takeoff.add(0.0, 0.0, 6.0));
        WindigoArmorSet.tickDashTrail(player);
        AABB trailBounds = new AABB(takeoff, takeoff.add(0.0, 0.0, 6.0)).inflate(1.0);
        helper.assertTrue(helper.getLevel().getEntitiesOfClass(SlashFieldEntity.class, trailBounds).size() >= 3,
                "Windigo armor dash should stagger slash fields along the movement path");
        helper.assertFalse(WindigoArmorSet.tryDash(player),
                "Windigo dash should enforce its cooldown");

        player.setHealth(10.0F);
        var zombie = helper.spawn(EntityTypes.ZOMBIE, takeoff.add(2.0, 0.0, 0.0), EntitySpawnReason.TRIGGERED);
        helper.assertTrue(WindigoArmorSet.applyLifesteal(player, zombie),
                "a hostile kill with the full Windigo set should trigger lifesteal");
        helper.assertTrue(player.getHealth() == 10.0F + WindigoArmorSet.LIFESTEAL_HEAL,
                "Windigo lifesteal should restore two hearts");
        helper.succeed();
    }

    public static void manikinContracts(GameTestHelper helper) {
        ManikinEntity manikin = helper.spawn(
                LucidMod.MANIKIN.get(), new Vec3(2.5, 2.0, 2.5), EntitySpawnReason.TRIGGERED);
        helper.assertTrue(manikin.getMaxHealth() == 22.0F,
                "manikin should have the wiki-defined 22 health");
        helper.assertTrue(manikin.canPickUpLoot(),
                "manikin should be able to collect dropped equipment");

        ItemStack pickedTool = new ItemStack(Items.STONE_PICKAXE);
        ItemStack equipped = manikin.equipItemIfPossible(helper.getLevel(), pickedTool);
        helper.assertFalse(equipped.isEmpty(),
                "manikin should accept an available hand tool");
        helper.assertTrue(manikin.getItemBySlot(EquipmentSlot.MAINHAND).is(Items.STONE_PICKAXE),
                "manikin should hold collected equipment in its main hand");
        helper.succeed();
    }

    public static void lucidSystemsContracts(GameTestHelper helper) {
        BlockPos guardRelative = new BlockPos(2, 2, 2);
        helper.setBlock(guardRelative, LucidMod.GUARD_CUBE.get());
        BlockPos guardAbsolute = helper.absolutePos(guardRelative);
        helper.assertTrue(LucidGameplayEvents.isProtected(helper.getLevel(), guardAbsolute.offset(20, 0, 0)),
                "guard cube should protect blocks at its 20-block boundary");
        helper.assertFalse(LucidGameplayEvents.isProtected(helper.getLevel(), guardAbsolute.offset(21, 0, 0)),
                "guard cube should not protect blocks beyond 20 blocks");

        BlockPos cacheRelative = new BlockPos(4, 2, 2);
        helper.setBlock(cacheRelative, LucidMod.CACHE_CUBE.get());
        CacheCubeBlockEntity cache = helper.getBlockEntity(cacheRelative, CacheCubeBlockEntity.class);
        helper.assertTrue(cache.getContainerSize() == 27,
                "cache cube should expose exactly 27 persistent slots");
        Identifier qualiaResource = Identifier.fromNamespaceAndPath(LucidMod.MODID, "dimension/qualia.json");
        var resource = helper.getLevel().getServer().getResourceManager().getResource(qualiaResource);
        helper.assertTrue(resource.isPresent(), "qualia dimension JSON should be present in the server data pack");
        try (var reader = resource.orElseThrow().openAsReader()) {
            var ops = RegistryOps.create(JsonOps.INSTANCE, helper.getLevel().getServer().registryAccess());
            var decoded = LevelStem.CODEC.parse(ops, JsonParser.parseReader(reader));
            helper.assertTrue(decoded.result().isPresent(),
                    "qualia dimension JSON should decode as a LevelStem: "
                            + decoded.error().map(error -> error.message()).orElse("unknown codec error"));
        } catch (IOException error) {
            helper.fail("qualia dimension JSON could not be read: " + error.getMessage());
            return;
        }
        helper.succeed();
    }

    public static void coreProgressionContracts(GameTestHelper helper) {
        ServerPlayer player = (ServerPlayer) helper.makeMockServerPlayer(GameType.SURVIVAL);
        helper.assertTrue(BloomingSystem.BloomOption.canonicalValues().length == 15,
                "Blooming should expose all fifteen wiki-defined reward options");
        helper.assertTrue(BloomingSystem.garbCapacity(player) == 3,
                "players should begin with three paraphernalia slots");

        ItemStack ribbon = new ItemStack(LucidMod.RIBBON.get());
        GarbSystem.setEquipped(player, GarbSlot.HEAD, ribbon);
        helper.assertTrue(GarbSystem.equipped(player, GarbSlot.HEAD).is(LucidMod.RIBBON.get()),
                "equipped Garb should persist in its dedicated slot");
        helper.assertTrue(GarbSystem.modifier(player, LucidStat.HEART) == 1.0,
                "Ribbon should contribute its documented Heart bonus");

        SimpleContainer synthesis = new SimpleContainer(6);
        synthesis.setItem(0, new ItemStack(Items.DIRT, 3));
        synthesis.setItem(1, new ItemStack(Items.AMETHYST_SHARD));
        ApotheosisEngine.Result result = ApotheosisEngine.synthesize(synthesis);
        helper.assertTrue(result != null && result.count() >= 1 && result.rarityLights() >= 1,
                "non-canonical Apotheosis inputs should use attribute-based synthesis");

        helper.assertTrue(TiamanaSystem.TOTAL_EVENTS == 14 && TiamanaSystem.CHALLENGE_COUNT == 6,
                "Rosary progression should contain fourteen Leylines and six challenges");
        helper.assertTrue(TiamanaSystem.activeChallenge(player) == -1,
                "players should not begin inside a challenge");

        for (String dimension : List.of("qualia", "challenge", "divine_flat", "dungeon_alma", "firmament", "yhvh")) {
            Identifier resourceId = Identifier.fromNamespaceAndPath(LucidMod.MODID,
                    "dimension/" + dimension + ".json");
            var resource = helper.getLevel().getServer().getResourceManager().getResource(resourceId);
            helper.assertTrue(resource.isPresent(), dimension + " dimension JSON should exist");
            try (var reader = resource.orElseThrow().openAsReader()) {
                var ops = RegistryOps.create(JsonOps.INSTANCE, helper.getLevel().getServer().registryAccess());
                var decoded = LevelStem.CODEC.parse(ops, JsonParser.parseReader(reader));
                helper.assertTrue(decoded.result().isPresent(),
                        dimension + " dimension JSON should decode: "
                                + decoded.error().map(error -> error.message()).orElse("unknown codec error"));
            } catch (IOException error) {
                helper.fail(dimension + " dimension JSON could not be read: " + error.getMessage());
                return;
            }
        }
        helper.succeed();
    }

    public static void playerDataAndGarbContracts(GameTestHelper helper) {
        ServerPlayer player = (ServerPlayer) helper.makeMockServerPlayer(GameType.SURVIVAL);
        LucidPlayerData.setInt(player, "test", "int", 17);
        LucidPlayerData.setLong(player, "test", "long", 9_000_000_001L);
        LucidPlayerData.setBoolean(player, "test", "boolean", true);
        LucidPlayerData.setString(player, "test", "string", "qualia");
        LucidPlayerData.setItem(player, "test", "item", new ItemStack(LucidMod.RIBBON.get()));
        helper.assertTrue(LucidPlayerData.getInt(player, "test", "int") == 17,
                "integer progression data did not round-trip");
        helper.assertTrue(LucidPlayerData.getLong(player, "test", "long") == 9_000_000_001L,
                "long progression data did not round-trip");
        helper.assertTrue(LucidPlayerData.getBoolean(player, "test", "boolean"),
                "boolean progression data did not round-trip");
        helper.assertTrue(LucidPlayerData.getString(player, "test", "string").equals("qualia"),
                "string progression data did not round-trip");
        helper.assertTrue(LucidPlayerData.getItem(player, "test", "item").is(LucidMod.RIBBON.get()),
                "item progression data did not round-trip");

        int garbCount = 0;
        Set<GarbSlot> coveredSlots = EnumSet.noneOf(GarbSlot.class);
        for (var item : BuiltInRegistries.ITEM) {
            Identifier id = BuiltInRegistries.ITEM.getKey(item);
            if (LucidMod.MODID.equals(id.getNamespace()) && item instanceof GarbItem garb) {
                garbCount++;
                coveredSlots.add(garb.slot());
            }
        }
        helper.assertTrue(garbCount == 30, "expected the complete thirty-item Garb catalog, found " + garbCount);
        helper.assertTrue(coveredSlots.size() == GarbSlot.values().length,
                "the Garb catalog does not cover every paraphernalia slot");

        GarbSystem.setEquipped(player, GarbSlot.HEAD, new ItemStack(LucidMod.RIBBON.get()));
        GarbSystem.setEquipped(player, GarbSlot.NECK, new ItemStack(LucidMod.THORN_TALISMAN.get()));
        LucidStats.add(player, LucidStat.HEART, 2);
        helper.assertTrue(LucidStats.persistentValue(player, LucidStat.HEART) == 2,
                "persistent Lucid stat increments were not stored");
        helper.assertTrue(LucidStats.value(player, LucidStat.HEART) == 5.0,
                "persistent and Garb Heart modifiers did not combine");
        helper.assertTrue(GarbSystem.filledSlots(player) == 2,
                "Garb filled-slot accounting is incorrect");

        LucidPlayerData.setInt(player, "lucid_blooming", "beauty", 2);
        LucidPlayerData.setInt(player, "tiamana", "completed", 0b10101);
        ParaphernaliaMenu menu = new ParaphernaliaMenu(120, player.getInventory());
        helper.assertTrue(menu.capacity() == 5, "Beauty should expand paraphernalia capacity to five");
        helper.assertTrue(menu.rosaryBeads() == 3, "Rosary bead count should reflect completed Leylines");
        helper.assertTrue(menu.stat(LucidStat.HEART) == 5.0,
                "Paraphernalia menu did not expose the combined Heart stat");
        helper.assertTrue(menu.getSlot(GarbSlot.HEAD.ordinal()).mayPlace(new ItemStack(LucidMod.RIBBON.get())),
                "the head Garb slot rejected a head item");
        helper.assertFalse(menu.getSlot(GarbSlot.HEAD.ordinal()).mayPlace(new ItemStack(LucidMod.FLIPPERS.get())),
                "the head Garb slot accepted a feet item");
        helper.succeed();
    }

    public static void bloomingOptionContracts(GameTestHelper helper) {
        ServerPlayer player = (ServerPlayer) helper.makeMockServerPlayer(GameType.SURVIVAL);
        Set<Integer> canonicalIds = new HashSet<>();
        for (BloomingSystem.BloomOption option : BloomingSystem.BloomOption.canonicalValues()) {
            helper.assertTrue(canonicalIds.add(option.id()), "Blooming canonical ids must be unique");
            helper.assertTrue(BloomingSystem.BloomOption.byId(option.id()) == option,
                    "Blooming id lookup returned the wrong option");
            helper.assertFalse(option.iconStack().isEmpty(), option.key() + " has no reward icon");
        }
        helper.assertTrue(canonicalIds.size() == 15, "Blooming must expose fifteen canonical rewards");
        helper.assertFalse(canonicalIds.contains(BloomingSystem.BloomOption.VELOCITY.id()),
                "legacy Velocity must not appear in canonical Blooming");
        helper.assertFalse(canonicalIds.contains(BloomingSystem.BloomOption.GRAPPLE_SURGE.id()),
                "legacy Grapple Surge must not appear in canonical Blooming");

        Set<Integer> offeredAcrossLevels = new HashSet<>();
        for (int level = 0; level < 15; level++) {
            LucidPlayerData.setInt(player, "lucid_blooming", "level", level);
            int[] options = BloomingSystem.optionsFor(player);
            Set<Integer> uniqueAtLevel = new HashSet<>();
            for (int option : options) {
                helper.assertTrue(canonicalIds.contains(option), "Blooming offered a non-canonical option");
                helper.assertTrue(uniqueAtLevel.add(option), "Blooming offered a duplicate option");
                offeredAcrossLevels.add(option);
            }
            helper.assertTrue(options.length == BloomingSystem.OPTION_COUNT,
                    "Blooming must offer five options per level");
            helper.assertTrue(BloomingSystem.threshold(player) == 4 + level * 2,
                    "Blooming threshold did not scale by level");
        }
        helper.assertTrue(offeredAcrossLevels.equals(canonicalIds),
                "the deterministic Blooming rotation cannot offer every canonical reward");
        helper.succeed();
    }

    public static void newItemAndEntityMechanics(GameTestHelper helper) {
        ServerPlayer player = (ServerPlayer) helper.makeMockServerPlayer(GameType.SURVIVAL);
        player.setPos(helper.absoluteVec(new Vec3(2.5, 2.0, 2.5)));

        var zombie = helper.spawn(EntityTypes.ZOMBIE, new Vec3(5.5, 2.0, 2.5), EntitySpawnReason.TRIGGERED);
        LucidStats.add(player, LucidStat.HATE, 4);
        float zombieHealth = zombie.getHealth();
        LucidMod.HATE_WAND.get().hurtEnemy(new ItemStack(LucidMod.HATE_WAND.get()), zombie, player);
        helper.assertTrue(zombie.getHealth() < zombieHealth,
                "Hate Wand did not convert Hate into bonus damage");

        Cow cow = helper.spawn(EntityTypes.COW, new Vec3(7.5, 2.0, 2.5), EntitySpawnReason.TRIGGERED);
        cow.setHealth(cow.getMaxHealth() * 0.5F);
        ItemStack capsule = new ItemStack(LucidMod.EMPTY_CAPSULE.get());
        player.setItemInHand(InteractionHand.MAIN_HAND, capsule);
        helper.assertTrue(LucidMod.EMPTY_CAPSULE.get().interactLivingEntity(
                        capsule, player, cow, InteractionHand.MAIN_HAND).consumesAction(),
                "Empty Capsule did not capture a weakened creature");
        helper.assertTrue(cow.isRemoved(), "captured creature remained in the world");
        helper.assertTrue(capsule.has(DataComponents.CUSTOM_DATA), "captured creature type was not stored");
        BlockPos releaseRelative = new BlockPos(9, 2, 2);
        helper.setBlock(releaseRelative, Blocks.STONE);
        BlockPos releaseAbsolute = helper.absolutePos(releaseRelative);
        BlockHitResult releaseHit = new BlockHitResult(
                Vec3.atCenterOf(releaseAbsolute), Direction.UP, releaseAbsolute, false);
        helper.assertTrue(LucidMod.EMPTY_CAPSULE.get().useOn(new net.minecraft.world.item.context.UseOnContext(
                        player, InteractionHand.MAIN_HAND, releaseHit)).consumesAction(),
                "Capsule did not release the stored creature");
        helper.assertFalse(capsule.has(DataComponents.CUSTOM_DATA),
                "Capsule did not clear its stored creature after release");

        var bubblebear = helper.spawn(
                LucidMod.BUBBLEBEAR.get(), new Vec3(11.5, 2.0, 2.5), EntitySpawnReason.TRIGGERED);
        helper.assertTrue(bubblebear.getMaxHealth() == 8.0F,
                "Bubblebear should have the wiki-defined eight health");
        helper.assertTrue(bubblebear.getAttributeValue(Attributes.MOVEMENT_SPEED) == 0.18,
                "Bubblebear movement speed contract changed");

        var yhvh = helper.spawn(LucidMod.YHVH.get(), new Vec3(14.5, 2.0, 2.5), EntitySpawnReason.TRIGGERED);
        helper.assertTrue(yhvh.getMaxHealth() == 500.0F, "YHVH should have five hundred health");
        helper.assertTrue(yhvh.getAttributeValue(Attributes.SCALE) == 1.8,
                "YHVH should render at its boss scale");
        int minionsBefore = helper.getLevel().getEntitiesOfClass(
                ManikinEntity.class, yhvh.getBoundingBox().inflate(8.0)).size();
        yhvh.tickCount = 159;
        yhvh.tick();
        int minionsAfter = helper.getLevel().getEntitiesOfClass(
                ManikinEntity.class, yhvh.getBoundingBox().inflate(8.0)).size();
        helper.assertTrue(minionsAfter >= minionsBefore,
                "YHVH summon processing removed an existing Manikin");
        helper.runAtTickTime(1, () -> {
            int visibleMinions = helper.getLevel().getEntitiesOfClass(
                    ManikinEntity.class, yhvh.getBoundingBox().inflate(8.0)).size();
            helper.assertTrue(visibleMinions >= minionsBefore + 1,
                    "healthy YHVH did not summon one Manikin on its phase timer");
            helper.succeed();
        });
    }

    public static void newBlockAndTiamanaMechanics(GameTestHelper helper) {
        ServerPlayer player = (ServerPlayer) helper.makeMockServerPlayer(GameType.SURVIVAL);

        BlockPos fruitRelative = new BlockPos(2, 2, 2);
        helper.setBlock(fruitRelative, LucidMod.FRUIT_PLANT.get().defaultBlockState()
                .setValue(FruitPlantBlock.AGE, 3));
        BlockPos fruitAbsolute = helper.absolutePos(fruitRelative);
        BlockHitResult fruitHit = new BlockHitResult(
                Vec3.atCenterOf(fruitAbsolute), Direction.UP, fruitAbsolute, false);
        helper.getBlockState(fruitRelative).useWithoutItem(helper.getLevel(), player, fruitHit);
        helper.assertTrue(helper.getBlockState(fruitRelative).getValue(FruitPlantBlock.AGE) == 0,
                "harvesting a mature Fruit Plant did not reset its age");
        helper.assertTrue(BloomingSystem.experience(player) == 1,
                "harvesting a mature Fruit Plant did not grant Bloom experience");
        helper.assertTrue(helper.getLevel().getEntitiesOfClass(
                        net.minecraft.world.entity.item.ItemEntity.class,
                        new AABB(fruitAbsolute).inflate(2.0)).stream()
                        .anyMatch(drop -> drop.getItem().is(LucidMod.NUT.get())),
                "harvesting a mature Fruit Plant did not drop a Nut");

        BlockPos blessingRelative = new BlockPos(5, 2, 2);
        helper.setBlock(blessingRelative, LucidMod.BLESSING_CUBE.get());
        BlockPos blessingAbsolute = helper.absolutePos(blessingRelative);
        LucidMod.BLESSING_CUBE.get().playerDestroy(
                helper.getLevel(), player, blessingAbsolute,
                helper.getBlockState(blessingRelative), null, ItemStack.EMPTY);
        helper.assertTrue(BloomingSystem.experience(player) == 2,
                "breaking a Blessing Cube did not grant Bloom experience");
        BlockPos sourceRelative = new BlockPos(8, 2, 2);
        helper.setBlock(sourceRelative, LucidMod.REVELATION_BLOCK.get());
        BlockPos sourceAbsolute = helper.absolutePos(sourceRelative);
        LucidPlayerData.setString(player, "tiamana", "origin_dimension",
                helper.getLevel().dimension().identifier().toString());
        LucidPlayerData.setInt(player, "tiamana", "origin_x", sourceAbsolute.getX());
        LucidPlayerData.setInt(player, "tiamana", "origin_y", sourceAbsolute.getY());
        LucidPlayerData.setInt(player, "tiamana", "origin_z", sourceAbsolute.getZ());
        LucidPlayerData.setString(player, "tiamana", "source_dimension",
                helper.getLevel().dimension().identifier().toString());
        LucidPlayerData.setInt(player, "tiamana", "source_x", sourceAbsolute.getX());
        LucidPlayerData.setInt(player, "tiamana", "source_y", sourceAbsolute.getY());
        LucidPlayerData.setInt(player, "tiamana", "source_z", sourceAbsolute.getZ());
        for (int attempt = 1; attempt <= 3; attempt++) {
            LucidPlayerData.setInt(player, "tiamana", "active", 1);
            TiamanaSystem.recordFailure(player);
            helper.assertTrue(TiamanaSystem.activeChallenge(player) == -1,
                    "challenge failure did not clear the active challenge");
        }
        helper.assertTrue(helper.getLevel().getBlockState(sourceAbsolute).isAir(),
                "three challenge failures did not consume the Revelation source");
        helper.assertTrue(LucidPlayerData.getInt(player, "tiamana", "fail_0") == 0,
                "three challenge failures did not reset the failure counter");
        helper.assertTrue(TiamanaSystem.failureRespawn(player) != null,
                "challenge death did not create an origin respawn transition");
        helper.assertTrue(TiamanaSystem.failureRespawn(player) == null,
                "challenge death respawn transition was not consumed exactly once");

        int completeMask = (1 << TiamanaSystem.TOTAL_EVENTS) - 1;
        LucidPlayerData.setInt(player, "tiamana", "completed", completeMask);
        helper.assertTrue(TiamanaSystem.completedCount(player) == TiamanaSystem.TOTAL_EVENTS,
                "Rosary completion mask did not count all fourteen Leylines");
        for (int event = 0; event < TiamanaSystem.TOTAL_EVENTS; event++) {
            helper.assertTrue(TiamanaSystem.isComplete(player, event),
                    "completed Rosary mask omitted event " + event);
        }
        helper.runAtTickTime(1, () -> {
            helper.assertTrue(helper.getLevel().getEntitiesOfClass(
                            net.minecraft.world.entity.item.ItemEntity.class,
                            new AABB(blessingAbsolute).inflate(2.0)).stream()
                            .anyMatch(drop -> drop.getItem().getItem() instanceof GarbItem),
                    "breaking a Blessing Cube did not drop Garb");
            helper.succeed();
        });
    }

    public static void apotheosisRecipesMatchExactInputs(GameTestHelper helper) {
        SimpleContainer inputs = new SimpleContainer(6);
        inputs.setItem(0, new ItemStack(Items.OAK_LOG, 2));
        inputs.setItem(4, new ItemStack(Items.STICK));
        helper.assertTrue(ApotheosisMenu.findRecipeId(inputs) == 0,
                "two logs and one stick should synthesize a wooden pick");

        inputs.clearContent();
        inputs.setItem(1, new ItemStack(Items.BONE));
        inputs.setItem(5, new ItemStack(Items.SPIDER_EYE));
        helper.assertTrue(ApotheosisMenu.findRecipeId(inputs) == 1,
                "one eye and one bone should synthesize a bone pick");

        inputs.setItem(2, new ItemStack(Items.DIRT));
        helper.assertTrue(ApotheosisMenu.findRecipeId(inputs) == -1,
                "unlisted extra ingredients must invalidate the synthesis");

        inputs.clearContent();
        inputs.setItem(0, new ItemStack(Items.AMETHYST_SHARD));
        inputs.setItem(1, new ItemStack(Items.STICK));
        helper.assertTrue(ApotheosisMenu.findRecipeId(inputs) == 2,
                "amethyst shard and stick should synthesize the Amethyst Knife in Apotheosis");

        inputs.clearContent();
        inputs.setItem(0, new ItemStack(LucidMod.BALLOON.get(), 2));
        inputs.setItem(1, new ItemStack(Items.STICK));
        helper.assertTrue(ApotheosisMenu.findRecipeId(inputs) == 5,
                "the wiki Ball Wand recipe should be available in Apotheosis");

        inputs.clearContent();
        inputs.setItem(0, new ItemStack(LucidMod.GEAR.get(), 3));
        inputs.setItem(1, new ItemStack(LucidMod.CACHE_CUBE_ITEM.get()));
        helper.assertTrue(ApotheosisMenu.findRecipeId(inputs) == 8,
                "three Gears and a Cache Cube should synthesize Accelo Blocks");

        inputs.clearContent();
        inputs.setItem(0, new ItemStack(LucidMod.PIMBLE_BLOCK_ITEM.get()));
        inputs.setItem(1, new ItemStack(LucidMod.TILE_BLOCK_ITEM.get()));
        helper.assertTrue(ApotheosisMenu.findRecipeId(inputs) == 12,
                "Pimble and Tile should synthesize Abble Blocks");

        ServerPlayer survivalPlayer = (ServerPlayer) helper.makeMockServerPlayer(GameType.SURVIVAL);
        helper.assertTrue(ApotheosisMenu.unlockRecipe(survivalPlayer, 0),
                "survival players should be able to unlock Apotheosis recipes");
        helper.assertTrue(ApotheosisMenu.getDiscoveredRecipeMask(survivalPlayer) == 1,
                "survival recipe unlock should be persisted in the discovery mask");
        ApotheosisMenu survivalMenu = new ApotheosisMenu(90, survivalPlayer.getInventory());
        helper.assertTrue(survivalMenu.unlockedRecipes().size() == 1
                        && survivalMenu.unlockedRecipes().getFirst().output().is(LucidMod.WOODEN_PICK.get()),
                "survival recipe tab should synchronize its unlocked recipe display");

        ServerPlayer creativePlayer = (ServerPlayer) helper.makeMockServerPlayer(GameType.CREATIVE);
        helper.assertTrue(ApotheosisMenu.unlockRecipe(creativePlayer, 1),
                "creative players should be able to unlock Apotheosis recipes");
        helper.assertTrue(ApotheosisMenu.getDiscoveredRecipeMask(creativePlayer) == 2,
                "creative recipe unlock should be persisted in the discovery mask");
        ApotheosisMenu creativeMenu = new ApotheosisMenu(91, creativePlayer.getInventory());
        helper.assertTrue(creativeMenu.unlockedRecipes().size() == 1
                        && creativeMenu.unlockedRecipes().getFirst().output().is(LucidMod.BONE_PICK.get()),
                "creative recipe tab should synchronize its unlocked recipe display");
        helper.assertFalse(ApotheosisMenu.unlockRecipe(creativePlayer, 99),
                "invalid recipe ids must not be unlocked");
        inputs.clearContent();
        inputs.setItem(0, new ItemStack(Items.SWEET_BERRIES, 2));
        inputs.setItem(1, new ItemStack(Items.STICK));
        helper.assertTrue(ApotheosisMenu.findRecipeId(inputs) == 17,
                "berries and a stick should synthesize Fruit Seeds as described by the wiki");

        inputs.clearContent();
        inputs.setItem(0, new ItemStack(LucidMod.FRUIT_SEED_ITEM.get()));
        inputs.setItem(1, new ItemStack(Items.AMETHYST_SHARD));
        inputs.setItem(2, new ItemStack(Items.GOLD_NUGGET));
        helper.assertTrue(ApotheosisMenu.findRecipeId(inputs) == 19,
                "a rare-item Apotheosis synthesis should produce a Style Seed");

        inputs.clearContent();
        inputs.setItem(0, new ItemStack(LucidMod.GRASS_GRASS_BLOCK_ITEM.get()));
        inputs.setItem(1, new ItemStack(Items.OAK_LOG));
        helper.assertTrue(ApotheosisMenu.findRecipeId(inputs) == 20,
                "Grass Grass and a log should synthesize the wiki-defined Moss Block batch");

        inputs.clearContent();
        inputs.setItem(0, new ItemStack(LucidMod.BUBBLEBEAR_EGG.get()));
        inputs.setItem(1, new ItemStack(LucidMod.ACCELO_BLOCK_ITEM.get()));
        helper.assertTrue(ApotheosisMenu.findRecipeId(inputs) == 21,
                "Bubblebear Egg and Accelo Block should synthesize a Revelation Nut");

        for (int recipeId = 0; recipeId < 22; recipeId++) {
            ApotheosisMenu.unlockRecipe(creativePlayer, recipeId);
        }
        ApotheosisMenu expandedMenu = new ApotheosisMenu(92, creativePlayer.getInventory());
        helper.assertTrue(expandedMenu.unlockedRecipes().size() == 22,
                "the expanded unlocked recipe catalog should expose all twenty-two syntheses");

        ItemStack bubbleHat = new ItemStack(LucidMod.BUBBLE_HAT.get());
        ItemAttributeModifiers bubbleAttributes = bubbleHat.getOrDefault(
                DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY);
        helper.assertTrue(bubbleAttributes.compute(Attributes.MAX_HEALTH, 20.0, EquipmentSlot.HEAD) == 26.0,
                "Bubble Hat should grant the wiki-defined three hearts");
        helper.assertTrue(bubbleAttributes.compute(Attributes.OXYGEN_BONUS, 0.0, EquipmentSlot.HEAD) == 3.0,
                "Bubble Hat should grant the wiki-defined three lung");
        helper.succeed();
    }

    public static void trivialAddition(GameTestHelper helper) {
        // 1 + 1 = 2 sanity check
        helper.assertTrue(1 + 1 == 2, "expected 1+1 to equal 2");
        helper.succeed();
    }

    public static void trivialMultiplication(GameTestHelper helper) {
        // 2 * 3 = 6 sanity check
        helper.assertTrue(2 * 3 == 6, "expected 2*3 to equal 6");
        helper.assertFalse(2 * 2 == 5, "expected 2*2 not to equal 5");
        helper.succeed();
    }

    public static void windigoDashTracksTargetAndStaggersTrail(GameTestHelper helper) {
        for (int x = 0; x <= 4; x++) {
            for (int z = 0; z <= 15; z++) {
                helper.setBlock(x, 1, z, Blocks.STONE);
                for (int y = 2; y <= 6; y++) {
                    helper.setBlock(x, y, z, Blocks.AIR);
                }
            }
        }

        Vec3 targetPosition = new Vec3(2.5, 2.0, 1.5);
        Vec3 startPosition = new Vec3(2.5, 2.0, 13.5);
        Vec3 absoluteTargetPosition = helper.absoluteVec(targetPosition);
        Vec3 absoluteStartPosition = helper.absoluteVec(startPosition);
        Cow target = helper.spawn(EntityTypes.COW, targetPosition, EntitySpawnReason.TRIGGERED);
        target.setAbsorptionAmount(100.0F);
        target.setNoAi(true);
        WindigoEntity windigo = helper.spawn(LucidMod.WINDIGO.get(), startPosition, EntitySpawnReason.TRIGGERED);
        windigo.setPersistenceRequired();
        windigo.setOnGround(true);
        windigo.setTarget(target);

        Goal dashGoal = windigo.goalSelector.getAvailableGoals().stream()
                .map(wrapped -> wrapped.getGoal())
                .filter(goal -> goal.getClass().getSimpleName().equals("WindigoDashGoal"))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Windigo dash goal was not registered"));
        helper.assertTrue(dashGoal.canUse(),
                "Windigo dash goal should accept a grounded, visible target twelve blocks away");
        // Prevent selector double-ticking; the harness applies the goal's movement output below.
        windigo.setNoAi(true);
        dashGoal.start();

        double initialDistance = horizontalDistance(absoluteStartPosition, absoluteTargetPosition);
        boolean[] dashSeen = {false};
        double[] maximumY = {windigo.getY()};

        for (int tick = 1; tick <= 60; tick++) {
            helper.runAtTickTime(tick, () -> {
                if (dashGoal.canContinueToUse()) {
                    dashGoal.tick();
                    windigo.move(MoverType.SELF, windigo.getDeltaMovement());
                } else if (windigo.isDashing()) {
                    dashGoal.stop();
                }
                if (!dashSeen[0]) {
                    windigo.setTarget(target);
                }
                if (windigo.isDashing()) {
                    dashSeen[0] = true;
                    maximumY[0] = Math.max(maximumY[0], windigo.getY());
                    return;
                }
                if (!dashSeen[0]) {
                    return;
                }

                double traveled = horizontalDistance(absoluteStartPosition, windigo.position());
                double remaining = horizontalDistance(windigo.position(), absoluteTargetPosition);
                helper.assertTrue(maximumY[0] - absoluteStartPosition.y <= 2.0,
                        "dash rose more than two blocks");
                helper.assertTrue(traveled <= initialDistance + 0.5,
                        "dash overshot its initial target distance");
                helper.assertTrue(remaining <= 3.0, String.format(
                        "dash did not finish near its target (remaining=%.2f, traveled=%.2f, pos=%s, target=%s)",
                        remaining, traveled, windigo.position(), absoluteTargetPosition));

                AABB trailBounds = new AABB(
                        0.0, 1.0, 0.0,
                        5.0, 6.0, 16.0).move(helper.absoluteVec(Vec3.ZERO));
                List<SlashFieldEntity> fields = helper.getLevel().getEntitiesOfClass(
                        SlashFieldEntity.class, trailBounds);
                helper.assertTrue(fields.size() >= 4,
                        "dash did not create enough slash fields along its path");

                SlashFieldEntity originField = fields.stream()
                        .min(Comparator.comparingDouble(field -> field.position().distanceToSqr(
                                absoluteStartPosition)))
                        .orElseThrow();
                SlashFieldEntity landingField = fields.stream()
                        .min(Comparator.comparingDouble(field -> field.position().distanceToSqr(
                                absoluteTargetPosition)))
                        .orElseThrow();
                Vec3 dashDirection = absoluteTargetPosition.subtract(absoluteStartPosition).normalize();
                long interiorFields = fields.stream()
                        .mapToDouble(field -> field.position().subtract(absoluteStartPosition).dot(dashDirection))
                        .filter(progress -> progress > 1.0 && progress < initialDistance - 1.0)
                        .count();
                helper.assertTrue(originField != landingField && interiorFields >= 2,
                        "slash trail fields were not spatially staggered from origin to landing");
                helper.succeed();
            });
        }

        helper.runAtTickTime(61, () -> helper.fail(String.format(
                "Windigo did not complete a dash in time (ground=%s, noAi=%s, target=%s, los=%s, distance=%.2f, pos=%s)",
                windigo.onGround(), windigo.isNoAi(), windigo.getTarget() != null,
                windigo.hasLineOfSight(target),
                Math.sqrt(windigo.distanceToSqr(target)), windigo.position())));
    }

    private static double horizontalDistance(Vec3 first, Vec3 second) {
        double dx = first.x - second.x;
        double dz = first.z - second.z;
        return Math.sqrt(dx * dx + dz * dz);
    }
}
