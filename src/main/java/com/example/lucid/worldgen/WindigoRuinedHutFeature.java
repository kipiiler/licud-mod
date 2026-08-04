package com.example.lucid.worldgen;

import com.example.lucid.LucidMod;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.item.DyeColor;
import net.minecraft.core.Direction;

public final class WindigoRuinedHutFeature extends Feature<NoneFeatureConfiguration> {
    private static final int MIN_SUMMIT_Y = 140;
    private static final int MIN_FALLBACK_Y = 90;
    private static final int SUMMIT_SCAN_RADIUS = 16;
    private static final int SUMMIT_HEIGHT_TOLERANCE = 10;
    private static final int MAX_SITE_RELIEF = 8;
    private static final int MAX_FALLBACK_RELIEF = 16;
    private static final int HUT_CELL_CHUNKS = 4;
    private static final ResourceKey<LootTable> HUT_LOOT = ResourceKey.create(
            Registries.LOOT_TABLE,
            Identifier.fromNamespaceAndPath(LucidMod.MODID, "chests/windigo_ruined_hut"));
    private static final ResourceKey<LootTable> SUMMIT_HUT_LOOT = ResourceKey.create(
            Registries.LOOT_TABLE,
            Identifier.fromNamespaceAndPath(LucidMod.MODID, "chests/windigo_ruined_hut_summit"));

    public WindigoRuinedHutFeature() {
        super(NoneFeatureConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        if (!isSelectedHutChunk(origin)) {
            return false;
        }
        Rotation rotation = Rotation.values()[random.nextInt(Rotation.values().length)];
        Site site = findHutSite(level, origin, rotation);
        if (site == null) {
            return false;
        }

        BlockPos base = site.center().atY(site.surfaceY());
        clearInterior(level, base, rotation);
        buildFoundation(level, base, rotation, random);
        buildWalls(level, base, rotation, random);
        buildRoof(level, base, rotation, random);
        buildInterior(level, base, rotation, random, site.summit());
        buildExtinguishedCamp(level, base, rotation, random);
        return true;
    }

    private static boolean isSelectedHutChunk(BlockPos origin) {
        int chunkX = Math.floorDiv(origin.getX(), 16);
        int chunkZ = Math.floorDiv(origin.getZ(), 16);
        int cellX = Math.floorDiv(chunkX, HUT_CELL_CHUNKS);
        int cellZ = Math.floorDiv(chunkZ, HUT_CELL_CHUNKS);
        long mixed = cellX * 341873128712L ^ cellZ * 132897987541L;
        int selected = (int)Math.floorMod(mixed, HUT_CELL_CHUNKS * HUT_CELL_CHUNKS);
        return Math.floorMod(chunkX, HUT_CELL_CHUNKS) == selected % HUT_CELL_CHUNKS
                && Math.floorMod(chunkZ, HUT_CELL_CHUNKS) == selected / HUT_CELL_CHUNKS;
    }

    private static Site findHutSite(WorldGenLevel level, BlockPos origin, Rotation rotation) {
        int chunkMinX = Math.floorDiv(origin.getX(), 16) * 16;
        int chunkMinZ = Math.floorDiv(origin.getZ(), 16) * 16;
        int chunkCenterX = chunkMinX + 8;
        int chunkCenterZ = chunkMinZ + 8;
        int nearbySummit = Integer.MIN_VALUE;

        for (int x = chunkCenterX - SUMMIT_SCAN_RADIUS; x <= chunkCenterX + SUMMIT_SCAN_RADIUS; x += 4) {
            for (int z = chunkCenterZ - SUMMIT_SCAN_RADIUS; z <= chunkCenterZ + SUMMIT_SCAN_RADIUS; z += 4) {
                nearbySummit = Math.max(nearbySummit, surfaceY(level, x, z));
            }
        }
        Site bestSummit = null;
        int bestSummitScore = Integer.MIN_VALUE;
        Site bestFallback = null;
        int bestFallbackScore = Integer.MIN_VALUE;
        for (int x = chunkMinX + 2; x <= chunkMinX + 14; x += 3) {
            for (int z = chunkMinZ + 2; z <= chunkMinZ + 14; z += 3) {
                Site candidate = inspectSite(level, new BlockPos(x, 0, z), rotation);
                if (candidate == null) {
                    continue;
                }

                if (candidate.surfaceY() >= MIN_SUMMIT_Y
                        && candidate.surfaceY() >= nearbySummit - SUMMIT_HEIGHT_TOLERANCE
                        && candidate.relief() <= MAX_SITE_RELIEF) {
                    int summitScore = candidate.surfaceY() * 16 - candidate.relief() * 24;
                    if (summitScore > bestSummitScore) {
                        bestSummit = candidate.asSummit();
                        bestSummitScore = summitScore;
                    }
                }

                if (candidate.surfaceY() >= MIN_FALLBACK_Y && candidate.relief() <= MAX_FALLBACK_RELIEF) {
                    int fallbackScore = candidate.surfaceY() * 4 - candidate.relief() * 32;
                    if (fallbackScore > bestFallbackScore) {
                        bestFallback = candidate;
                        bestFallbackScore = fallbackScore;
                    }
                }
            }
        }
        return bestSummit != null ? bestSummit : bestFallback;
    }

    private static Site inspectSite(WorldGenLevel level, BlockPos center, Rotation rotation) {
        int minSurface = Integer.MAX_VALUE;
        int maxSurface = Integer.MIN_VALUE;
        for (int x = -5; x <= 5; x += 2) {
            for (int z = -7; z <= 4; z += 2) {
                BlockPos sample = local(center, x, 0, z, rotation);
                int surface = surfaceY(level, sample.getX(), sample.getZ());
                minSurface = Math.min(minSurface, surface);
                maxSurface = Math.max(maxSurface, surface);
                if (!level.getFluidState(sample.atY(surface - 1)).isEmpty()) {
                    return null;
                }
            }
        }
        int relief = maxSurface - minSurface;
        return new Site(center, maxSurface, relief, false);
    }

    private static int surfaceY(WorldGenLevel level, int x, int z) {
        return level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z);
    }

    private static void clearInterior(WorldGenLevel level, BlockPos base, Rotation rotation) {
        for (int x = -3; x <= 3; x++) {
            for (int z = -2; z <= 2; z++) {
                for (int y = 1; y <= 5; y++) {
                    place(level, base, x, y, z, Blocks.AIR.defaultBlockState(), rotation);
                }
            }
        }
    }

    private static void buildFoundation(WorldGenLevel level, BlockPos base, Rotation rotation, RandomSource random) {
        for (int x = -4; x <= 4; x++) {
            for (int z = -3; z <= 3; z++) {
                BlockState foundation = random.nextFloat() < 0.24F
                        ? Blocks.MOSSY_COBBLESTONE.defaultBlockState()
                        : random.nextBoolean()
                                ? Blocks.COBBLESTONE.defaultBlockState()
                                : Blocks.STONE_BRICKS.defaultBlockState();
                place(level, base, x, -1, z, foundation, rotation);
                if (Math.abs(x) <= 3 && Math.abs(z) <= 2) {
                    BlockState floor = random.nextFloat() < 0.12F
                            ? Blocks.COBBLESTONE.defaultBlockState()
                            : Blocks.SPRUCE_PLANKS.defaultBlockState();
                    place(level, base, x, 0, z, floor, rotation);
                }

                BlockPos support = local(base, x, -2, z, rotation);
                for (int depth = 0; depth < MAX_FALLBACK_RELIEF + 2 && level.getBlockState(support).canBeReplaced(); depth++) {
                    level.setBlock(support, foundation, 2);
                    support = support.below();
                }
            }
        }
    }

    private static void buildWalls(WorldGenLevel level, BlockPos base, Rotation rotation, RandomSource random) {
        for (int x : new int[] {-4, 4}) {
            for (int z : new int[] {-3, 3}) {
                for (int y = 1; y <= 5; y++) {
                    place(level, base, x, y, z, Blocks.STRIPPED_SPRUCE_LOG.defaultBlockState(), rotation);
                }
            }
        }

        for (int y = 1; y <= 3; y++) {
            for (int x = -3; x <= 3; x++) {
                if (!(Math.abs(x) <= 1 && y <= 2)) {
                    decayedWall(level, base, x, y, -3, rotation, random);
                }
                decayedWall(level, base, x, y, 3, rotation, random);
            }
            for (int z = -2; z <= 2; z++) {
                decayedWall(level, base, -4, y, z, rotation, random);
                decayedWall(level, base, 4, y, z, rotation, random);
            }
        }

        for (int y = 1; y <= 6; y++) {
            BlockState chimney = y == 3 || random.nextFloat() < 0.3F
                    ? Blocks.MOSSY_STONE_BRICKS.defaultBlockState()
                    : Blocks.STONE_BRICKS.defaultBlockState();
            place(level, base, 3, y, 2, chimney, rotation);
        }
    }

    private static void decayedWall(
            WorldGenLevel level,
            BlockPos base,
            int x,
            int y,
            int z,
            Rotation rotation,
            RandomSource random) {
        if (random.nextFloat() < (y == 3 ? 0.28F : 0.12F)) {
            return;
        }
        BlockState wall = y == 1 && random.nextFloat() < 0.45F
                ? Blocks.COBBLESTONE.defaultBlockState()
                : Blocks.SPRUCE_PLANKS.defaultBlockState();
        place(level, base, x, y, z, wall, rotation);
    }

    private static void buildRoof(WorldGenLevel level, BlockPos base, Rotation rotation, RandomSource random) {
        BlockState lowerRoof = Blocks.SPRUCE_SLAB.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.TOP);
        for (int z = -4; z <= 4; z++) {
            for (int x = -5; x <= 5; x++) {
                int absX = Math.abs(x);
                if (absX > 5 || random.nextFloat() < (z >= 2 ? 0.24F : 0.1F)) {
                    continue;
                }
                int y = absX >= 4 ? 4 : absX >= 2 ? 5 : 6;
                BlockState roof = absX % 2 == 0 ? lowerRoof : Blocks.SPRUCE_PLANKS.defaultBlockState();
                place(level, base, x, y, z, roof, rotation);
            }
        }
    }

    private static void buildInterior(
            WorldGenLevel level,
            BlockPos base,
            Rotation rotation,
            RandomSource random,
            boolean summit) {
        BlockState bed = Blocks.BED.pick(DyeColor.RED).defaultBlockState()
                .setValue(BedBlock.FACING, Direction.SOUTH);
        place(level, base, -2, 1, 1, bed.setValue(BedBlock.PART, BedPart.FOOT), rotation);
        place(level, base, -2, 1, 2, bed.setValue(BedBlock.PART, BedPart.HEAD), rotation);
        place(level, base, 0, 1, 2, Blocks.CRAFTING_TABLE.defaultBlockState(), rotation);
        place(level, base, 1, 3, 2, Blocks.COBWEB.defaultBlockState(), rotation);
        place(level, base, -3, 3, -1, Blocks.COBWEB.defaultBlockState(), rotation);
        if (summit && random.nextFloat() < 0.12F) {
            place(level, base, -3, 1, -1, LucidMod.BLESSING_CUBE.get().defaultBlockState(), rotation);
        }

        BlockState chest = Blocks.CHEST.defaultBlockState()
                .setValue(ChestBlock.FACING, net.minecraft.core.Direction.WEST)
                .rotate(rotation);
        BlockPos chestPos = local(base, 2, 1, 0, rotation);
        level.setBlock(chestPos, chest, 2);
        if (level.getBlockEntity(chestPos) instanceof RandomizableContainerBlockEntity container) {
            container.setLootTable(summit ? SUMMIT_HUT_LOOT : HUT_LOOT);
            container.setLootTableSeed(random.nextLong());
        }
    }

    private static void buildExtinguishedCamp(
            WorldGenLevel level,
            BlockPos base,
            Rotation rotation,
            RandomSource random) {
        BlockPos campCenter = local(base, 0, 0, -7, rotation);
        int campY = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, campCenter.getX(), campCenter.getZ());
        BlockPos campBase = campCenter.atY(campY);
        for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) {
                if (Math.abs(x) + Math.abs(z) == 1) {
                    BlockState ring = random.nextBoolean()
                            ? Blocks.COBBLESTONE.defaultBlockState()
                            : Blocks.MOSSY_COBBLESTONE.defaultBlockState();
                    level.setBlock(campBase.offset(x, -1, z), ring, 2);
                }
            }
        }
        level.setBlock(
                campBase,
                Blocks.CAMPFIRE.defaultBlockState().setValue(CampfireBlock.LIT, false),
                2);
        BlockState seat = Blocks.SPRUCE_LOG.defaultBlockState()
                .setValue(RotatedPillarBlock.AXIS, Direction.Axis.Z)
                .rotate(rotation);
        level.setBlock(campBase.offset(new BlockPos(-3, 0, 0).rotate(rotation)), seat, 2);
        level.setBlock(campBase.offset(new BlockPos(3, 0, 0).rotate(rotation)), seat, 2);
    }

    private static void place(
            WorldGenLevel level,
            BlockPos base,
            int x,
            int y,
            int z,
            BlockState state,
            Rotation rotation) {
        BlockPos pos = local(base, x, y, z, rotation);
        level.setBlock(pos, state.rotate(rotation), 2);
    }

    private static BlockPos local(BlockPos base, int x, int y, int z, Rotation rotation) {
        return base.offset(new BlockPos(x, y, z).rotate(rotation));
    }

    private record Site(BlockPos center, int surfaceY, int relief, boolean summit) {
        private Site asSummit() {
            return new Site(this.center, this.surfaceY, this.relief, true);
        }
    }
}
