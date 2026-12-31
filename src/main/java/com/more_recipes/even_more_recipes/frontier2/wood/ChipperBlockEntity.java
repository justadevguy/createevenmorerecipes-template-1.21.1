package com.more_recipes.even_more_recipes.frontier2.wood;

import com.more_recipes.even_more_recipes.workshop.machine.MachineLayout;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.simibubi.create.foundation.recipe.IRecipeTypeInfo;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The Wood Chipper: a spinning blade drum chops logs, planks and leaves into Wood Chips. Two input slots, a 9 slot output buffer, no fluids. Everything else is the Workshop machine base.
 */
public class ChipperBlockEntity extends WorkshopMachineBlockEntity<ChippingRecipe> {

    /** Stress per RPM. */
    public static final double STRESS_IMPACT = 6;
    public static final MachineLayout LAYOUT = MachineLayout.items(2, 9);

    public ChipperBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, false, LAYOUT);
    }

    @Override
    protected IRecipeTypeInfo recipeTypeInfo() {
        return Woodworks.CHIPPING;
    }
}
