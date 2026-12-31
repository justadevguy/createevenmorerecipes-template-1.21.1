package com.more_recipes.even_more_recipes.steelvariants;

import com.more_recipes.even_more_recipes.trades.TradeBlockEntity;
import com.more_recipes.even_more_recipes.workshop.machine.MachineLayout;
import com.simibubi.create.foundation.recipe.IRecipeTypeInfo;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** The Pasteuriser: milk in the input tank comes out as Pasteurised Milk. It needs no item. */
public class PasteuriserBlockEntity extends TradeBlockEntity {

    public static final MachineLayout LAYOUT = MachineLayout.items(1, 1).withInputTank(4000).withOutputTanks(1, 4000);

    public PasteuriserBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, LAYOUT);
    }

    @Override
    protected IRecipeTypeInfo recipeTypeInfo() {
        return SteelVariants.PASTEURISING;
    }
}
