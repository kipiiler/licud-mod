package com.example.lucid.progression;

import java.util.Set;

import com.example.lucid.LucidMod;
import com.example.lucid.entity.ManikinEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.Relative;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.phys.Vec3;

public final class TiamanaSystem {
    public static final int TOTAL_EVENTS = 14;
    public static final int CHALLENGE_COUNT = 6;
    public static final ResourceKey<Level> CHALLENGE_LEVEL = ResourceKey.create(
            Registries.DIMENSION, Identifier.fromNamespaceAndPath(LucidMod.MODID, "challenge"));
    private static final String SECTION = "tiamana";
    private static final int CELL_SIZE = 512;

    private TiamanaSystem() {
    }

    public static void activate(ServerPlayer player, BlockPos source) {
        if (player.level().dimension() == CHALLENGE_LEVEL && activeChallenge(player) >= 0) {
            completeChallenge(player);
            return;
        }
        if (completedCount(player) >= TOTAL_EVENTS) {
            player.sendSystemMessage(Component.translatable("message.lucid.rosary_complete"));
            com.example.lucid.world.QualiaTravel.travelTo(player, com.example.lucid.world.QualiaTravel.YHVH);
            return;
        }

        int event = nextEvent(player, source);
        if (event >= CHALLENGE_COUNT) {
            markComplete(player, event);
            player.level().removeBlock(source, false);
            BloomingSystem.addExperience(player, 3);
            player.sendSystemMessage(Component.translatable("message.lucid.tiamana_story_" + (event - CHALLENGE_COUNT + 1)));
            announceProgress(player);
            return;
        }
        enterChallenge(player, source, ChallengeType.values()[event]);
    }

    public static void recordFailure(ServerPlayer player) {
        int active = activeChallenge(player);
        if (active < 0) {
            return;
        }
        int failures = LucidPlayerData.getInt(player, SECTION, "fail_" + active) + 1;
        LucidPlayerData.setInt(player, SECTION, "fail_" + active, failures);
        LucidPlayerData.setBoolean(player, SECTION, "return_after_death", true);
        if (failures >= 3) {
            removeSource(player);
            LucidPlayerData.setInt(player, SECTION, "fail_" + active, 0);
        }
        LucidPlayerData.setInt(player, SECTION, "active", 0);
    }

    public static TeleportTransition failureRespawn(ServerPlayer player) {
        if (!LucidPlayerData.getBoolean(player, SECTION, "return_after_death")) {
            return null;
        }
        LucidPlayerData.setBoolean(player, SECTION, "return_after_death", false);
        return originTransition(player);
    }

    public static int completedCount(net.minecraft.world.entity.player.Player player) {
        return Integer.bitCount(completedMask(player));
    }

    public static int completedMask(net.minecraft.world.entity.player.Player player) {
        return LucidPlayerData.getInt(player, SECTION, "completed");
    }

    public static boolean isComplete(net.minecraft.world.entity.player.Player player, int event) {
        return (completedMask(player) & (1 << event)) != 0;
    }

    public static int activeChallenge(net.minecraft.world.entity.player.Player player) {
        return LucidPlayerData.getInt(player, SECTION, "active") - 1;
    }

    private static void enterChallenge(ServerPlayer player, BlockPos source, ChallengeType type) {
        ServerLevel target = player.level().getServer().getLevel(CHALLENGE_LEVEL);
        if (target == null) {
            player.sendSystemMessage(Component.translatable("message.lucid.challenge_missing"));
            return;
        }
        saveOrigin(player, source);
        LucidPlayerData.setInt(player, SECTION, "active", type.ordinal() + 1);
        int cell = Math.floorMod(player.getUUID().hashCode(), 8192);
        BlockPos origin = new BlockPos(cell * CELL_SIZE, 96, type.ordinal() * 64);
        buildArena(target, origin, type);
        teleport(player, target, Vec3.atBottomCenterOf(origin.offset(0, 2, 0)));
        player.sendSystemMessage(Component.translatable("message.lucid.challenge_enter", type.displayName()));
    }

    private static void completeChallenge(ServerPlayer player) {
        int active = activeChallenge(player);
        if (active < 0) {
            return;
        }
        markComplete(player, active);
        LucidPlayerData.setInt(player, SECTION, "active", 0);
        LucidPlayerData.setInt(player, SECTION, "fail_" + active, 0);
        removeSource(player);
        BloomingSystem.addExperience(player, 5);
        TeleportTransition transition = originTransition(player);
        if (transition != null) {
            player.teleport(transition);
        }
        announceProgress(player);
    }

    private static int nextEvent(ServerPlayer player, BlockPos source) {
        int start = Math.floorMod(player.getUUID().hashCode() ^ source.hashCode(), TOTAL_EVENTS);
        for (int offset = 0; offset < TOTAL_EVENTS; offset++) {
            int event = (start + offset) % TOTAL_EVENTS;
            if (!isComplete(player, event)) {
                return event;
            }
        }
        return 0;
    }

    private static void markComplete(ServerPlayer player, int event) {
        LucidPlayerData.setInt(player, SECTION, "completed", completedMask(player) | (1 << event));
    }

    private static void announceProgress(ServerPlayer player) {
        int count = completedCount(player);
        player.sendSystemMessage(Component.translatable("message.lucid.rosary_progress", count, TOTAL_EVENTS));
        if (count == TOTAL_EVENTS) {
            player.sendSystemMessage(Component.translatable("message.lucid.rosary_complete"));
        }
    }

    private static void saveOrigin(ServerPlayer player, BlockPos source) {
        LucidPlayerData.setString(player, SECTION, "origin_dimension", player.level().dimension().identifier().toString());
        LucidPlayerData.setInt(player, SECTION, "origin_x", player.blockPosition().getX());
        LucidPlayerData.setInt(player, SECTION, "origin_y", player.blockPosition().getY());
        LucidPlayerData.setInt(player, SECTION, "origin_z", player.blockPosition().getZ());
        LucidPlayerData.setString(player, SECTION, "source_dimension", player.level().dimension().identifier().toString());
        LucidPlayerData.setInt(player, SECTION, "source_x", source.getX());
        LucidPlayerData.setInt(player, SECTION, "source_y", source.getY());
        LucidPlayerData.setInt(player, SECTION, "source_z", source.getZ());
    }

    private static TeleportTransition originTransition(ServerPlayer player) {
        Identifier id = Identifier.tryParse(LucidPlayerData.getString(player, SECTION, "origin_dimension"));
        ResourceKey<Level> key = id == null ? Level.OVERWORLD : ResourceKey.create(Registries.DIMENSION, id);
        ServerLevel level = player.level().getServer().getLevel(key);
        if (level == null) {
            level = player.level().getServer().getLevel(Level.OVERWORLD);
        }
        if (level == null) {
            return null;
        }
        Vec3 pos = new Vec3(
                LucidPlayerData.getInt(player, SECTION, "origin_x") + 0.5,
                LucidPlayerData.getInt(player, SECTION, "origin_y") + 0.1,
                LucidPlayerData.getInt(player, SECTION, "origin_z") + 0.5);
        return new TeleportTransition(level, pos, Vec3.ZERO, player.getYRot(), player.getXRot(),
                Set.<Relative>of(), TeleportTransition.PLAY_PORTAL_SOUND.then(TeleportTransition.PLACE_PORTAL_TICKET));
    }

    private static void removeSource(ServerPlayer player) {
        Identifier id = Identifier.tryParse(LucidPlayerData.getString(player, SECTION, "source_dimension"));
        if (id == null) {
            return;
        }
        ServerLevel level = player.level().getServer().getLevel(ResourceKey.create(Registries.DIMENSION, id));
        if (level != null) {
            level.removeBlock(new BlockPos(
                    LucidPlayerData.getInt(player, SECTION, "source_x"),
                    LucidPlayerData.getInt(player, SECTION, "source_y"),
                    LucidPlayerData.getInt(player, SECTION, "source_z")), false);
        }
    }

    private static void buildArena(ServerLevel level, BlockPos origin, ChallengeType type) {
        clear(level, origin.offset(-8, -4, -8), origin.offset(40, 36, 24));
        Block lavender = LucidMod.LAVENDER_BLOCK.get();
        for (int x = -5; x <= 35; x++) {
            for (int z = -5; z <= 18; z++) {
                level.setBlockAndUpdate(origin.offset(x, -1, z), lavender.defaultBlockState());
            }
        }
        switch (type) {
            case ACCELO -> buildAccelo(level, origin);
            case BLASPHEMY -> buildBlasphemy(level, origin);
            case BOULDER -> buildBoulder(level, origin);
            case MARIA -> buildMaria(level, origin);
            case MENGER -> buildMenger(level, origin);
            case VERTICAL -> buildVertical(level, origin);
        }
    }

    private static void buildAccelo(ServerLevel level, BlockPos origin) {
        for (int x = 4; x <= 28; x += 6) {
            level.setBlockAndUpdate(origin.offset(x, 0, (x / 6) % 2 == 0 ? 6 : -2),
                    LucidMod.ACCELO_BLOCK.get().defaultBlockState());
        }
        goal(level, origin.offset(34, 1, 6));
    }

    private static void buildBlasphemy(ServerLevel level, BlockPos origin) {
        for (int x = 4; x <= 30; x += 4) {
            for (int z = -3; z <= 12; z++) {
                if ((x + z) % 5 == 0) {
                    level.setBlockAndUpdate(origin.offset(x, 0, z), Blocks.MAGMA_BLOCK.defaultBlockState());
                }
            }
        }
        level.setBlockAndUpdate(origin.offset(16, 0, 6), LucidMod.BLESSING_CUBE.get().defaultBlockState());
        goal(level, origin.offset(34, 1, 6));
    }

    private static void buildBoulder(ServerLevel level, BlockPos origin) {
        for (int x = 3; x <= 30; x += 3) {
            int gap = Math.floorMod(x * 7, 14) - 3;
            for (int z = -4; z <= 16; z++) {
                if (z != gap && z != gap + 1) {
                    level.setBlockAndUpdate(origin.offset(x, 0, z), Blocks.TUFF.defaultBlockState());
                    level.setBlockAndUpdate(origin.offset(x, 1, z), Blocks.TUFF.defaultBlockState());
                }
            }
        }
        spawnManikin(level, origin.offset(18, 0, 6));
        goal(level, origin.offset(34, 1, 6));
    }

    private static void buildMaria(ServerLevel level, BlockPos origin) {
        for (int x = 4; x <= 30; x += 4) {
            int height = 1 + x / 3;
            level.setBlockAndUpdate(origin.offset(x, height, (x / 4) % 2 == 0 ? 3 : 9),
                    LucidMod.LAVENDER_BLOCK.get().defaultBlockState());
        }
        goal(level, origin.offset(34, 13, 6));
    }

    private static void buildMenger(ServerLevel level, BlockPos origin) {
        for (int x = 3; x <= 30; x++) {
            for (int y = 0; y <= 8; y++) {
                for (int z = 0; z <= 12; z++) {
                    if ((x % 3 != 1 || y % 3 != 1) && (z % 3 != 1 || y % 3 != 1)
                            && (x % 3 != 1 || z % 3 != 1)) {
                        level.setBlockAndUpdate(origin.offset(x, y, z),
                                LucidMod.LAVENDER_BLOCK.get().defaultBlockState());
                    }
                }
            }
        }
        spawnManikin(level, origin.offset(16, 9, 6));
        goal(level, origin.offset(34, 2, 6));
    }

    private static void buildVertical(ServerLevel level, BlockPos origin) {
        for (int y = 0; y <= 28; y += 4) {
            int x = 6 + (y / 4 % 2) * 8;
            level.setBlockAndUpdate(origin.offset(x, y, 6), LucidMod.ACCELO_BLOCK.get().defaultBlockState());
            level.setBlockAndUpdate(origin.offset(x + 1, y, 6), LucidMod.LAVENDER_BLOCK.get().defaultBlockState());
        }
        goal(level, origin.offset(10, 31, 6));
    }

    private static void goal(ServerLevel level, BlockPos pos) {
        level.setBlockAndUpdate(pos, LucidMod.REVELATION_BLOCK.get().defaultBlockState());
    }

    private static void spawnManikin(ServerLevel level, BlockPos pos) {
        ManikinEntity manikin = LucidMod.MANIKIN.get().create(level, EntitySpawnReason.TRIGGERED);
        if (manikin != null) {
            manikin.setPos(Vec3.atBottomCenterOf(pos));
            level.addFreshEntity(manikin);
        }
    }

    private static void clear(ServerLevel level, BlockPos min, BlockPos max) {
        for (BlockPos pos : BlockPos.betweenClosed(min, max)) {
            level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
        }
    }

    private static void teleport(ServerPlayer player, ServerLevel target, Vec3 pos) {
        player.teleport(new TeleportTransition(target, pos, Vec3.ZERO, player.getYRot(), player.getXRot(),
                Set.<Relative>of(), TeleportTransition.PLAY_PORTAL_SOUND.then(TeleportTransition.PLACE_PORTAL_TICKET)));
    }

    public enum ChallengeType {
        ACCELO("Accelo Temple"),
        BLASPHEMY("Blasphemy Temple"),
        BOULDER("Boulder Temple"),
        MARIA("Maria Temple"),
        MENGER("Menger Temple"),
        VERTICAL("Vertical Temple");

        private final String displayName;

        ChallengeType(String displayName) {
            this.displayName = displayName;
        }

        public String displayName() {
            return this.displayName;
        }
    }
}
