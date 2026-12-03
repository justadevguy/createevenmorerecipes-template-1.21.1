package com.more_recipes.even_more_recipes.compressed_kinetics.mixer;

import com.more_recipes.even_more_recipes.compressed_kinetics.BasinBatches;
import com.more_recipes.even_more_recipes.compressed_kinetics.CompressedMachine;
import com.simibubi.create.content.kinetics.mixer.MechanicalMixerBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Create's mixer: mixes {@value #SPEED_MULTIPLIER}x faster and applies up to {@value BasinBatches#BATCHES} batches of
 * the recipe per mix.
 */
public class CompressedMixerBlockEntity extends MechanicalMixerBlockEntity implements CompressedMachine {

    public static final int SPEED_MULTIPLIER = 2;

    public CompressedMixerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public boolean isCompressed() {
        return true;
    }

    @Override
    public void tick() {
        super.tick();
        // While the whisk is down, Create counts processingTicks down by one per tick and mixes when it reaches 0.
        // Count down faster, but leave at least 1 so Create's own tick still does the mixing.
        if (running && runningTicks == 20 && processingTicks > 1)
            processingTicks = Math.max(1, processingTicks - (SPEED_MULTIPLIER - 1));
    }

    @Override
    protected void applyBasinRecipe() {
        super.applyBasinRecipe();
        for (int i = 1; i < BasinBatches.BATCHES && matchBasinRecipe(currentRecipe); i++)
            super.applyBasinRecipe();
    }
}
