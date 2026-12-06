package com.more_recipes.even_more_recipes.industry.distillation.compressed;

import com.more_recipes.even_more_recipes.compressed_kinetics.CompressedMachine;
import com.more_recipes.even_more_recipes.industry.distillation.DistillationColumnBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The base of a compressed tower: a {@link DistillationColumnBlockEntity} with a {@value #CAPACITY} mB input tank,
 * {@value CompressedMachine#SPEED_MULTIPLIER}x the base speed and up to {@value #RUNS_PER_CYCLE} runs per cycle. Its
 * tower counts only levels that fit a compressed base (Compressed Segments, and any level that fits either tower).
 */
public class CompressedDistillationColumnBlockEntity extends DistillationColumnBlockEntity implements CompressedMachine {

    public static final int CAPACITY = 32000;
    public static final int RUNS_PER_CYCLE = 16;

    public CompressedDistillationColumnBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, CAPACITY);
    }

    @Override
    protected int maxRunsPerCycle() {
        return RUNS_PER_CYCLE;
    }

    @Override
    protected float baseSpeed() {
        return CompressedMachine.SPEED_MULTIPLIER;
    }

    @Override
    public boolean isCompressed() {
        return true;
    }
}
