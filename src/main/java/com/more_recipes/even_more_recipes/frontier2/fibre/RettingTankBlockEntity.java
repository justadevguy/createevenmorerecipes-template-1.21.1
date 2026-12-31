package com.more_recipes.even_more_recipes.frontier2.fibre;

import com.more_recipes.even_more_recipes.workshop.machine.MachineLayout;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.simibubi.create.foundation.recipe.IRecipeTypeInfo;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The Retting Tank: a slow agitator steeps Flax and Hemp stalks in Water until the fibre comes loose, and the soak water
 * turns into Retting Liquor. Three input slots, a 4000 mB input tank that takes only fluids a recipe uses (Water), a 9 slot
 * output buffer and one 2000 mB output tank. Everything else is the Workshop machine base.
 */
public class RettingTankBlockEntity extends WorkshopMachineBlockEntity<RettingRecipe> {

    /** Stress per RPM. */
    public static final double STRESS_IMPACT = 4;
    public static final MachineLayout LAYOUT = MachineLayout.items(3, 9).withInputTank(4000).withOutputTanks(1, 2000);

    public RettingTankBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, false, LAYOUT);
    }

    @Override
    protected boolean organic() {
        return true;
    }

    @Override
    protected IRecipeTypeInfo recipeTypeInfo() {
        return Fibre.RETTING;
    }

    /** Green-brown bubbles rise while it soaks. */
    @Override
    protected void clientTick() {
        if (clientState() != State.RUNNING || level == null)
            return;
        RandomSource random = level.random;
        if (random.nextInt(8) != 0)
            return;
        double x = worldPosition.getX() + 0.25 + random.nextDouble() * 0.5;
        double z = worldPosition.getZ() + 0.25 + random.nextDouble() * 0.5;
        level.addParticle(ParticleTypes.BUBBLE_POP, x, worldPosition.getY() + 0.7, z, 0, 0.01, 0);
    }
}
