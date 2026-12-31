package com.more_recipes.even_more_recipes.frontier2.wood;

import com.more_recipes.even_more_recipes.workshop.machine.MachineLayout;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.simibubi.create.foundation.recipe.IRecipeTypeInfo;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The Planer: a rotating cutter head shaves planks into Veneer and a few Wood Chips. Two input slots, a 9 slot output buffer, no fluids. Everything else is the Workshop machine base.
 */
public class PlanerBlockEntity extends WorkshopMachineBlockEntity<PlaningRecipe> {

    /** Stress per RPM. */
    public static final double STRESS_IMPACT = 4;
    public static final MachineLayout LAYOUT = MachineLayout.items(2, 9);

    public PlanerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, false, LAYOUT);
    }

    @Override
    protected IRecipeTypeInfo recipeTypeInfo() {
        return Woodworks.PLANING;
    }
}
