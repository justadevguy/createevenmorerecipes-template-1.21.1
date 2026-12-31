package com.more_recipes.even_more_recipes.measuring.panel;

import com.simibubi.create.content.kinetics.base.KineticBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Signals when the machine behind sits idle: its shaft has stood still, or its items and fluids have not changed, for
 * the set time.
 */
public class IdleMonitorBlockEntity extends TimerPanelBlockEntity {

    private static final int[] LIMITS = { 10, 30, 60, 120, 300 };

    /** Game time the machine behind stopped turning, or -1 while it turns or has no shaft. */
    private long stoppedSince = -1;

    public IdleMonitorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, true, 1);
    }

    @Override
    public int[] limits() {
        return LIMITS;
    }

    @Override
    protected long lastedTicks() {
        long time = level.getGameTime();
        BlockPos target = behind();
        KineticBlockEntity kinetic = level.isLoaded(target)
            && level.getBlockEntity(target) instanceof KineticBlockEntity k ? k : null;
        if (kinetic != null && kinetic.getSpeed() == 0) {
            if (stoppedSince < 0)
                stoppedSince = time;
        } else {
            stoppedSince = -1;
        }
        if (kinetic == null && !watcher.readable())
            return -1;
        long quiet = watcher.readable() ? watcher.quietTicks(time) : 0;
        return Math.max(quiet, stoppedSince < 0 ? 0 : time - stoppedSince);
    }

    @Override
    protected String stateKey(boolean tripped) {
        return tripped ? "idle" : "quiet";
    }
}
