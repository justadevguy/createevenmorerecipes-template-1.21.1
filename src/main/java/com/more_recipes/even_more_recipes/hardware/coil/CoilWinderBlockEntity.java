package com.more_recipes.even_more_recipes.hardware.coil;

import com.more_recipes.even_more_recipes.workshop.machine.MachineLayout;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.simibubi.create.foundation.recipe.IRecipeTypeInfo;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The Coil Winder: winds wire and springs out of ingots, rods and wire at a better yield than hand crafting. A
 * Workshop-base machine turned by a shaft from below. Material goes in the {@value CoilWinders#INPUT_SLOTS} input slots (a
 * repeated ingredient entry is a count), products come out of the {@value CoilWinders#OUTPUT_SLOTS} output slots. No
 * tank, no filter. The block entity type and the layout are passed in, so the Compressed, Parallel and Routed Coil
 * Winders share this class.
 */
public class CoilWinderBlockEntity extends WorkshopMachineBlockEntity<CoilingRecipe> {

    public CoilWinderBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, boolean compressed) {
        this(type, pos, state, compressed, compressed ? CoilWinders.COMPRESSED_LAYOUT : CoilWinders.LAYOUT);
    }

    public CoilWinderBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, boolean compressed,
                                 MachineLayout layout) {
        super(type, pos, state, compressed, layout);
    }

    @Override
    protected IRecipeTypeInfo recipeTypeInfo() {
        return CoilWinders.COILING;
    }

    @Override
    protected void onRunsCompleted(CoilingRecipe recipe, int runs) {
        if (level != null)
            level.playSound(null, worldPosition, SoundEvents.CHAIN_PLACE, SoundSource.BLOCKS, 0.4f,
                1.1f + level.random.nextFloat() * 0.3f);
    }

    /** A few glints of wire while it winds. */
    @Override
    protected void clientTick() {
        if (clientState() != State.RUNNING || level == null || level.random.nextInt(6) != 0)
            return;
        double angle = level.random.nextDouble() * Math.PI * 2;
        level.addParticle(ParticleTypes.WAX_OFF, worldPosition.getX() + 0.5 + Math.cos(angle) * 0.35,
            worldPosition.getY() + 0.6, worldPosition.getZ() + 0.5 + Math.sin(angle) * 0.35, 0, 0.02, 0);
    }
}
