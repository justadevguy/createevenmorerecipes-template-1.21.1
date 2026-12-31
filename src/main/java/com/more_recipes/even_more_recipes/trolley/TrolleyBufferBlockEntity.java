package com.more_recipes.even_more_recipes.trolley;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** A Trolley Buffer: a {@link TrolleyDepotBlockEntity} with room for {@value #BUFFER} trolleys that takes and sends loaded ones as well. */
public class TrolleyBufferBlockEntity extends TrolleyDepotBlockEntity {

    public static final int BUFFER = 4;

    public TrolleyBufferBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    protected int capacity() {
        return BUFFER;
    }

    @Override
    protected boolean takes(ItemStack trolley) {
        return true;
    }

    @Override
    protected boolean autoSends(ItemStack trolley) {
        return true;
    }
}
