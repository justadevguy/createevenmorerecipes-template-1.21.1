package com.more_recipes.even_more_recipes.steelvariants;

import com.more_recipes.even_more_recipes.workshop.machine.MachineLayout;
import com.more_recipes.even_more_recipes.trades.TradeBlockEntity;

import com.simibubi.create.foundation.recipe.IRecipeTypeInfo;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** The Shot Blaster: a wheel that peens stone smooth and strips patina off Weathering Sheeting. */
public class ShotBlasterBlockEntity extends TradeBlockEntity {

    public static final MachineLayout LAYOUT = MachineLayout.items(1, 3);

    public ShotBlasterBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, LAYOUT);
    }

    @Override
    protected IRecipeTypeInfo recipeTypeInfo() {
        return WhiteIron.SHOT_BLASTING;
    }
}
