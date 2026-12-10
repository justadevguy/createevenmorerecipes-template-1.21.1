package com.more_recipes.even_more_recipes.frontier.tanning;

import com.more_recipes.even_more_recipes.maintenance.CuttingMachine;
import com.more_recipes.even_more_recipes.workshop.machine.MachineLayout;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.simibubi.create.foundation.recipe.IRecipeTypeInfo;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The Debarker: a spinning cutter head strips the bark off a log. One input slot, a 9 slot output buffer (the stripped
 * log and its Bark). Everything else is the Workshop machine base.
 */
public class DebarkerBlockEntity extends WorkshopMachineBlockEntity<DebarkingRecipe> implements CuttingMachine {

    /** Stress per RPM. */
    public static final double STRESS_IMPACT = 4;
    public static final MachineLayout LAYOUT = MachineLayout.items(1, 9);

    public DebarkerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, false, LAYOUT);
    }

    /** Organic: the Verdant Tuning Crystal boosts its chanced outputs. */
    @Override
    protected boolean organic() {
        return true;
    }

    @Override
    protected IRecipeTypeInfo recipeTypeInfo() {
        return Tanning.DEBARKING;
    }

    /** Wood chips fly off the cutter head while it works. */
    @Override
    protected void clientTick() {
        if (clientState() != State.RUNNING || level == null)
            return;
        RandomSource random = level.random;
        if (random.nextInt(4) != 0)
            return;
        double angle = random.nextDouble() * Math.PI * 2;
        double x = worldPosition.getX() + 0.5 + Math.cos(angle) * 0.3;
        double z = worldPosition.getZ() + 0.5 + Math.sin(angle) * 0.3;
        level.addParticle(new ItemParticleOption(ParticleTypes.ITEM, new ItemStack(Tanning.BARK.get())), x,
            worldPosition.getY() + 0.7, z, Math.cos(angle) * 0.05, 0.04, Math.sin(angle) * 0.05);
    }
}
