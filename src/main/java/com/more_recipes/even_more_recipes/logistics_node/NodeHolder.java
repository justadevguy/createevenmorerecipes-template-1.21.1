package com.more_recipes.even_more_recipes.logistics_node;

import java.util.Map;

import net.minecraft.core.BlockPos;

/**
 * Implemented on Create's ChainConveyorBlockEntity by ChainConveyorBlockEntityMixin: the Logistics Nodes on this
 * conveyor's links, keyed like Create's {@code connections} (offset to the other conveyor).
 */
public interface NodeHolder {

    Map<BlockPos, AddressFilter> createevenmorerecipes$nodes();

    /** Last seen open/closed state of each Switch Node's link (runtime only; see LogisticsNodes#tickSwitches). */
    Map<BlockPos, Boolean> createevenmorerecipes$switchStates();
}
