package com.more_recipes.even_more_recipes.industry.distillation.compressed;

import com.more_recipes.even_more_recipes.industry.distillation.DistillationColumnBlock;

import net.minecraft.world.level.block.entity.BlockEntityType;

/** The Compressed Distillation Column's base block: the plain column's behaviour with its own block entity type. */
public class CompressedDistillationColumnBlock extends DistillationColumnBlock {

    public CompressedDistillationColumnBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntityType<? extends CompressedDistillationColumnBlockEntity> getBlockEntityType() {
        return CompressedDistillation.COLUMN_BE.get();
    }
}
