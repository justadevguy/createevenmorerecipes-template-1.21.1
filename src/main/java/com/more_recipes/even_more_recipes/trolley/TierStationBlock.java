package com.more_recipes.even_more_recipes.trolley;

import net.minecraft.world.level.block.entity.BlockEntityType;

/** The Bronze, Steel and Titanium Loading Stations: a {@link LoadingStationBlock} that works faster ({@link StationTier}). */
public class TierStationBlock extends LoadingStationBlock {

    private final StationTier tier;

    public TierStationBlock(Properties properties, StationTier tier) {
        super(properties);
        this.tier = tier;
    }

    public StationTier tier() {
        return tier;
    }

    @Override
    public BlockEntityType<? extends LoadingStationBlockEntity> getBlockEntityType() {
        return Trolleys.TIER_STATION_BE.get();
    }
}
