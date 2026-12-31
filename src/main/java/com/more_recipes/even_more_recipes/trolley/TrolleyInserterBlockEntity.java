package com.more_recipes.even_more_recipes.trolley;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;

/**
 * The Trolley Inserter: puts trolley items on the rail. It takes one from the inventory it faces, or one pushed into it
 * (funnels, belts, hoppers), and sends it off. Trolleys on the line pass through.
 */
public class TrolleyInserterBlockEntity extends LoadingStationBlockEntity {

    private int pull = INTERVAL;

    private final IItemHandler handler = new IItemHandler() {
        @Override
        public int getSlots() {
            return 1;
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            return held;
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            if (!held.isEmpty() || !(stack.getItem() instanceof TrolleyItem))
                return stack;
            if (!simulate)
                take(stack.copyWithCount(1));
            return stack.copyWithCount(stack.getCount() - 1);
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return ItemStack.EMPTY;
        }

        @Override
        public int getSlotLimit(int slot) {
            return 1;
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return stack.getItem() instanceof TrolleyItem;
        }
    };

    public TrolleyInserterBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public IItemHandler itemHandler() {
        return handler;
    }

    private void take(ItemStack trolley) {
        held = trolley;
        moved++;
        notifyChange();
    }

    @Override
    protected boolean passThrough() {
        return true;
    }

    @Override
    protected boolean cargoConditions() {
        return false;
    }

    @Override
    protected int acceptedCount(ItemStack stack) {
        return 0;
    }

    @Override
    protected void work() {
        dispatch();
    }

    @Override
    protected void serverTick() {
        super.serverTick();
        if (!held.isEmpty() || --pull > 0)
            return;
        pull = INTERVAL;
        IItemHandler inventory = inventory();
        if (inventory == null || level.hasNeighborSignal(worldPosition))
            return;
        for (int slot = 0; slot < inventory.getSlots(); slot++)
            if (inventory.extractItem(slot, 1, true).getItem() instanceof TrolleyItem) {
                ItemStack trolley = inventory.extractItem(slot, 1, false);
                if (!trolley.isEmpty())
                    take(trolley);
                return;
            }
    }
}
