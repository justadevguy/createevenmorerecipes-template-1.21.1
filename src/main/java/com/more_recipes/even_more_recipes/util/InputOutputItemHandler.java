package com.more_recipes.even_more_recipes.util;

import java.util.function.Predicate;

import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;

/**
 * The outside item view of a machine with input slots and an output buffer: slots [0, n) are the inputs (insert only;
 * an item no recipe uses, left over after a reload, may be taken back out), the rest are the outputs (extract only).
 */
public record InputOutputItemHandler(IItemHandler input, IItemHandler output, Predicate<ItemStack> isRecipeItem)
        implements IItemHandler {

    @Override
    public int getSlots() {
        return input.getSlots() + output.getSlots();
    }

    @Override
    public ItemStack getStackInSlot(int slot) {
        int inputs = input.getSlots();
        return slot < inputs ? input.getStackInSlot(slot) : output.getStackInSlot(slot - inputs);
    }

    @Override
    public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
        return slot < input.getSlots() ? input.insertItem(slot, stack, simulate) : stack;
    }

    @Override
    public ItemStack extractItem(int slot, int amount, boolean simulate) {
        int inputs = input.getSlots();
        if (slot >= inputs)
            return output.extractItem(slot - inputs, amount, simulate);
        return isRecipeItem.test(input.getStackInSlot(slot)) ? ItemStack.EMPTY : input.extractItem(slot, amount, simulate);
    }

    @Override
    public int getSlotLimit(int slot) {
        int inputs = input.getSlots();
        return slot < inputs ? input.getSlotLimit(slot) : output.getSlotLimit(slot - inputs);
    }

    @Override
    public boolean isItemValid(int slot, ItemStack stack) {
        return slot < input.getSlots() && input.isItemValid(slot, stack);
    }
}
