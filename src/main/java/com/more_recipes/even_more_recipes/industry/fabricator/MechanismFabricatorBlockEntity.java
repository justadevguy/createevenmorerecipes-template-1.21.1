package com.more_recipes.even_more_recipes.industry.fabricator;

import com.more_recipes.even_more_recipes.workshop.machine.MachineLayout;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.simibubi.create.foundation.recipe.IRecipeTypeInfo;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The Mechanism Fabricator: builds a mechanism from its parts in one step. Nine input slots (only items some recipe
 * uses), one 4000 mB input tank (only fluids a recipe uses) and a 9 slot output buffer. Recipes ({@code fabricating})
 * keep the sequenced assembly's base item, so the mechanism ladder can't be skipped, and ask for about half the
 * deployed parts and half the filled fluid, plus a gear and (for the top two tiers) a Blazesteel Rod.
 * <p>
 * It sits on the Workshop machine base. Progress per tick is |RPM| / 64, so {@code processing_time} is in ticks at
 * 64 RPM (200 when a recipe gives none).
 */
public class MechanismFabricatorBlockEntity extends WorkshopMachineBlockEntity<FabricatingRecipe> {

    /** Stress per RPM. */
    public static final double STRESS_IMPACT = 16;
    public static final MachineLayout LAYOUT = MachineLayout.items(9, 9).withInputTank(4000);
    /** {@code processing_time} is in ticks at this speed. */
    public static final float FABRICATOR_RPM = 64;
    private static final int DEFAULT_TIME = 200;

    public MechanismFabricatorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, false, LAYOUT);
    }

    @Override
    protected IRecipeTypeInfo recipeTypeInfo() {
        return Fabricators.FABRICATING;
    }

    /** |RPM| / 64. */
    @Override
    protected float speedMultiplier() {
        return REFERENCE_RPM / FABRICATOR_RPM;
    }

    @Override
    protected int processingTime(FabricatingRecipe recipe) {
        int time = recipe.getProcessingDuration();
        return time > 0 ? time : DEFAULT_TIME;
    }

    @Override
    protected void onRunsCompleted(FabricatingRecipe recipe, int runs) {
        if (level != null)
            level.playSound(null, worldPosition, SoundEvents.ANVIL_USE, SoundSource.BLOCKS, 0.3f,
                1.4f + level.random.nextFloat() * 0.2f);
    }

    /** Welding sparks and a puff of smoke from the work area while it runs. */
    @Override
    protected void clientTick() {
        if (clientState() != State.RUNNING || level == null)
            return;
        RandomSource random = level.random;
        if (random.nextInt(2) != 0)
            return;
        double angle = random.nextDouble() * Math.PI * 2;
        double x = worldPosition.getX() + 0.5 + Math.cos(angle) * 0.25;
        double z = worldPosition.getZ() + 0.5 + Math.sin(angle) * 0.25;
        double y = worldPosition.getY() + 0.7 + random.nextDouble() * 0.2;
        level.addParticle(ParticleTypes.ELECTRIC_SPARK, x, y, z, Math.cos(angle) * 0.08, 0.05, Math.sin(angle) * 0.08);
        if (random.nextInt(5) == 0)
            level.addParticle(ParticleTypes.SMOKE, x, y + 0.2, z, 0, 0.03, 0);
    }
}
