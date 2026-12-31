package com.more_recipes.even_more_recipes.frontier2.textile;

import com.more_recipes.even_more_recipes.workshop.machine.MachineLayout;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.simibubi.create.foundation.recipe.IRecipeTypeInfo;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The Rope Walk: a spinning hook twists twine into rope and coils it, and tars it when Pine Pitch is piped in. Three input
 * slots, a 2000 mB input tank that takes only fluids a recipe uses (Pine Pitch), a 9 slot output buffer. Everything else is
 * the Workshop machine base.
 */
public class RopeWalkBlockEntity extends WorkshopMachineBlockEntity<RopeWalkRecipe> {

    /** Stress per RPM. */
    public static final double STRESS_IMPACT = 4;
    public static final MachineLayout LAYOUT = MachineLayout.items(3, 9).withInputTank(2000);

    public RopeWalkBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, false, LAYOUT);
    }

    @Override
    protected IRecipeTypeInfo recipeTypeInfo() {
        return Textile.ROPE_WALKING;
    }
}
