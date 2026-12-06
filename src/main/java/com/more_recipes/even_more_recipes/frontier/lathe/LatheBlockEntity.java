package com.more_recipes.even_more_recipes.frontier.lathe;

import com.more_recipes.even_more_recipes.workshop.machine.MachineLayout;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.simibubi.create.foundation.recipe.IRecipeTypeInfo;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The Brass Lathe: turns wood on a spinning chuck into sticks, bowls, ladders, fences and the like. One input slot and a
 * nine-slot output buffer (arms, funnels and belts feed and empty it); everything else is the Workshop machine base.
 * There is no Compressed version.
 */
public class LatheBlockEntity extends WorkshopMachineBlockEntity<TurningRecipe> {

    /** Stress per RPM. */
    public static final double STRESS_IMPACT = 4;
    public static final MachineLayout LAYOUT = MachineLayout.items(1, 9);

    public LatheBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, false, LAYOUT);
    }

    @Override
    protected IRecipeTypeInfo recipeTypeInfo() {
        return Lathes.TURNING;
    }

    /** Wood shavings fly off the chuck while it turns. */
    @Override
    protected void clientTick() {
        if (clientState() != State.RUNNING || level == null)
            return;
        RandomSource random = level.random;
        if (random.nextInt(6) != 0)
            return;
        double x = worldPosition.getX() + 0.3 + random.nextDouble() * 0.4;
        double z = worldPosition.getZ() + 0.3 + random.nextDouble() * 0.4;
        level.addParticle(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.OAK_PLANKS.defaultBlockState()),
            x, worldPosition.getY() + 0.9, z, (random.nextDouble() - 0.5) * 0.1, 0.08, (random.nextDouble() - 0.5) * 0.1);
    }
}
