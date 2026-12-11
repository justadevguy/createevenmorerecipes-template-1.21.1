package com.more_recipes.even_more_recipes.traps.blocks;

import com.simibubi.create.api.behaviour.movement.MovementBehaviour;
import com.simibubi.create.content.contraptions.behaviour.MovementContext;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Contraption movement behaviour for the Mine Sweeper: disarms any DisarmableTrap it passes over.
 */
public class MineSweeperMovementBehaviour implements MovementBehaviour {

    @Override
    public void visitNewPosition(MovementContext context, BlockPos pos) {
        Level level = context.world;
        if (level.isClientSide) {
            return;
        }
        for (int dy = -1; dy <= 0; dy++) {
            BlockPos check = pos.offset(0, dy, 0);
            BlockState state = level.getBlockState(check);
            if (state.getBlock() instanceof DisarmableTrap disarmable && disarmable.isArmed(state)) {
                if (disarmable.disarmWithCutters(state, level, check, null)) {
                    level.playSound(null, check, SoundEvents.SHEEP_SHEAR, SoundSource.BLOCKS, 0.7f, 1.2f);
                }
            }
        }
    }
}
