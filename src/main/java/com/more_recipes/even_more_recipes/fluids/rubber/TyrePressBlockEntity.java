package com.more_recipes.even_more_recipes.fluids.rubber;

import com.more_recipes.even_more_recipes.trades.TradeRecipe;
import com.more_recipes.even_more_recipes.workshop.machine.MachineLayout;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;

import com.simibubi.create.foundation.recipe.IRecipeTypeInfo;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** The Tyre Press: compound, cord and fabric into tyres of three sizes. */
public class TyrePressBlockEntity extends WorkshopMachineBlockEntity<TradeRecipe> {

    public static final double STRESS = 8;
    public static final MachineLayout LAYOUT = MachineLayout.items(3, 9);
    public static final MachineLayout COMPRESSED_LAYOUT = LAYOUT.compressed();

    public TyrePressBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, boolean compressed) {
        super(type, pos, state, compressed, compressed ? COMPRESSED_LAYOUT : LAYOUT);
    }

    @Override
    protected IRecipeTypeInfo recipeTypeInfo() {
        return RubberWorks.TYRE_PRESSING;
    }
}
