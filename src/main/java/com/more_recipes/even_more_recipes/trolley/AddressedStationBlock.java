package com.more_recipes.even_more_recipes.trolley;

import net.minecraft.world.level.block.entity.BlockEntityType;

/**
 * The Addressed Station and the Package Stop: a Loading Station (same facing, Load / Unload wrench toggle) that sits in
 * the middle of a line (trolleys it does not take pass through) and has a Package Filter on top. In Unload mode it takes
 * only the trolleys carrying something addressed to it. The Package Stop handles packages only, for Packagers and Frogports.
 */
public class AddressedStationBlock extends LoadingStationBlock {

    private final boolean packageStop;

    public AddressedStationBlock(Properties properties, boolean packageStop) {
        super(properties);
        this.packageStop = packageStop;
    }

    public boolean packageStop() {
        return packageStop;
    }

    @Override
    public BlockEntityType<? extends LoadingStationBlockEntity> getBlockEntityType() {
        return Trolleys.ADDRESSED_BE.get();
    }
}
