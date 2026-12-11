package com.more_recipes.even_more_recipes.traps.blocks;

import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Implemented by armed traps (landmines, bear traps, claymores, tripwires) that can be safely disarmed
 * by Wire Cutters or a Contraption Mine Sweeper.
 */
public interface DisarmableTrap {
    boolean isArmed(BlockState state);

    boolean disarmWithCutters(BlockState state, Level level, BlockPos pos, @Nullable Player player);
}
