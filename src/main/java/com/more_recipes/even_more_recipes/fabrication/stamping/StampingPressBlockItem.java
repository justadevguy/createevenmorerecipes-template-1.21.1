package com.more_recipes.even_more_recipes.fabrication.stamping;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.kinetics.belt.BeltBlock;
import com.simibubi.create.content.kinetics.belt.BeltSlope;
import com.simibubi.create.content.processing.AssemblyOperatorBlockItem;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The Stamping Press item: clicking the top of a flat belt or a Depot (a Trip Anvil is one) places the press two
 * blocks above, as Create's press item does. Basins and Weighted Ejectors are not worked, so they do not count.
 */
public class StampingPressBlockItem extends AssemblyOperatorBlockItem {

    public StampingPressBlockItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    protected boolean operatesOn(LevelReader level, BlockPos pos, BlockState placedOnState) {
        if (AllBlocks.BELT.has(placedOnState))
            return placedOnState.getValue(BeltBlock.SLOPE) == BeltSlope.HORIZONTAL;
        return AllBlocks.DEPOT.has(placedOnState) || placedOnState.getBlock() instanceof com.simibubi.create.content.logistics.depot.DepotBlock;
    }
}
