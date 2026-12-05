package com.more_recipes.even_more_recipes.workshop.coke_oven;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Coke Oven Bricks (and Compressed Coke Oven Bricks): the shell of the multiblock. A plain block that tells nearby
 * controllers to re-check their structure when it is placed or removed, so an oven forms the moment its last brick
 * goes in.
 */
public class CokeOvenBricksBlock extends Block {

    private final boolean compressed;

    public CokeOvenBricksBlock(Properties properties, boolean compressed) {
        super(properties);
        this.compressed = compressed;
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean isMoving) {
        super.onPlace(state, level, pos, oldState, isMoving);
        CokeOvenStructure.pingControllers(level, pos, compressed);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        super.onRemove(state, level, pos, newState, isMoving);
        CokeOvenStructure.pingControllers(level, pos, compressed);
    }
}
