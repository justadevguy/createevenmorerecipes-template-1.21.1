package com.more_recipes.even_more_recipes.trolley;

import net.minecraft.world.level.block.entity.BlockEntityType;

/** The Fluid Dock: a {@link FluidStationBlock} that moves a Tanker Trolley's whole tank almost at once. */
public class FluidDockBlock extends FluidStationBlock {

    public FluidDockBlock(Properties properties) {
        super(properties, false);
    }

    @Override
    public BlockEntityType<? extends LoadingStationBlockEntity> getBlockEntityType() {
        return Trolleys.FLUID_DOCK_BE.get();
    }
}
