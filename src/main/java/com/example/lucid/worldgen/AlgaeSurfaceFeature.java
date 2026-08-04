package com.example.lucid.worldgen;

import com.example.lucid.LucidMod;
import com.mojang.serialization.Codec;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

public final class AlgaeSurfaceFeature extends Feature<NoneFeatureConfiguration> {
    public AlgaeSurfaceFeature(Codec<NoneFeatureConfiguration> codec) {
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
                BlockPos surfacePos = new BlockPos(x, surfaceY, z);
                BlockState existing = level.getBlockState(surfacePos);
                if (existing.isAir() || !existing.getFluidState().isEmpty()) {
                    continue;
                }

                int patch = random.nextInt(20);
                BlockState top = patch < 4
                        ? LucidMod.GRASS_GRASS_BLOCK.get().defaultBlockState()
                        : patch == 4
                                ? LucidMod.MOSS_BLOCK.get().defaultBlockState()
                                : patch == 5
                                        ? LucidMod.LIMESTONE_TILE_BLOCK.get().defaultBlockState()
                                        : LucidMod.LIMESTONE_BLOCK.get().defaultBlockState();
                level.setBlock(surfacePos, top, 2);
                for (int depth = 1; depth <= 4; depth++) {
                    BlockPos below = surfacePos.below(depth);
                    BlockState belowState = level.getBlockState(below);
                    if (belowState.isAir() || !belowState.getFluidState().isEmpty()) {
                        break;
                    }
                    level.setBlock(below, LucidMod.LIMESTONE_BLOCK.get().defaultBlockState(), 2);
                }
            }
        }
        if (random.nextInt(64) == 0) {
            int x = startX + 8;
            int z = startZ + 8;
            int y = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z);
            BlockPos center = new BlockPos(x, y, z);
            for (int dx = -2; dx <= 2; dx++) {
                for (int dz = -2; dz <= 2; dz++) {
                    level.setBlock(center.offset(dx, -1, dz),
                            LucidMod.ESSENCE_BLOCK.get().defaultBlockState(), 2);
                }
            }
            for (int dy = 0; dy <= 3; dy++) {
                level.setBlock(center.offset(-2, dy, -2), LucidMod.LAVENDER_BLOCK.get().defaultBlockState(), 2);
                level.setBlock(center.offset(2, dy, -2), LucidMod.LAVENDER_BLOCK.get().defaultBlockState(), 2);
                level.setBlock(center.offset(-2, dy, 2), LucidMod.LAVENDER_BLOCK.get().defaultBlockState(), 2);
                level.setBlock(center.offset(2, dy, 2), LucidMod.LAVENDER_BLOCK.get().defaultBlockState(), 2);
            }
            level.setBlock(center, LucidMod.REVELATION_BLOCK.get().defaultBlockState(), 2);
        }
        return true;
    }
}
