package com.more_recipes.even_more_recipes.trolley;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/**
 * The Trolley Ejector: takes an arriving trolley off the rail, cargo and all, into the inventory it faces; a funnel or
 * belt can also pull it out. It takes unaddressed trolleys and those whose route stops here.
 */
public class TrolleyEjectorBlockEntity extends LoadingStationBlockEntity {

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
            return stack;
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            if (amount <= 0 || held.isEmpty())
                return ItemStack.EMPTY;
            ItemStack out = held.copy();
            if (!simulate)
                gone();
            return out;
        }

        @Override
        public int getSlotLimit(int slot) {
            return 1;
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return false;
        }
    };

    public TrolleyEjectorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public IItemHandler itemHandler() {
        return handler;
    }

    private void gone() {
        held = ItemStack.EMPTY;
        moved++;
        notifyChange();
    }

    /** It waits with its trolley until something takes it out. */
    @Override
    protected boolean returnsWhenIdle() {
        return false;
    }

    @Override
    protected boolean cargoConditions() {
        return false;
    }

    @Override
    protected int acceptedCount(ItemStack stack) {
        if (!(stack.getItem() instanceof TrolleyItem) || holdsTrolley() || isReserved())
            return 0;
        int route = routeCheck(stack);
        if (route < 0 || route == 0 && !TrolleyItem.address(stack).isEmpty())
            return 0;
        IItemHandler inventory = inventory();
        return inventory == null || ItemHandlerHelper.insertItem(inventory, stack.copyWithCount(1), true).isEmpty() ? 1 : 0;
    }

    @Override
    protected void work() {
        IItemHandler inventory = inventory();
        if (inventory != null && ItemHandlerHelper.insertItem(inventory, held.copy(), false).isEmpty())
            gone();
    }
}
