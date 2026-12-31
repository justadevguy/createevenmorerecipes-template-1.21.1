package com.more_recipes.even_more_recipes.fluids3.earth.water;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.fluids3.Fluids3;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * A hot spring: an irregular pool of radius 2 or 3 and depth 2 carved into the natural ground above sea level, filled with
 * Hot Spring Water sources whose surface sits one block below the rim, ringed with gravel, stone and smooth basalt. One spring
 * in {@value #MUD_PERCENT}% also gets a mud pot of 1 to 3 Thermal Mud sources beside it. It is skipped when the spot is flat
 * enough nowhere, rests on caves, or touches water or lava. Placed at the {@code lakes} step, before trees and plants.
 */
public class HotSpringFeature extends Feature<NoneFeatureConfiguration> {

    public static final int MUD_PERCENT = 25;
    private static final int NONE = Integer.MIN_VALUE;

    public HotSpringFeature() {
        super(NoneFeatureConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        int radius = 2 + random.nextInt(2);
        int reach = radius + 2;
        int size = reach * 2 + 1;
        int cx = origin.getX();
        int cz = origin.getZ();

        int[][] top = new int[size][size];
        for (int dx = -reach; dx <= reach; dx++)
            for (int dz = -reach; dz <= reach; dz++)
                top[dx + reach][dz + reach] = topOf(level, cx + dx, cz + dz);
        int y0 = top[reach][reach];
        if (y0 == NONE || y0 < level.getSeaLevel() + 2)
            return false;

        // The irregular pool and its ring.
        boolean[][] pool = new boolean[size][size];
        int poolCount = 0;
        for (int dx = -radius - 1; dx <= radius + 1; dx++) {
            for (int dz = -radius - 1; dz <= radius + 1; dz++) {
                double d = Math.sqrt(dx * dx + dz * dz) + (random.nextDouble() - 0.5) * 1.2;
                if (d <= radius + 0.2) {
                    pool[dx + reach][dz + reach] = true;
                    poolCount++;
                }
            }
        }
        if (poolCount < 8)
            return false;
        boolean[][] ring = new boolean[size][size];
        for (int i = 1; i < size - 1; i++)
            for (int j = 1; j < size - 1; j++)
                ring[i][j] = !pool[i][j] && (pool[i + 1][j] || pool[i - 1][j] || pool[i][j + 1] || pool[i][j - 1]);

        // Validate everything before touching a block.
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                int x = cx + i - reach;
                int z = cz + j - reach;
                if (pool[i][j]) {
                    int t = top[i][j];
                    if (t == NONE || Math.abs(t - y0) > 1 || !carvable(level, x, y0 - 2, z) || !carvable(level, x, y0 - 1, z)
                        || !solidBase(level, x, y0 - 3, z) || !clearAbove(level, x, t + 1, z))
                        return false;
                } else if (ring[i][j]) {
                    int t = top[i][j];
                    if (t == NONE || t < y0 - 1 || t > y0 + 2 || !solidBase(level, x, y0 - 2, z) || !solidBase(level, x, y0 - 1, z))
                        return false;
                }
                for (int y = y0 - 3; y <= y0 + 2; y++)
                    if (!level.getBlockState(new BlockPos(x, y, z)).getFluidState().isEmpty())
                        return false;
            }
        }

        // Carve and fill.
        BlockState water = Fluids3.HOT_SPRING_WATER.block().get().defaultBlockState();
        BlockState air = Blocks.AIR.defaultBlockState();
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                int x = cx + i - reach;
                int z = cz + j - reach;
                if (pool[i][j]) {
                    for (int y = y0; y <= top[i][j] + 1; y++)
                        level.setBlock(new BlockPos(x, y, z), air, 2);
                    for (int y = y0 - 2; y <= y0 - 1; y++)
                        setFluid(level, new BlockPos(x, y, z), water);
                } else if (ring[i][j] && top[i][j] <= y0) {
                    level.setBlock(new BlockPos(x, top[i][j], z), rim(random), 2);
                }
            }
        }

        if (random.nextInt(100) < MUD_PERCENT)
            mudPot(level, random, top, pool, ring, reach, cx, cz, y0);
        return true;
    }

    private static void mudPot(WorldGenLevel level, RandomSource random, int[][] top, boolean[][] pool, boolean[][] ring,
                               int reach, int cx, int cz, int y0) {
        int size = top.length;
        List<BlockPos> candidates = new ArrayList<>();
        for (int i = 1; i < size - 1; i++) {
            for (int j = 1; j < size - 1; j++) {
                if (pool[i][j] || ring[i][j] || top[i][j] == NONE || Math.abs(top[i][j] - y0) > 1)
                    continue;
                if (ring[i + 1][j] || ring[i - 1][j] || ring[i][j + 1] || ring[i][j - 1])
                    candidates.add(new BlockPos(cx + i - reach, top[i][j], cz + j - reach));
            }
        }
        if (candidates.isEmpty())
            return;
        BlockState mud = Fluids3.THERMAL_MUD.block().get().defaultBlockState();
        BlockPos first = candidates.get(random.nextInt(candidates.size()));
        int count = 1 + random.nextInt(3);
        List<BlockPos> placed = new ArrayList<>();
        BlockPos current = first;
        for (int n = 0; n < count && current != null; n++) {
            if (!contained(level, current, mud))
                break;
            setFluid(level, current, mud);
            placed.add(current);
            BlockPos next = null;
            for (Direction dir : Direction.Plane.HORIZONTAL) {
                BlockPos around = current.relative(dir);
                if (candidates.contains(around) && !placed.contains(around)) {
                    next = around;
                    break;
                }
            }
            current = next;
        }
    }

    /** A mud source is safe where its four horizontal neighbours are all blocks (or other mud). */
    private static boolean contained(WorldGenLevel level, BlockPos pos, BlockState mud) {
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            BlockState state = level.getBlockState(pos.relative(dir));
            if (state.isAir() || (!state.getFluidState().isEmpty() && !state.is(mud.getBlock())))
                return false;
        }
        return true;
    }

    private static void setFluid(WorldGenLevel level, BlockPos pos, BlockState fluid) {
        level.setBlock(pos, fluid, 2);
        level.scheduleTick(pos, fluid.getFluidState().getType(), 0);
    }

    private static BlockState rim(RandomSource random) {
        float r = random.nextFloat();
        Block block = r < 0.4f ? Blocks.GRAVEL : r < 0.75f ? Blocks.STONE : Blocks.SMOOTH_BASALT;
        return block.defaultBlockState();
    }

    /** The y of the topmost natural ground block of a column, or {@link #NONE}. */
    private static int topOf(WorldGenLevel level, int x, int z) {
        int y = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z) - 1;
        BlockState state = level.getBlockState(new BlockPos(x, y, z));
        return state.getFluidState().isEmpty() && natural(state) ? y : NONE;
    }

    private static boolean natural(BlockState state) {
        return state.is(BlockTags.DIRT) || state.is(BlockTags.BASE_STONE_OVERWORLD) || state.is(BlockTags.SAND)
            || state.is(BlockTags.TERRACOTTA) || state.is(Blocks.GRAVEL) || state.is(Blocks.SNOW_BLOCK)
            || state.is(Blocks.PACKED_ICE) || state.is(Blocks.ICE) || state.is(BlockTags.SNOW);
    }

    private static boolean carvable(WorldGenLevel level, int x, int y, int z) {
        BlockState state = level.getBlockState(new BlockPos(x, y, z));
        return state.getFluidState().isEmpty() && !state.hasBlockEntity() && !state.isAir() && state.getDestroySpeed(level, new BlockPos(x, y, z)) >= 0;
    }

    private static boolean solidBase(WorldGenLevel level, int x, int y, int z) {
        BlockState state = level.getBlockState(new BlockPos(x, y, z));
        return !state.isAir() && state.getFluidState().isEmpty();
    }

    private static boolean clearAbove(WorldGenLevel level, int x, int y, int z) {
        BlockState state = level.getBlockState(new BlockPos(x, y, z));
        return state.isAir() || state.canBeReplaced();
    }
}
