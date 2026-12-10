package com.more_recipes.even_more_recipes.nature.bed;

import com.more_recipes.even_more_recipes.workshop.machine.MachineLayout;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.simibubi.create.foundation.recipe.IRecipeTypeInfo;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The Mushroom Cellar and the Kelp Tank: a shaft turns a vent fan (cellar) or a water wheel (tank) while the stock grows.
 * Two input slots, nine output slots, and for the tank a 4000 mB water tank. Everything else is the Workshop machine base.
 * Organic: the Verdant Tuning Crystal boosts its chanced outputs (the recipes have none yet).
 */
public class GrowingBedBlockEntity extends WorkshopMachineBlockEntity<BedRecipe> {

    public static final double STRESS_IMPACT = 4;
    public static final MachineLayout CELLAR_LAYOUT = MachineLayout.items(3, 9);
    public static final MachineLayout TANK_LAYOUT = MachineLayout.items(3, 9).withInputTank(4000);

    private final IRecipeTypeInfo recipeType;
    private final boolean tank;

    public GrowingBedBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, boolean compressed,
                                 IRecipeTypeInfo recipeType, boolean tank) {
        super(type, pos, state, compressed, layoutFor(tank, compressed));
        this.recipeType = recipeType;
        this.tank = tank;
    }

    private static MachineLayout layoutFor(boolean tank, boolean compressed) {
        MachineLayout layout = tank ? TANK_LAYOUT : CELLAR_LAYOUT;
        return compressed ? layout.compressed() : layout;
    }

    @Override
    protected boolean organic() {
        return true;
    }

    @Override
    protected IRecipeTypeInfo recipeTypeInfo() {
        return recipeType;
    }

    /** Spores drift up in the cellar, bubbles rise in the tank. */
    @Override
    protected void clientTick() {
        if (clientState() != State.RUNNING || level == null)
            return;
        RandomSource random = level.random;
        if (random.nextInt(compressed ? 3 : 6) != 0)
            return;
        double x = worldPosition.getX() + 0.25 + random.nextDouble() * 0.5;
        double z = worldPosition.getZ() + 0.25 + random.nextDouble() * 0.5;
        level.addParticle(tank ? ParticleTypes.BUBBLE : ParticleTypes.MYCELIUM, x, worldPosition.getY() + 0.7, z, 0, 0.02, 0);
    }
}
