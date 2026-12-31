package com.more_recipes.even_more_recipes.trolley;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** A Parking Yard: room for {@value #SPACES} trolleys, loaded or empty. */
public class ParkingYardBlockEntity extends TrolleyDepotBlockEntity {

    public static final int SPACES = 32;

    public ParkingYardBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    protected int capacity() {
        return SPACES;
    }

    @Override
    protected boolean takes(ItemStack trolley) {
        return true;
    }

    @Override
    protected boolean autoSends(ItemStack trolley) {
        return false;
    }
}
