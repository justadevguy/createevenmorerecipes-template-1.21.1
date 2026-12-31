package com.more_recipes.even_more_recipes.supply.contracts;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** A Delivery Dock holding three clipboards. */
public class CompressedDockBlockEntity extends DeliveryDockBlockEntity {
    public static final int SLOTS = 3;

    public CompressedDockBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, SLOTS, false);
    }
}
