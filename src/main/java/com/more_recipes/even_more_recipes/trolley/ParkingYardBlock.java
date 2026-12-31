package com.more_recipes.even_more_recipes.trolley;

import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The Parking Yard: a big depot that takes loaded and empty trolleys and never sends one by itself. Idle empties are
 * brought here by a Dispatch Controller, which also takes trolleys out again. A redstone pulse sends the first one.
 */
public class ParkingYardBlock extends TrolleyDepotBlock {

    public ParkingYardBlock(Properties properties) {
        super(properties);
    }

    /** It has no Auto mode. */
    @Override
    public InteractionResult onWrenched(BlockState state, UseOnContext context) {
        return InteractionResult.PASS;
    }

    @Override
    public BlockEntityType<? extends TrolleyDepotBlockEntity> getBlockEntityType() {
        return Trolleys.YARD_PARK_BE.get();
    }
}
