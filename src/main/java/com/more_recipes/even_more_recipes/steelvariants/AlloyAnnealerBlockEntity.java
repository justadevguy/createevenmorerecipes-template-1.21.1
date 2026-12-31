package com.more_recipes.even_more_recipes.steelvariants;

import com.more_recipes.even_more_recipes.trades.TradeBlockEntity;
import com.more_recipes.even_more_recipes.workshop.machine.MachineLayout;
import com.simibubi.create.foundation.recipe.IRecipeTypeInfo;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** The Alloy Annealer: a Workshop-base bench with one input slot and a quench-water tank. */
public class AlloyAnnealerBlockEntity extends TradeBlockEntity {

    public static final MachineLayout LAYOUT = MachineLayout.items(1, 3).withInputTank(4000);

    public AlloyAnnealerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, LAYOUT);
    }

    @Override
    protected IRecipeTypeInfo recipeTypeInfo() {
        return SteelVariants.ANNEALING;
    }
}
