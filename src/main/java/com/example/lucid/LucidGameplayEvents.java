package com.example.lucid;

import com.example.lucid.block.GuardCubeBlock;
import com.example.lucid.entity.WindigoEntity;
import com.example.lucid.progression.BloomingSystem;
import com.example.lucid.item.WindigoArmorSet;
import com.example.lucid.item.GarbSlot;
import com.example.lucid.progression.GarbSystem;
import com.example.lucid.progression.LucidPlayerData;
import com.example.lucid.progression.LucidStat;
import com.example.lucid.progression.LucidStats;
import com.example.lucid.progression.TiamanaSystem;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.EntityMobGriefingEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerRespawnPositionEvent;
import net.neoforged.neoforge.event.entity.living.LivingDestroyBlockEvent;
import net.neoforged.neoforge.event.level.ExplosionEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

public final class LucidGameplayEvents {
    private static final TagKey<net.minecraft.world.entity.EntityType<?>> VERMIN = TagKey.create(
            Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(LucidMod.MODID, "vermin"));

    @SubscribeEvent
    public void onRegisterCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(net.minecraft.commands.Commands.literal("lucid")
                .then(net.minecraft.commands.Commands.literal("windigodash")
                        .executes(context -> WindigoArmorSet.tryDash(context.getSource().getPlayerOrException()) ? 1 : 0))
                .then(net.minecraft.commands.Commands.literal("paraphernalia")
                        .executes(context -> {
                            ServerPlayer player = context.getSource().getPlayerOrException();
                            player.openMenu(new net.minecraft.world.SimpleMenuProvider(
                                    (containerId, inventory, menuPlayer) ->
                                            new com.example.lucid.menu.ParaphernaliaMenu(containerId, inventory),
                                    net.minecraft.network.chat.Component.translatable("container.lucid.paraphernalia")));
                            return 1;
                        }))
                .then(net.minecraft.commands.Commands.literal("bloom")
                        .requires(net.minecraft.commands.Commands.hasPermission(net.minecraft.commands.Commands.LEVEL_GAMEMASTERS))
                        .executes(context -> {
                            BloomingSystem.forceBloom(context.getSource().getPlayerOrException());
                            return 1;
                        })
                        .then(net.minecraft.commands.Commands.argument(
                                        "target", net.minecraft.commands.arguments.EntityArgument.player())
                                .executes(context -> {
                                    BloomingSystem.forceBloom(
                                            net.minecraft.commands.arguments.EntityArgument.getPlayer(context, "target"));
                                    return 1;
                                })))
                .then(net.minecraft.commands.Commands.literal("bloomchoose")
                        .requires(net.minecraft.commands.Commands.hasPermission(net.minecraft.commands.Commands.LEVEL_GAMEMASTERS))
                        .then(net.minecraft.commands.Commands.argument(
                                        "target", net.minecraft.commands.arguments.EntityArgument.player())
                                .then(net.minecraft.commands.Commands.argument(
                                                "option", com.mojang.brigadier.arguments.IntegerArgumentType.integer(0, 16))
                                        .executes(context -> BloomingSystem.choose(
                                                        net.minecraft.commands.arguments.EntityArgument.getPlayer(context, "target"),
                                                        com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(context, "option"))
                                                ? 1 : 0))))
                .then(net.minecraft.commands.Commands.literal("qualia")
                        .requires(net.minecraft.commands.Commands.hasPermission(net.minecraft.commands.Commands.LEVEL_GAMEMASTERS))
                        .then(net.minecraft.commands.Commands.literal("personal")
                                .executes(context -> {
                                    com.example.lucid.world.QualiaTravel.travel(context.getSource().getPlayerOrException());
                                    return 1;
                                }))
                        .then(net.minecraft.commands.Commands.literal("divine_flat")
                                .executes(context -> travelTo(context, com.example.lucid.world.QualiaTravel.DIVINE_FLAT)))
                        .then(net.minecraft.commands.Commands.literal("dungeon_alma")
                                .executes(context -> travelTo(context, com.example.lucid.world.QualiaTravel.DUNGEON_ALMA)))
                        .then(net.minecraft.commands.Commands.literal("firmament")
                                .executes(context -> travelTo(context, com.example.lucid.world.QualiaTravel.FIRMAMENT)))
                        .then(net.minecraft.commands.Commands.literal("yhvh")
                                .executes(context -> travelTo(context, com.example.lucid.world.QualiaTravel.YHVH)))
                        .then(net.minecraft.commands.Commands.argument(
                                        "target", net.minecraft.commands.arguments.EntityArgument.player())
                                .executes(context -> {
                                    com.example.lucid.world.QualiaTravel.travel(
                                            net.minecraft.commands.arguments.EntityArgument.getPlayer(context, "target"));
                                    return 1;
                                }))));
    }

    private static int travelTo(com.mojang.brigadier.context.CommandContext<net.minecraft.commands.CommandSourceStack> context,
            ResourceKey<Level> destination) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        com.example.lucid.world.QualiaTravel.travelTo(context.getSource().getPlayerOrException(), destination);
        return 1;
    }

    @SubscribeEvent
    public void onPlayerTick(PlayerTickEvent.Post event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            BloomingSystem.tick(player);
            if (player.tickCount % 20 == 0) {
                GarbSystem.applyAttributes(player);
            }
            com.example.lucid.world.QualiaTravel.tick(player);
            WindigoArmorSet.tickDashTrail(player);
        }
    }

    @SubscribeEvent
    public void onLivingDeath(LivingDeathEvent event) {
        Entity killer = event.getSource().getEntity();
        if (event.getEntity() instanceof ServerPlayer deadPlayer) {
            LucidStats.add(deadPlayer, LucidStat.DRUJ, 1);
            if (deadPlayer.level().dimension() == TiamanaSystem.CHALLENGE_LEVEL) {
                TiamanaSystem.recordFailure(deadPlayer);
            }
        }
        if (killer instanceof ServerPlayer player
                && BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(event.getEntity().getType()).is(VERMIN)) {
            BloomingSystem.addExperience(player, 2);
            if (event.getEntity().getType().getCategory() == net.minecraft.world.entity.MobCategory.CREATURE) {
                LucidStats.add(player, LucidStat.HATE, 1);
            }
        }
        if (event.getEntity() instanceof com.example.lucid.entity.YhvhEntity) {
            var server = event.getEntity().level().getServer();
            List<ServerPlayer> victors = server.getPlayerList().getPlayers().stream()
                    .filter(player -> player.level().dimension() == com.example.lucid.world.QualiaTravel.YHVH)
                    .toList();
            if (victors.isEmpty() && killer instanceof ServerPlayer player) {
                victors = List.of(player);
            }
            for (ServerPlayer player : victors) {
                LucidPlayerData.setBoolean(player, "tiamana", "game_complete", true);
                player.sendSystemMessage(net.minecraft.network.chat.Component.translatable("message.lucid.yhvh_defeated"));
                server.execute(() -> com.example.lucid.world.QualiaTravel.returnToOrigin(player));
            }
        }
        if (event.getEntity().getType() == net.minecraft.world.entity.EntityTypes.COD
                && event.getEntity().level() instanceof ServerLevel serverLevel) {
            if (event.getEntity().getRandom().nextFloat() < 0.12F) {
                event.getEntity().spawnAtLocation(
                        serverLevel, new net.minecraft.world.item.ItemStack(LucidMod.SNORKEL.get()));
            }
            if (event.getEntity().getRandom().nextFloat() < 0.12F) {
                event.getEntity().spawnAtLocation(
                        serverLevel, new net.minecraft.world.item.ItemStack(LucidMod.FLIPPERS.get()));
            }
        }
        if (killer instanceof ServerPlayer player) {
            WindigoArmorSet.applyLifesteal(player, event.getEntity());
        }
    }

    @SubscribeEvent
    public void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        boolean hasRosary = player.getInventory().contains(new net.minecraft.world.item.ItemStack(LucidMod.ROSARY.get()));
        if (!hasRosary && !player.getInventory().add(new net.minecraft.world.item.ItemStack(LucidMod.ROSARY.get()))) {
            player.drop(new net.minecraft.world.item.ItemStack(LucidMod.ROSARY.get()), false);
        }
        LucidStats.apply(player);
    }

    @SubscribeEvent
    public void onRespawnPosition(PlayerRespawnPositionEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        TeleportTransition challengeReturn = TiamanaSystem.failureRespawn(player);
        if (challengeReturn != null) {
            event.setTeleportTransition(challengeReturn);
            return;
        }

        String rebirthDimension = LucidPlayerData.getString(player, "rebirth", "dimension");
        if (!rebirthDimension.isEmpty()) {
            Identifier id = Identifier.tryParse(rebirthDimension);
            var level = id == null ? null : player.level().getServer().getLevel(ResourceKey.create(Registries.DIMENSION, id));
            if (level != null) {
                Vec3 pos = new Vec3(
                        LucidPlayerData.getInt(player, "rebirth", "x") + 0.5,
                        LucidPlayerData.getInt(player, "rebirth", "y"),
                        LucidPlayerData.getInt(player, "rebirth", "z") + 0.5);
                TeleportTransition original = event.getTeleportTransition();
                event.setTeleportTransition(new TeleportTransition(level, pos, Vec3.ZERO,
                        original.yRot(), original.xRot(), original.relatives(), original.postTeleportTransition()));
                return;
            }
        }

        if (GarbSystem.equipped(player, GarbSlot.NECK).is(LucidMod.DYBBUK_NECKLACE.get())) {
            TeleportTransition original = event.getTeleportTransition();
            var level = original.newLevel();
            int x = player.getRandom().nextIntBetweenInclusive(-2048, 2048);
            int z = player.getRandom().nextIntBetweenInclusive(-2048, 2048);
            int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z) + 1;
            event.setTeleportTransition(new TeleportTransition(level, new Vec3(x + 0.5, y, z + 0.5),
                    Vec3.ZERO, original.yRot(), original.xRot(), original.relatives(), original.postTeleportTransition()));
        }
    }

    @SubscribeEvent
    public void onLivingDestroyBlock(LivingDestroyBlockEvent event) {
        if (isProtected(event.getEntity().level(), event.getPos())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public void onMobGriefing(EntityMobGriefingEvent event) {
        if (isProtected(event.getEntity().level(), event.getEntity().blockPosition())) {
            event.setCanGrief(false);
        }
    }

    @SubscribeEvent
    public void onExplosion(ExplosionEvent.Detonate event) {
        List<BlockPos> guards = new ArrayList<>();
        BlockPos center = BlockPos.containing(event.getExplosion().center());
        int radius = GuardCubeBlock.PROTECTION_RADIUS;
        for (BlockPos candidate : BlockPos.betweenClosed(
                center.offset(-radius, -radius, -radius),
                center.offset(radius, radius, radius))) {
            if (event.getLevel().getBlockState(candidate).is(LucidMod.GUARD_CUBE.get())) {
                guards.add(candidate.immutable());
            }
        }
        int radiusSquared = radius * radius;
        event.getAffectedBlocks().removeIf(pos -> guards.stream().anyMatch(guard -> guard.distSqr(pos) <= radiusSquared));
    }

    public static boolean isProtected(Level level, BlockPos target) {
        int radius = GuardCubeBlock.PROTECTION_RADIUS;
        int radiusSquared = radius * radius;
        for (BlockPos guardPos : BlockPos.betweenClosed(
                target.offset(-radius, -radius, -radius),
                target.offset(radius, radius, radius))) {
            if (guardPos.distSqr(target) <= radiusSquared && level.getBlockState(guardPos).is(LucidMod.GUARD_CUBE.get())) {
                return true;
            }
        }
        return false;
    }
}
