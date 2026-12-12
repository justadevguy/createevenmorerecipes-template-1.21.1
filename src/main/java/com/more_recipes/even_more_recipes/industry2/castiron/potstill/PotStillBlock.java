package com.more_recipes.even_more_recipes.industry2.castiron.potstill;

import com.more_recipes.even_more_recipes.industry.distillation.DistillationColumnBlock;

import net.minecraft.world.level.block.entity.BlockEntityType;

/** The Pot Still's base block: the Distillation Column's behaviour with its own block entity type. */
public class PotStillBlock extends DistillationColumnBlock {

    public PotStillBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntityType<? extends PotStillBlockEntity> getBlockEntityType() {
        return PotStills.POT_STILL_BE.get();
    }
}
