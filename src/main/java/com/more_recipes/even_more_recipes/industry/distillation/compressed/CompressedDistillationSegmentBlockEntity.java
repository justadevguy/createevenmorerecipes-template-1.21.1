package com.more_recipes.even_more_recipes.industry.distillation.compressed;

import com.more_recipes.even_more_recipes.industry.distillation.DistillationSegmentBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** One level of a compressed tower: a {@value #CAPACITY} mB output tank, and it fits only a compressed base. */
public class CompressedDistillationSegmentBlockEntity extends DistillationSegmentBlockEntity {

    public static final int CAPACITY = 32000;

    public CompressedDistillationSegmentBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, CAPACITY);
    }

    @Override
    public boolean fitsTower(boolean compressedBase) {
        return compressedBase;
    }
}
