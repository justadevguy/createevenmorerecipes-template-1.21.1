package com.more_recipes.even_more_recipes.fluids.concrete;

import com.more_recipes.even_more_recipes.workshop.machine.MachineLayout;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.simibubi.create.foundation.recipe.IRecipeTypeInfo;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The Concrete Mixer: 4 input slots, a 4000 mB water input tank (only fluids a recipe takes) and one 8000 mB drain-only
 * output tank (Liquid Concrete). Cement (or Slag Cement), sand, gravel and 1000 mB of water make 1000 mB of Liquid
 * Concrete in 200 ticks at 16 RPM. There is no item output buffer. Contraption mixing is not implemented.
 */
public class ConcreteMixerBlockEntity extends WorkshopMachineBlockEntity<ConcreteMixingRecipe> {

    /** Stress per RPM. */
    public static final double STRESS_IMPACT = 6;
    public static final MachineLayout LAYOUT = MachineLayout.items(4, 0).withInputTank(4000).withOutputTanks(1, 8000);

    public ConcreteMixerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, false, LAYOUT);
    }

    /**
     * The Supercompressed Concrete Mixer (guide/systems/compressed.md, chat 5c): {@code compressed} with a Supercompressed block gives the
     * SUPER tier, whose layout and speed the Workshop base derives from the Compressed layout. (The Compressed Mixer itself is the plain
     * class with a doubled tick: see {@code ironworks/tiers/}.)
     */
    public ConcreteMixerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, boolean compressed) {
        super(type, pos, state, compressed, compressed ? LAYOUT.compressed() : LAYOUT);
    }

    @Override
    protected IRecipeTypeInfo recipeTypeInfo() {
        return ConcreteWorks.MIXING;
    }

    /** Dust drifting off the drum while it runs. */
    @Override
    protected void clientTick() {
        if (clientState() != State.RUNNING || level == null || level.random.nextInt(4) != 0)
            return;
        double angle = level.random.nextDouble() * Math.PI * 2;
        level.addParticle(ParticleTypes.CLOUD, worldPosition.getX() + 0.5 + Math.cos(angle) * 0.4,
            worldPosition.getY() + 1.0, worldPosition.getZ() + 0.5 + Math.sin(angle) * 0.4, 0, 0.02, 0);
    }
}
