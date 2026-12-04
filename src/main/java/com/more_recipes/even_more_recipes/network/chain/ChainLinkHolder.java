package com.more_recipes.even_more_recipes.network.chain;

import java.util.Set;

import com.simibubi.create.content.kinetics.chainConveyor.ChainConveyorRoutingTable;

import net.minecraft.core.BlockPos;

/**
 * Implemented on Create's ChainConveyorBlockEntity by ChainConveyorBlockEntityMixin: which of the conveyor's links
 * are Reinforced Chain (keyed like Create's {@code connections}), and the routing table for Cargo Crates, which only
 * spreads across reinforced links.
 */
public interface ChainLinkHolder {

    Set<BlockPos> createevenmorerecipes$reinforced();

    ChainConveyorRoutingTable createevenmorerecipes$heavyTable();
}
