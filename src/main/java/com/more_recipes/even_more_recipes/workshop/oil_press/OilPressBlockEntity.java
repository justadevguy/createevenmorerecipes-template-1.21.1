package com.more_recipes.even_more_recipes.workshop.oil_press;

import com.more_recipes.even_more_recipes.workshop.machine.MachineLayout;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.simibubi.create.foundation.recipe.IRecipeTypeInfo;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The Seed Oil Press: presses seeds (and kelp, sunflowers...) into Plant Oil. One input slot, an output buffer for
 * byproducts and one output tank that pipes drain from any side but the bottom. Everything else is the Workshop
 * machine base.
 */
public class OilPressBlockEntity extends WorkshopMachineBlockEntity<OilPressingRecipe> {

    /** Stress per RPM; the Compressed press has 8x. */
    public static final double STRESS_IMPACT = 4;
    public static final MachineLayout LAYOUT = MachineLayout.items(1, 9).withOutputTanks(1, 4000);
    /** 32000 mB tank, 18 output slots, up to 16 runs per cycle (and, from the flag, 2x speed). */
    public static final MachineLayout COMPRESSED_LAYOUT = LAYOUT.compressed();

    public OilPressBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, boolean compressed) {
        super(type, pos, state, compressed, compressed ? COMPRESSED_LAYOUT : LAYOUT);
    }

    /** Organic: the Verdant Tuning Crystal boosts its chanced outputs. */
    @Override
    protected boolean organic() {
        return true;
    }

    @Override
    protected IRecipeTypeInfo recipeTypeInfo() {
        return OilPresses.OIL_PRESSING;
    }

    /** Golden drips down the vat while it presses. */
    @Override
    protected void clientTick() {
        if (clientState() != State.RUNNING || level == null)
            return;
        RandomSource random = level.random;
        if (random.nextInt(compressed ? 4 : 8) != 0)
            return;
        double angle = random.nextDouble() * Math.PI * 2;
        double x = worldPosition.getX() + 0.5 + Math.cos(angle) * 0.4;
        double z = worldPosition.getZ() + 0.5 + Math.sin(angle) * 0.4;
        level.addParticle(ParticleTypes.FALLING_HONEY, x, worldPosition.getY() + 0.62, z, 0, 0, 0);
    }
}
