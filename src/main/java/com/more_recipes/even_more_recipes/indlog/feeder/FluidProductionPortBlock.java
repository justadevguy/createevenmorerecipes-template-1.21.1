package com.more_recipes.even_more_recipes.indlog.feeder;

import com.more_recipes.even_more_recipes.indlog.IndLog;
import com.more_recipes.even_more_recipes.network.port.ProductionPortBlock;
import com.simibubi.create.content.logistics.packager.PackagerBlockEntity;

import net.minecraft.world.level.block.entity.BlockEntityType;

/** The Fluid Production Port (see {@link FluidProductionPortBlockEntity}). */
public class FluidProductionPortBlock extends ProductionPortBlock {

    public FluidProductionPortBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntityType<? extends PackagerBlockEntity> getBlockEntityType() {
        return IndLog.FLUID_PRODUCTION_PORT_BE.get();
    }
}
