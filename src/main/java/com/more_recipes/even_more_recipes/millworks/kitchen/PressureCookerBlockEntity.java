package com.more_recipes.even_more_recipes.millworks.kitchen;

import com.more_recipes.even_more_recipes.workshop.machine.MachineLayout;
import com.simibubi.create.foundation.recipe.IRecipeTypeInfo;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** The Pressure Cooker: 3 input slots, 4 outputs and a 2000 mB water tank; see {@link HeatedKitchenBlockEntity}. */
public class PressureCookerBlockEntity extends HeatedKitchenBlockEntity<PressureCookingRecipe> {

    /** Stress per RPM. */
    public static final double STRESS_IMPACT = 4;
    public static final int TANK_CAPACITY = 2000;
    public static final MachineLayout LAYOUT = MachineLayout.items(3, 4).withInputTank(TANK_CAPACITY);

    public PressureCookerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, LAYOUT);
    }

    @Override
    protected IRecipeTypeInfo recipeTypeInfo() {
        return KitchenWorks.PRESSURE_COOKING;
    }

    @Override
    protected void clientTick() {
        puff(ParticleTypes.CLOUD, 6, 1.05);
    }
}
