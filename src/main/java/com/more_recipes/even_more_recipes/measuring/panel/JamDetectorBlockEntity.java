package com.more_recipes.even_more_recipes.measuring.panel;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Signals when something is stuck behind it: the same stack on a belt segment or depot, or an unchanged, non-empty
 * inventory, for the set time.
 */
public class JamDetectorBlockEntity extends TimerPanelBlockEntity {

    private static final int[] LIMITS = { 5, 10, 20, 30, 60 };

    public JamDetectorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, false, 1);
    }

    @Override
    public int[] limits() {
        return LIMITS;
    }

    @Override
    protected long lastedTicks() {
        return watcher.readable() ? watcher.stuckTicks(level.getGameTime()) : -1;
    }

    @Override
    protected String stateKey(boolean tripped) {
        return tripped ? "jammed" : "waiting";
    }
}
