package com.more_recipes.even_more_recipes.kinetic.actors;

import com.simibubi.create.content.contraptions.actors.plough.PloughBlock;
import com.simibubi.create.content.contraptions.actors.plough.PloughMovementBehaviour;
import com.simibubi.create.content.contraptions.behaviour.MovementContext;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The Steel Plough: Create's plough for the block in front, which it breaks (stalling the contraption) as usual,
 * and for the two blocks beside it. Those are cleared on the spot (no stall, drops collected) and then ploughed
 * with Create's own per-position logic, which tills the ground below and shoves entities.
 */
public class SteelPloughMovementBehaviour extends PloughMovementBehaviour {

    @Override
    public void visitNewPosition(MovementContext context, BlockPos pos) {
        Level world = context.world;
        if (world.isClientSide) {
            super.visitNewPosition(context, pos);
            return;
        }
        if (ActorStrip.claim(world, pos))
            super.visitNewPosition(context, pos);
        for (BlockPos side : ActorStrip.sides(context, pos, context.state.getValue(PloughBlock.FACING))) {
            if (!world.isLoaded(side) || !ActorStrip.claim(world, side))
                continue;
            BlockState state = world.getBlockState(side);
            if (canBreak(world, side, state)) {
                destroyBlock(context, side);
                onBlockBroken(context, side, state);
            }
            // Nothing breakable is left here, so this only damages entities and tills.
            super.visitNewPosition(context, side);
        }
    }
}
