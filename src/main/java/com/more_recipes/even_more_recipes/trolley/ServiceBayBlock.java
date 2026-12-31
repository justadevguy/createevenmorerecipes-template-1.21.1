package com.more_recipes.even_more_recipes.trolley;

import net.minecraft.world.level.block.entity.BlockEntityType;

/**
 * The Service Bay: a station in the middle of a line against an inventory of Maintenance Kits (same facing and wrench
 * toggle as the Loading Station). It takes in a worn trolley, uses one kit and sends it on. In the Load state it services
 * trolleys that are due (slowing down), in the Unload state also half way there.
 */
public class ServiceBayBlock extends LoadingStationBlock {

    public ServiceBayBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntityType<? extends LoadingStationBlockEntity> getBlockEntityType() {
        return Trolleys.SERVICE_BAY_BE.get();
    }
}
