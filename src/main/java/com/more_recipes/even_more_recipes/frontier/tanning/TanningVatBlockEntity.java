package com.more_recipes.even_more_recipes.frontier.tanning;

import com.more_recipes.even_more_recipes.workshop.machine.MachineLayout;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.simibubi.create.foundation.recipe.IRecipeTypeInfo;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The Tanning Vat: a paddle stirs hides and Rotten Flesh in Tannin until they are leather. Three input slots, a 4000 mB
 * input tank that takes only fluids a recipe uses (Tannin), a 9 slot output buffer. Everything else is the Workshop
 * machine base.
 */
public class TanningVatBlockEntity extends WorkshopMachineBlockEntity<TanningRecipe> {

    /** Stress per RPM. */
    public static final double STRESS_IMPACT = 4;
    public static final MachineLayout LAYOUT = MachineLayout.items(3, 9).withInputTank(4000);

    public TanningVatBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, false, LAYOUT);
    }

    /** Organic: the Verdant Tuning Crystal boosts its chanced outputs. */
    @Override
    protected boolean organic() {
        return true;
    }

    @Override
    protected IRecipeTypeInfo recipeTypeInfo() {
        return Tanning.TANNING;
    }

    /** Brown bubbles pop on the surface while it stirs. */
    @Override
    protected void clientTick() {
        if (clientState() != State.RUNNING || level == null)
            return;
        RandomSource random = level.random;
        if (random.nextInt(6) != 0)
            return;
        double x = worldPosition.getX() + 0.25 + random.nextDouble() * 0.5;
        double z = worldPosition.getZ() + 0.25 + random.nextDouble() * 0.5;
        level.addParticle(ParticleTypes.BUBBLE_POP, x, worldPosition.getY() + 0.7, z, 0, 0.01, 0);
    }
}
