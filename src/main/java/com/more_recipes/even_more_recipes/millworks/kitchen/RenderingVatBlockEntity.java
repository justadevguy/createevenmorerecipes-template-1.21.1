package com.more_recipes.even_more_recipes.millworks.kitchen;

import com.more_recipes.even_more_recipes.workshop.machine.MachineLayout;
import com.simibubi.create.foundation.recipe.IRecipeTypeInfo;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** The Rendering Vat: 2 input slots, 4 outputs and a 2000 mB water tank; see {@link HeatedKitchenBlockEntity}. */
public class RenderingVatBlockEntity extends HeatedKitchenBlockEntity<RenderingRecipe> {

    /** Stress per RPM. */
    public static final double STRESS_IMPACT = 4;
    public static final int TANK_CAPACITY = 2000;
    public static final MachineLayout LAYOUT = MachineLayout.items(2, 4).withInputTank(TANK_CAPACITY);

    public RenderingVatBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, LAYOUT);
    }

    @Override
    protected IRecipeTypeInfo recipeTypeInfo() {
        return KitchenWorks.RENDERING;
    }

    @Override
    protected void clientTick() {
        puff(ParticleTypes.SMOKE, 5, 0.95);
    }
}
