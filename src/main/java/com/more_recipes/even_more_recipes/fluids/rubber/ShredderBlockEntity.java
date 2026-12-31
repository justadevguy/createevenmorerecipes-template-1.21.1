package com.more_recipes.even_more_recipes.fluids.rubber;

import com.more_recipes.even_more_recipes.trades.TradeRecipe;
import com.more_recipes.even_more_recipes.workshop.machine.MachineLayout;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;

import com.simibubi.create.foundation.recipe.IRecipeTypeInfo;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** The Tyre Shredder: old tyres back to crumb, Carbon Black and Fuel Oil, always at a loss. */
public class ShredderBlockEntity extends WorkshopMachineBlockEntity<TradeRecipe> {

    public static final double STRESS = 8;
    public static final MachineLayout LAYOUT = MachineLayout.items(2, 9).withOutputTanks(1, 4000);
    public static final MachineLayout COMPRESSED_LAYOUT = LAYOUT.compressed();

    public ShredderBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, boolean compressed) {
        super(type, pos, state, compressed, compressed ? COMPRESSED_LAYOUT : LAYOUT);
    }

    @Override
    protected IRecipeTypeInfo recipeTypeInfo() {
        return RubberWorks.TYRE_SHREDDING;
    }
}
