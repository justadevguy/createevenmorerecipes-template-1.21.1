package com.more_recipes.even_more_recipes.trades;

import com.more_recipes.even_more_recipes.workshop.machine.MachineLayout;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Base of the block entities of the Trades machines: the plain (non-Compressed) Workshop machine with its own layout. A machine
 * is one tiny subclass that names its recipe type; everything else is the Workshop machine base
 * ({@code guide/systems/workshop.md} "Machine base").
 */
public abstract class TradeBlockEntity extends WorkshopMachineBlockEntity<TradeRecipe> {

    protected TradeBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, MachineLayout layout) {
        super(type, pos, state, false, layout);
    }
}
