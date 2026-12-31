package com.more_recipes.even_more_recipes.frontier2.gear;

import com.more_recipes.even_more_recipes.workshop.machine.MachineLayout;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.simibubi.create.foundation.recipe.IRecipeTypeInfo;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The Fletcher's Bench: a fletching wheel binds heads, shafts and feathers into arrows. Four input slots, a 9
 * slot output buffer, no fluids. Everything else is the Workshop machine base.
 */
public class FletchersBenchBlockEntity extends WorkshopMachineBlockEntity<FletchingRecipe> {

    /** Stress per RPM. */
    public static final double STRESS_IMPACT = 4;
    public static final MachineLayout LAYOUT = MachineLayout.items(4, 9);

    public FletchersBenchBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, false, LAYOUT);
    }

    @Override
    protected IRecipeTypeInfo recipeTypeInfo() {
        return Gear.FLETCHING;
    }
}
