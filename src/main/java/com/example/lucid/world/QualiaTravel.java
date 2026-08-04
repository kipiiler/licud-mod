package com.example.lucid.world;

import java.util.Set;

import com.example.lucid.LucidMod;
import com.example.lucid.progression.TiamanaSystem;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Relative;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.phys.Vec3;

public final class QualiaTravel {
    public static final ResourceKey<Level> QUALIA = ResourceKey.create(
            Registries.DIMENSION, Identifier.fromNamespaceAndPath(LucidMod.MODID, "qualia"));
    public static final ResourceKey<Level> DIVINE_FLAT = key("divine_flat");
    public static final ResourceKey<Level> DUNGEON_ALMA = key("dungeon_alma");
    public static final ResourceKey<Level> FIRMAMENT = key("firmament");
    public static final ResourceKey<Level> YHVH = key("yhvh");
    private static final String ROOT_KEY = "lucid_qualia_return";
    private static final int CELL_SIZE = 2048;

    private QualiaTravel() {
    }

    public static void travel(ServerPlayer player) {
        player.closeContainer();
        if (isLucidQualia(player.level().dimension())) {
            returnToOrigin(player);
        } else {
            enterQualia(player);
        }
    }

    private static void enterQualia(ServerPlayer player) {
        ServerLevel target = player.level().getServer().getLevel(QUALIA);
        if (target == null) {
            player.sendSystemMessage(net.minecraft.network.chat.Component.translatable("message.lucid.qualia_missing"));
            return;
        }
        saveOrigin(player);
        long hash = player.getUUID().getMostSignificantBits() ^ player.getUUID().getLeastSignificantBits();
        int cellX = Math.floorMod((int)hash, 1024) - 512;
        int cellZ = Math.floorMod((int)(hash >>> 32), 1024) - 512;
        BlockPos landing = new BlockPos(cellX * CELL_SIZE, 16, cellZ * CELL_SIZE);
        com.example.lucid.progression.LucidPlayerData.setInt(player, "qualia", "personal_x", landing.getX());
        com.example.lucid.progression.LucidPlayerData.setInt(player, "qualia", "personal_z", landing.getZ());
        buildLanding(target, landing);
        teleport(player, target, Vec3.atBottomCenterOf(landing.above()));
    }

    public static void travelTo(ServerPlayer player, ResourceKey<Level> destination) {
        if (destination == YHVH && TiamanaSystem.completedCount(player) < TiamanaSystem.TOTAL_EVENTS) {
            player.sendSystemMessage(net.minecraft.network.chat.Component.translatable("message.lucid.yhvh_locked"));
            return;
        }
        ServerLevel target = player.level().getServer().getLevel(destination);
        if (target == null) {
            player.sendSystemMessage(net.minecraft.network.chat.Component.translatable("message.lucid.qualia_missing"));
            return;
        }
        if (!isLucidQualia(player.level().dimension())) {
            saveOrigin(player);
        }
        BlockPos landing = destination == FIRMAMENT ? new BlockPos(0, 64, 0)
                : destination == DIVINE_FLAT ? new BlockPos(0, -55, 0)
                : destination == DUNGEON_ALMA ? new BlockPos(0, -63, 0)
                : new BlockPos(0, 1, 0);
        if (destination == FIRMAMENT) {
            buildFirmament(target, landing);
        } else if (destination == DUNGEON_ALMA) {
            buildDungeonAlma(target, landing);
        } else if (destination == YHVH) {
            ensureYhvh(target);
        }
        teleport(player, target, Vec3.atBottomCenterOf(landing.above()));
    }

    public static void returnToOrigin(ServerPlayer player) {
        CompoundTag data = returnData(player);
        Identifier dimensionId = Identifier.tryParse(data.getStringOr("dimension", Level.OVERWORLD.identifier().toString()));
        ResourceKey<Level> destination = dimensionId == null
                ? Level.OVERWORLD
                : ResourceKey.create(Registries.DIMENSION, dimensionId);
        ServerLevel target = player.level().getServer().getLevel(destination);
        if (target == null) {
            target = player.level().getServer().getLevel(Level.OVERWORLD);
        }
        if (target == null) {
            return;
        }
        Vec3 position = new Vec3(
                data.getDoubleOr("x", target.getRespawnData().pos().getX() + 0.5),
                data.getDoubleOr("y", target.getRespawnData().pos().getY() + 1.0),
                data.getDoubleOr("z", target.getRespawnData().pos().getZ() + 0.5));
        teleport(player, target, position);
    }

    public static void tick(ServerPlayer player) {
        if (player.level().dimension() != QUALIA || player.tickCount % 40 != 0) {
            return;
        }
        int originX = com.example.lucid.progression.LucidPlayerData.getInt(player, "qualia", "personal_x");
        int originZ = com.example.lucid.progression.LucidPlayerData.getInt(player, "qualia", "personal_z");
        int dx = player.blockPosition().getX() - originX;
        int dz = player.blockPosition().getZ() - originZ;
        boolean eastWest = Math.abs(dz) <= 32 && Math.abs(dx) >= 968;
        boolean northSouth = Math.abs(dx) <= 32 && Math.abs(dz) >= 968;
        if (!eastWest && !northSouth) {
            return;
        }
        int pillarX = eastWest ? originX + Math.round(dx / 1000.0F) * 1000 : originX;
        int pillarZ = northSouth ? originZ + Math.round(dz / 1000.0F) * 1000 : originZ;
        BlockPos landing = new BlockPos(pillarX, 16, pillarZ);
        if (!player.level().getBlockState(landing).is(LucidMod.OSMIUM_BLOCK.get())) {
            buildLanding((ServerLevel)player.level(), landing);
        }
    }

    private static void saveOrigin(ServerPlayer player) {
        CompoundTag data = new CompoundTag();
        data.putString("dimension", player.level().dimension().identifier().toString());
        data.putDouble("x", player.getX());
        data.putDouble("y", player.getY());
        data.putDouble("z", player.getZ());
        CompoundTag root = player.getPersistentData();
        CompoundTag persisted = root.getCompoundOrEmpty(Player.PERSISTED_NBT_TAG);
        persisted.put(ROOT_KEY, data);
        root.put(Player.PERSISTED_NBT_TAG, persisted);
    }

    private static CompoundTag returnData(Player player) {
        return player.getPersistentData().getCompoundOrEmpty(Player.PERSISTED_NBT_TAG).getCompoundOrEmpty(ROOT_KEY);
    }

    private static void buildLanding(ServerLevel level, BlockPos landing) {
        for (int x = -7; x <= 8; x++) {
            for (int z = -7; z <= 8; z++) {
                for (int y = level.getMinY(); y <= landing.getY(); y++) {
                    level.setBlockAndUpdate(new BlockPos(landing.getX() + x, y, landing.getZ() + z),
                            LucidMod.OSMIUM_BLOCK.get().defaultBlockState());
                }
            }
        }
        for (int x = -8; x <= 9; x++) {
            for (int z = -8; z <= 9; z++) {
                if (x >= -7 && x <= 8 && z >= -7 && z <= 8) {
                    continue;
                }
                for (int y = level.getMinY(); y <= 0; y++) {
                    level.setBlockAndUpdate(new BlockPos(landing.getX() + x, y, landing.getZ() + z),
                            Blocks.WATER.defaultBlockState());
                }
            }
        }
        level.setBlockAndUpdate(landing.offset(7, 1, 0), LucidMod.JANQUALIA_BLOCK.get().defaultBlockState());
    }

    private static void buildFirmament(ServerLevel level, BlockPos landing) {
        for (int x = -48; x <= 48; x++) {
            for (int z = -48; z <= 48; z++) {
                boolean landingPad = Math.abs(x) <= 2 && Math.abs(z) <= 2;
                boolean hole = !landingPad && Math.floorMod(x, 8) < 4 && Math.floorMod(z, 8) < 4;
                level.setBlockAndUpdate(landing.offset(x, -1, z),
                        hole ? Blocks.AIR.defaultBlockState() : Blocks.GRASS_BLOCK.defaultBlockState());
            }
        }
        level.setBlockAndUpdate(landing.offset(12, 0, 0), LucidMod.JANQUALIA_BLOCK.get().defaultBlockState());
    }

    private static void buildDungeonAlma(ServerLevel level, BlockPos landing) {
        for (int x = -40; x <= 40; x++) {
            for (int z = -40; z <= 40; z++) {
                boolean wall = (Math.floorMod(x, 12) == 0 && Math.floorMod(z, 6) > 1)
                        || (Math.floorMod(z, 12) == 0 && Math.floorMod(x, 6) > 1);
                for (int y = 0; y <= 4; y++) {
                    level.setBlockAndUpdate(landing.offset(x, y, z), wall
                            ? LucidMod.PLASTER_BLOCK.get().defaultBlockState()
                            : Blocks.AIR.defaultBlockState());
                }
                level.setBlockAndUpdate(landing.offset(x, 5, z), LucidMod.PLASTER_BLOCK.get().defaultBlockState());
            }
        }
        level.setBlockAndUpdate(landing.offset(6, 0, 0), LucidMod.JANQUALIA_BLOCK.get().defaultBlockState());
    }

    private static void ensureYhvh(ServerLevel level) {
        var bounds = new net.minecraft.world.phys.AABB(-96, level.getMinY(), -96, 96, level.getMaxY(), 96);
        if (!level.getEntitiesOfClass(com.example.lucid.entity.YhvhEntity.class, bounds).isEmpty()) {
            return;
        }
        com.example.lucid.entity.YhvhEntity boss = LucidMod.YHVH.get().create(
                level, net.minecraft.world.entity.EntitySpawnReason.TRIGGERED);
        if (boss != null) {
            boss.setPos(0.5, 1.0, 18.5);
            level.addFreshEntity(boss);
        }
    }

    private static void teleport(ServerPlayer player, ServerLevel level, Vec3 position) {
        level.playSound(null, BlockPos.containing(position), SoundEvents.PORTAL_TRAVEL, SoundSource.PLAYERS, 0.7F, 1.2F);
        player.teleport(new TeleportTransition(
                level,
                position,
                Vec3.ZERO,
                player.getYRot(),
                player.getXRot(),
                Set.of(),
                TeleportTransition.PLAY_PORTAL_SOUND.then(TeleportTransition.PLACE_PORTAL_TICKET)));
    }

    private static ResourceKey<Level> key(String name) {
        return ResourceKey.create(Registries.DIMENSION, Identifier.fromNamespaceAndPath(LucidMod.MODID, name));
    }

    private static boolean isLucidQualia(ResourceKey<Level> key) {
        return key == QUALIA || key == DIVINE_FLAT || key == DUNGEON_ALMA || key == FIRMAMENT || key == YHVH
                || key == TiamanaSystem.CHALLENGE_LEVEL;
    }
}
