package com.more_recipes.even_more_recipes.workshop.honey;

import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlock;

import net.minecraft.world.level.block.entity.BlockEntityType;

/** The Honey Extractor (see {@link HoneyExtractorBlockEntity}). */
public class HoneyExtractorBlock extends WorkshopMachineBlock<HoneyExtractorBlockEntity> {

    public HoneyExtractorBlock(Properties properties) {
        super(properties, false);
    }

    @Override
    public Class<HoneyExtractorBlockEntity> getBlockEntityClass() {
        return HoneyExtractorBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends HoneyExtractorBlockEntity> getBlockEntityType() {
        return HoneyExtractors.EXTRACTOR.type().get();
    }
}
