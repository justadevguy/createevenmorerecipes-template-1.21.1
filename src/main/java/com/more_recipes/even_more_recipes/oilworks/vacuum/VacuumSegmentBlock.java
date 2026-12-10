package com.more_recipes.even_more_recipes.oilworks.vacuum;

import com.more_recipes.even_more_recipes.industry.distillation.DistillationSegmentBlock;
import com.more_recipes.even_more_recipes.industry.distillation.DistillationSegmentBlockEntity;

import net.minecraft.world.level.block.entity.BlockEntityType;

/**
 * The Vacuum Segment: a {@link DistillationSegmentBlock} (it joins a tower like any level) whose block entity,
 * {@link VacuumSegmentBlockEntity}, holds the tower under vacuum while a Vacuum Pump beside it runs.
 */
public class VacuumSegmentBlock extends DistillationSegmentBlock {

    public VacuumSegmentBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntityType<? extends DistillationSegmentBlockEntity> getBlockEntityType() {
        return Vacuums.SEGMENT_BE.get();
    }
}
