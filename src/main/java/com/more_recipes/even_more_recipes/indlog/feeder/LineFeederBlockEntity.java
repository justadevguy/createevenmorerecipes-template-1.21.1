package com.more_recipes.even_more_recipes.indlog.feeder;

import com.more_recipes.even_more_recipes.indlog.twins.TieredLogistics;
import com.more_recipes.even_more_recipes.network.port.ProductionPortBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Line Feeder: a Production Port for whole production lines. On top of everything a Production Port reads it
 * resolves Industry III Frame controllers (their {@code frame_processing} recipes for that machine) and Grand
 * Multiblock item hatches (an input hatch orders the controller's ingredients, an output hatch only packs its
 * products). Industry IV machines are Workshop machines, which the Production Port already reads. Its Batches go up to
 * {@link #LINE_BATCHES}, because a framework machine runs dozens of recipes per cycle.
 */
public class LineFeederBlockEntity extends ProductionPortBlockEntity {

    public static final int LINE_BATCHES = 64;

    public LineFeederBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    /** Batches: 64 (Compressed 256, Supercompressed 1024). Read while the behaviours are built, so from the block. */
    @Override
    protected int maxBatches() {
        return LINE_BATCHES * switch (TieredLogistics.of(getBlockState())) {
            case NONE, CALLOY -> 1;
            case COMPRESSED -> 4;
            case SUPER -> 16;
        };
    }

    /** Orders every 40 ticks (Compressed 20, Supercompressed 13). */
    @Override
    protected int requestInterval() {
        return Math.max(5, (int) (REQUEST_INTERVAL / TieredLogistics.of(getBlockState()).speedFactor()));
    }

    @Override
    protected boolean extendedResolve() {
        return true;
    }
}
