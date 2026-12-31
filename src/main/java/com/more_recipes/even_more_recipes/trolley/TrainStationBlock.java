package com.more_recipes.even_more_recipes.trolley;

import net.minecraft.world.level.block.entity.BlockEntityType;

/** The Train Station: a {@link LoadingStationBlock} that takes Tractor Trolleys and works every car of the train. */
public class TrainStationBlock extends LoadingStationBlock {

    public TrainStationBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntityType<? extends LoadingStationBlockEntity> getBlockEntityType() {
        return Trolleys.TRAIN_STATION_BE.get();
    }
}
