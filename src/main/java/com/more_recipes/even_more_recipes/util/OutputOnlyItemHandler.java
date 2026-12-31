package com.more_recipes.even_more_recipes.util;

import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;

/** The outside item view of an output buffer: items can be taken out, never put in. */
public record OutputOnlyItemHandler(IItemHandler output) implements IItemHandler {

    @Override
    public int getSlots() {
        return output.getSlots();
    }

    @Override
    public ItemStack getStackInSlot(int slot) {
        return output.getStackInSlot(slot);
    }

    @Override
    public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
        return stack;
    }

    @Override
    public ItemStack extractItem(int slot, int amount, boolean simulate) {
        return output.extractItem(slot, amount, simulate);
    }

    @Override
    public int getSlotLimit(int slot) {
        return output.getSlotLimit(slot);
    }

    @Override
    public boolean isItemValid(int slot, ItemStack stack) {
        return false;
    }
}
