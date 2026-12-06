package com.more_recipes.even_more_recipes.industry.distillation.condenser;

import com.more_recipes.even_more_recipes.industry.distillation.DistillationSegmentBlock;
import com.more_recipes.even_more_recipes.industry.distillation.DistillationSegmentBlockEntity;

import net.minecraft.world.level.block.entity.BlockEntityType;

/**
 * The Condenser Segment: a {@link DistillationSegmentBlock} (it joins a tower like any level) with its own block
 * entity, {@link DistillationCondenserBlockEntity}, that speeds the whole tower up on Coolant.
 */
public class DistillationCondenserBlock extends DistillationSegmentBlock {

    public DistillationCondenserBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntityType<? extends DistillationSegmentBlockEntity> getBlockEntityType() {
        return Condensers.CONDENSER_BE.get();
    }
}
