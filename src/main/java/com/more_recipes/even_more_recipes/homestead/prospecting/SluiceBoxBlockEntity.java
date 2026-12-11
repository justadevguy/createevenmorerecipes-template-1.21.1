package com.more_recipes.even_more_recipes.homestead.prospecting;

import com.more_recipes.even_more_recipes.workshop.machine.MachineLayout;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.simibubi.create.foundation.recipe.IRecipeTypeInfo;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Washes gravel, sand, mud, and paydirt with water into nuggets, flint, and silt.
 */
public class SluiceBoxBlockEntity extends WorkshopMachineBlockEntity<SluicingRecipe> {

    public static final double STRESS_IMPACT = 4;
    public static final MachineLayout LAYOUT = MachineLayout.items(1, 9).withInputTank(4000);
    public static final MachineLayout COMPRESSED_LAYOUT = LAYOUT.compressed();

    public SluiceBoxBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, boolean compressed) {
        super(type, pos, state, compressed, compressed ? COMPRESSED_LAYOUT : LAYOUT);
    }

    @Override
    protected IRecipeTypeInfo recipeTypeInfo() {
        return HomesteadProspecting.SLUICING;
    }

    @Override
    protected void clientTick() {
        if (clientState() != State.RUNNING || level == null) return;
        RandomSource random = level.random;
        if (random.nextInt(compressed ? 2 : 4) != 0) return;
        level.addParticle(ParticleTypes.SPLASH,
            worldPosition.getX() + 0.25 + random.nextDouble() * 0.5,
            worldPosition.getY() + 0.9,
            worldPosition.getZ() + 0.25 + random.nextDouble() * 0.5,
            0, 0.04, 0);
    }
}
