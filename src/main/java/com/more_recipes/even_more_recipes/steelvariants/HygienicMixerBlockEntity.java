package com.more_recipes.even_more_recipes.steelvariants;

import com.more_recipes.even_more_recipes.trades.TradeBlockEntity;
import com.more_recipes.even_more_recipes.workshop.machine.MachineLayout;
import com.simibubi.create.foundation.recipe.IRecipeTypeInfo;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** The Hygienic Mixer: dairy from Pasteurised Milk at better yields than the open routes. */
public class HygienicMixerBlockEntity extends TradeBlockEntity {

    public static final MachineLayout LAYOUT = MachineLayout.items(3, 3).withInputTank(4000).withOutputTanks(1, 4000);

    public HygienicMixerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, LAYOUT);
    }

    @Override
    protected IRecipeTypeInfo recipeTypeInfo() {
        return SteelVariants.HYGIENIC_MIXING;
    }
}
