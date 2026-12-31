package com.more_recipes.even_more_recipes.trolley;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The Overflow Warehouse: an Unload station of last resort. It takes any loaded trolley, whatever its address, that no
 * other station wants, and unloads everything.
 */
public class OverflowWarehouseBlockEntity extends LoadingStationBlockEntity {

    public OverflowWarehouseBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    protected boolean passThrough() {
        return true;
    }

    @Override
    protected boolean isFallback() {
        return true;
    }

    @Override
    protected boolean addressAccepted(ItemStack trolley) {
        return true;
    }
}
