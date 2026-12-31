package com.more_recipes.even_more_recipes.trolley;

import net.minecraft.world.level.block.entity.BlockEntityType;

/**
 * The Fluid Station and the Addressed Fluid Station: a {@link LoadingStationBlock} (same facing and wrench mode toggle) that
 * sits against a fluid tank instead of an inventory and loads or unloads Tanker Trolleys. The addressed one sits in the
 * middle of a line and has a Package Filter on top that holds its address.
 */
public class FluidStationBlock extends LoadingStationBlock {

    private final boolean addressed;

    public FluidStationBlock(Properties properties, boolean addressed) {
        super(properties);
        this.addressed = addressed;
    }

    public boolean addressed() {
        return addressed;
    }

    @Override
    public BlockEntityType<? extends LoadingStationBlockEntity> getBlockEntityType() {
        return Trolleys.FLUID_STATION_BE.get();
    }
}
