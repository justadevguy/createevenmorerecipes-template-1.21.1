package com.more_recipes.even_more_recipes.logext;

import java.util.function.Supplier;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * An extension plate that gives out redstone (the Gauge Output): a weak signal on every side, read from
 * {@link LogExtBlockEntity#redstoneSignal()}. The block entity updates its neighbours when the signal changes.
 */
public class LogExtSignalBlock extends LogExtBlock {

    public LogExtSignalBlock(Properties properties, LogExtKind kind,
                             Supplier<? extends BlockEntityType<? extends LogExtBlockEntity>> type) {
        super(properties, kind, type);
    }

    @Override
    protected boolean isSignalSource(BlockState state) {
        return true;
    }

    /**
     * Not towards the host: {@code direction} is the way from the block asking to this one, so the host asks with the opposite
     * of {@code FACING}. A Stock Link or Factory Gauge that felt its own plate's signal would switch itself off (a powered
     * link is disabled, a powered gauge is paused), so the plate never powers the block it is bolted to.
     */
    @Override
    protected int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        if (direction == state.getValue(FACING).getOpposite())
            return 0;
        return level.getBlockEntity(pos) instanceof LogExtBlockEntity extension ? extension.redstoneSignal() : 0;
    }
}
