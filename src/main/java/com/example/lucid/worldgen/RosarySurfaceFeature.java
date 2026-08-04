package com.example.lucid.worldgen;

import com.mojang.serialization.Codec;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

public final class RosarySurfaceFeature extends Feature<NoneFeatureConfiguration> {
    private static final BlockState[][] PALETTES = {
            {Blocks.AMETHYST_BLOCK.defaultBlockState(), Blocks.CALCITE.defaultBlockState()},
            {Blocks.MOSS_BLOCK.defaultBlockState(), Blocks.TERRACOTTA.defaultBlockState()},
            {Blocks.PACKED_ICE.defaultBlockState(), Blocks.BLUE_ICE.defaultBlockState()},
            {Blocks.PURPUR_BLOCK.defaultBlockState(), Blocks.PRISMARINE.defaultBlockState()},
            {Blocks.RED_SAND.defaultBlockState(), Blocks.SPONGE.defaultBlockState()}
    };

    public RosarySurfaceFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        int startX = context.origin().getX() & ~15;
        int startZ = context.origin().getZ() & ~15;
        BlockState[] palette = PALETTES[random.nextInt(PALETTES.length)];
        int pattern = random.nextInt(3);
        for (int dx = 0; dx < 16; dx++) {
            for (int dz = 0; dz < 16; dz++) {
                int x = startX + dx;
                int z = startZ + dz;
                int y = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z) - 1;
                BlockPos top = new BlockPos(x, y, z);
                if (!level.getBlockState(top).isAir()) {
                    int choice = switch (pattern) {
                        case 0 -> (dx + dz) & 1;
                        case 1 -> (dx / 4 + dz / 4) & 1;
                        default -> (dx % 5 == 0 || dz % 5 == 0) ? 1 : 0;
                    };
                    level.setBlock(top, palette[choice], 2);
                }
            }
        }
        if (random.nextInt(48) == 0) {
            int x = startX + 8;
            int z = startZ + 8;
            int y = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z);
            BlockPos center = new BlockPos(x, y, z);
            for (int dx = -3; dx <= 3; dx++) {
                for (int dz = -3; dz <= 3; dz++) {
                    if (Math.abs(dx) == 3 || Math.abs(dz) == 3) {
                        level.setBlock(center.offset(dx, -1, dz),
                                com.example.lucid.LucidMod.ESSENCE_BLOCK.get().defaultBlockState(), 2);
                    }
                }
            }
            for (int dx : new int[] {-3, 3}) {
                for (int dz : new int[] {-3, 3}) {
                    for (int dy = 0; dy <= 3; dy++) {
                        level.setBlock(center.offset(dx, dy, dz),
                                com.example.lucid.LucidMod.LAVENDER_BLOCK.get().defaultBlockState(), 2);
                    }
                }
            }
            level.setBlock(center, com.example.lucid.LucidMod.REVELATION_BLOCK.get().defaultBlockState(), 2);
        } else if (random.nextInt(18) == 0) {
            int x = startX + 8;
            int z = startZ + 8;
            int y = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z);
            level.setBlock(new BlockPos(x, y, z), com.example.lucid.LucidMod.BLESSING_CUBE.get().defaultBlockState(), 2);
        } else if (random.nextInt(28) == 0) {
            int x = startX + 8;
            int z = startZ + 8;
            int y = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z);
            level.setBlock(new BlockPos(x, y, z), com.example.lucid.LucidMod.CACHE_CUBE.get().defaultBlockState(), 2);
        }
        return true;
    }
}
