package com.more_recipes.even_more_recipes.compressed_kinetics.press;

import com.more_recipes.even_more_recipes.compressed_kinetics.BasinBatches;
import com.more_recipes.even_more_recipes.compressed_kinetics.CompressedMachine;
import com.simibubi.create.content.kinetics.press.MechanicalPressBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Create's press, {@value #SPEED_MULTIPLIER}x faster. Each stroke presses a whole stack on a belt, depot or the
 * ground (Create's "bulk pressing", always on here), and compacts up to {@value BasinBatches#BATCHES} batches in a basin.
 */
public class CompressedPressBlockEntity extends MechanicalPressBlockEntity implements CompressedMachine {

    public static final int SPEED_MULTIPLIER = 2;

    public CompressedPressBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public boolean isCompressed() {
        return true;
    }

    /** PressingBehaviour turns this into the head's speed (it also sets the sound pitch). */
    @Override
    public float getKineticSpeed() {
        return super.getKineticSpeed() * SPEED_MULTIPLIER;
    }

    @Override
    public boolean canProcessInBulk() {
        return true;
    }

    @Override
    protected void applyBasinRecipe() {
        super.applyBasinRecipe();
        for (int i = 1; i < BasinBatches.BATCHES && matchBasinRecipe(currentRecipe); i++)
            super.applyBasinRecipe();
    }
}
