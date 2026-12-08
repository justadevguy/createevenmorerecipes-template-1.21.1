package com.more_recipes.even_more_recipes.millworks.mills;

import com.more_recipes.even_more_recipes.workshop.machine.MachineLayout;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.simibubi.create.foundation.recipe.IRecipeTypeInfo;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** The Pug Mill: pug milling recipes (up to two items and a fluid in, up to two items out); a 2000 mB input tank. */
public class PugMillBlockEntity extends WorkshopMachineBlockEntity<PugMillingRecipe> {

    /** Stress per RPM. */
    public static final double STRESS_IMPACT = 4;
    public static final int TANK = 2000;
    public static final MachineLayout LAYOUT = MachineLayout.items(2, 4).withInputTank(TANK);

    public PugMillBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, false, LAYOUT);
    }

    @Override
    protected IRecipeTypeInfo recipeTypeInfo() {
        return MillMachines.PUG_MILLING;
    }
}
