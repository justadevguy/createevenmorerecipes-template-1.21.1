package com.more_recipes.even_more_recipes.trolley;

import net.minecraft.world.level.block.entity.BlockEntityType;

/**
 * The Filtered Station: a Loading Station (same facing, Load / Unload wrench toggle) with an item filter on top. It loads
 * and unloads only the items the filter accepts (an empty filter accepts everything) and, like an Addressed Station, sits
 * in the middle of a line: a trolley it does not take passes through.
 */
public class FilteredStationBlock extends LoadingStationBlock {

    public FilteredStationBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntityType<? extends LoadingStationBlockEntity> getBlockEntityType() {
        return Trolleys.FILTERED_BE.get();
    }
}
