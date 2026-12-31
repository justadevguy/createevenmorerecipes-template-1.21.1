package com.more_recipes.even_more_recipes.frontier.calloy_machines;

import com.more_recipes.even_more_recipes.workshop.machine.MachineLayout;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.simibubi.create.AllRecipeTypes;
import com.simibubi.create.content.kinetics.press.PressingRecipe;
import com.simibubi.create.foundation.recipe.IRecipeTypeInfo;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Calloy Rolling Mill BE: runs Create's {@code pressing} recipes at 2x speed, up to 2 runs per cycle.
 */
public class CalloyRollingMillBlockEntity extends WorkshopMachineBlockEntity<PressingRecipe> {

    public static final double STRESS_IMPACT = 4.0;
    public static final MachineLayout LAYOUT = MachineLayout.items(1, 9).withMaxRuns(2);

    public CalloyRollingMillBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, false, LAYOUT);
    }

    @Override
    protected IRecipeTypeInfo recipeTypeInfo() {
        return AllRecipeTypes.PRESSING;
    }

    @Override
    protected float speedMultiplier() {
        return 2.0f;
    }
}
