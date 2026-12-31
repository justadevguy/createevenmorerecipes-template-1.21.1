package com.more_recipes.even_more_recipes.trolley;

import net.minecraft.world.level.block.entity.BlockEntityType;

/** The Trolley Hangar: a Trolley Depot for {@value TrolleyHangarBlockEntity#HANGAR} trolleys that sends faster in Auto mode. */
public class TrolleyHangarBlock extends TrolleyDepotBlock {

    public TrolleyHangarBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntityType<? extends TrolleyDepotBlockEntity> getBlockEntityType() {
        return Trolleys.HANGAR_BE.get();
    }
}
