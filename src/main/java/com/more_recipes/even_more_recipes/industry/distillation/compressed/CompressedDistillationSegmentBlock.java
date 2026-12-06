package com.more_recipes.even_more_recipes.industry.distillation.compressed;

import com.more_recipes.even_more_recipes.industry.distillation.DistillationSegmentBlock;

import net.minecraft.world.level.block.entity.BlockEntityType;

/** A level of a compressed tower: the plain segment's shape joining and behaviour with its own block entity type. */
public class CompressedDistillationSegmentBlock extends DistillationSegmentBlock {

    public CompressedDistillationSegmentBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntityType<? extends CompressedDistillationSegmentBlockEntity> getBlockEntityType() {
        return CompressedDistillation.SEGMENT_BE.get();
    }
}
