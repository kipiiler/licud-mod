package com.example.lucid.worldgen;

import com.example.lucid.LucidMod;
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

public final class AbbleSurfaceFeature extends Feature<NoneFeatureConfiguration> {
    public AbbleSurfaceFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        int startX = context.origin().getX() & ~15;
        int startZ = context.origin().getZ() & ~15;

        for (int dx = 0; dx < 16; dx++) {
            for (int dz = 0; dz < 16; dz++) {
                int x = startX + dx;
                int z = startZ + dz;
                int surfaceY = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z) - 1;
                BlockState surface = random.nextInt(5) == 0
                        ? Blocks.OAK_LOG.defaultBlockState()
                        : LucidMod.ABBLE_BLOCK.get().defaultBlockState();
                for (int depth = 0; depth < 3; depth++) {
                    BlockPos pos = new BlockPos(x, surfaceY - depth, z);
                    BlockState existing = level.getBlockState(pos);
                    if (existing.isAir() || !existing.getFluidState().isEmpty()) {
                        break;
                    }
                    level.setBlock(pos, surface, 2);
                }
            }
        }

        int treeCount = 1 + random.nextInt(3);
        for (int i = 0; i < treeCount; i++) {
            int x = startX + 2 + random.nextInt(12);
            int z = startZ + 2 + random.nextInt(12);
            int y = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z);
            placeCombTree(level, random, new BlockPos(x, y, z));
        }
        return true;
    }

    private static void placeCombTree(WorldGenLevel level, RandomSource random, BlockPos base) {
        int height = 4 + random.nextInt(3);
        for (int y = 0; y <= height + 2; y++) {
            if (!level.isEmptyBlock(base.above(y))) {
                return;
            }
        }
        BlockState trunk = LucidMod.PULP_BLOCK.get().defaultBlockState();
        BlockState crown = LucidMod.COMB_BLOCK.get().defaultBlockState();
        for (int y = 0; y < height; y++) {
            level.setBlock(base.above(y), trunk, 2);
        }
        BlockPos crownCenter = base.above(height);
        for (int dy = -1; dy <= 1; dy++) {
            int radius = dy == 1 ? 1 : 2;
            for (int dx = -radius; dx <= radius; dx++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    if (Math.abs(dx) + Math.abs(dz) <= radius + 1) {
                        BlockPos pos = crownCenter.offset(dx, dy, dz);
                        if (level.isEmptyBlock(pos)) {
                            level.setBlock(pos, crown, 2);
                        }
                    }
                }
            }
        }
    }
}
