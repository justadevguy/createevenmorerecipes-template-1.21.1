package com.more_recipes.even_more_recipes.fluids.crude;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.more_recipes.even_more_recipes.fluids.ExpansionFluids;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * An oil seep: a pool of 3 to 6 Crude Oil sources in the ground at the surface, ringed with Bitumen sources (30% of the
 * rim blocks). It only appears above a chunk that has an oil deposit ({@link OilDeposits#has}, deterministic from the
 * seed, so nothing is written during world generation).
 */
public class OilSeepFeature extends Feature<NoneFeatureConfiguration> {

    public static final float BITUMEN_CHANCE = 0.3f;

    public OilSeepFeature() {
        super(NoneFeatureConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos origin = context.origin();
        RandomSource random = context.random();
        ChunkPos chunk = new ChunkPos(origin);
        if (!OilDeposits.has(level.getSeed(), chunk, level.getBiome(new BlockPos(chunk.getMiddleBlockX(), OilDeposits.BIOME_Y,
            chunk.getMiddleBlockZ()))))
            return false;

        // Candidate columns within 3 blocks, nearest (with some jitter) first.
        List<BlockPos> columns = new ArrayList<>();
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                BlockPos column = surface(level, origin.getX() + dx, origin.getZ() + dz);
                if (column != null && Math.abs(column.getY() - origin.getY()) <= 1)
                    columns.add(column);
            }
        }
        columns.sort(Comparator.comparingDouble(pos -> pos.distSqr(origin) + random.nextDouble() * 3));
        int count = 3 + random.nextInt(4);
        if (columns.size() < count)
            return false;

        BlockState crude = ExpansionFluids.CRUDE_OIL.block().get().defaultBlockState();
        BlockState bitumen = ExpansionFluids.BITUMEN.block().get().defaultBlockState();
        Set<BlockPos> pool = new HashSet<>();
        for (int i = 0; i < count; i++) {
            BlockPos pos = columns.get(i);
            level.setBlock(pos, crude, 2);
            level.scheduleTick(pos, crude.getFluidState().getType(), 0);
            pool.add(pos);
        }
        for (BlockPos pos : List.copyOf(pool)) {
            for (Direction direction : Direction.Plane.HORIZONTAL) {
                BlockPos rim = pos.relative(direction);
                if (pool.contains(rim) || random.nextFloat() >= BITUMEN_CHANCE)
                    continue;
                BlockPos column = surface(level, rim.getX(), rim.getZ());
                if (column != null && column.getY() == pos.getY() && !pool.contains(column)) {
                    level.setBlock(column, bitumen, 2);
                    level.scheduleTick(column, bitumen.getFluidState().getType(), 0);
                    pool.add(column);
                }
            }
        }
        return true;
    }

    /** The topmost solid ground block of a column (not under or in a fluid), or null. */
    private static BlockPos surface(WorldGenLevel level, int x, int z) {
        int y = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z) - 1;
        BlockPos pos = new BlockPos(x, y, z);
        BlockState state = level.getBlockState(pos);
        if (!state.getFluidState().isEmpty() || state.isAir() || !state.isSolid())
            return null;
        return pos;
    }
}
