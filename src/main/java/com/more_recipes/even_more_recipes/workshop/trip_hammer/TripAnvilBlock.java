package com.more_recipes.even_more_recipes.workshop.trip_hammer;

import com.simibubi.create.content.logistics.depot.DepotBlock;
import com.simibubi.create.content.logistics.depot.DepotBlockEntity;

import net.minecraft.world.level.block.entity.BlockEntityType;

/**
 * The Trip Anvil on its own: Create's Depot (same block entity class and {@code DepotBehaviour}, so hands, funnels,
 * chutes, belts and Mechanical Arms use it like a Depot) under its own block entity type. A Trip Hammer two blocks
 * above works whatever it holds; a plain Depot (or vanilla anvil) under a Trip Hammer does nothing.
 */
public class TripAnvilBlock extends DepotBlock {

    public TripAnvilBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntityType<? extends DepotBlockEntity> getBlockEntityType() {
        return TripHammers.TRIP_ANVIL_BE.get();
    }
}
