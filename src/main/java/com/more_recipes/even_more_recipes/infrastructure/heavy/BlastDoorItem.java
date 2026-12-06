package com.more_recipes.even_more_recipes.infrastructure.heavy;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/** Places all nine parts of the Blast Door; {@link BlastDoorBlock#getStateForPlacement} has checked that they are free. */
public class BlastDoorItem extends BlockItem {

    public BlastDoorItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    protected boolean placeBlock(BlockPlaceContext context, BlockState state) {
        Level level = context.getLevel();
        BlockPos controller = context.getClickedPos();
        for (int part = 0; part < 9; part++) {
            if (part == BlastDoorBlock.CONTROLLER)
                continue;
            level.setBlock(BlastDoorBlock.partPos(controller, state.getValue(BlastDoorBlock.FACING), part),
                state.setValue(BlastDoorBlock.PART, part), Block.UPDATE_ALL);
        }
        return super.placeBlock(context, state);
    }
}
