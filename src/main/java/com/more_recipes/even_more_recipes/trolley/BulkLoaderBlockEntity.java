package com.more_recipes.even_more_recipes.trolley;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;

/**
 * The Bulk Loader: fills everything that fits in one round and waits for a full trolley. After {@link #PATIENCE} rounds
 * without anything new it lets a partly loaded (or routed) trolley go.
 */
public class BulkLoaderBlockEntity extends LoadingStationBlockEntity {

    /** Idle rounds (of {@link #INTERVAL} ticks) before a part load leaves. */
    public static final int PATIENCE = 60;

    public BulkLoaderBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    protected void work() {
        IItemHandler inventory = inventory();
        if (inventory == null)
            return;
        int stacks = 0;
        while (stacks < 64 && loadOneStack(inventory))
            stacks++;
        if (stacks > 0) {
            idle = 0;
            moved += stacks;
            notifyChange();
        } else {
            idle++;
        }
        boolean leaving = !TrolleyItem.isEmpty(held) || Routes.routed(held);
        if (TrolleyItem.isFull(held) || idle >= PATIENCE && leaving)
            dispatch();
    }
}
