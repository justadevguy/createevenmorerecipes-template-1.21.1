package com.more_recipes.even_more_recipes.network.port;

import java.util.function.Predicate;

import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;

/**
 * A view of a machine's inventory that shows and gives up only the port recipe's outputs and accepts nothing.
 * The packager code packs (and advertises, with a Stock Link) whatever its target inventory shows, so this keeps
 * a machine's inputs out of the packages it sends.
 */
public record OutputOnlyHandler(IItemHandler machine, Predicate<ItemStack> isOutput) implements IItemHandler {

    @Override
    public int getSlots() {
        return machine.getSlots();
    }

    @Override
    public ItemStack getStackInSlot(int slot) {
        ItemStack stack = machine.getStackInSlot(slot);
        return isOutput.test(stack) ? stack : ItemStack.EMPTY;
    }

    @Override
    public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
        return stack;
    }

    @Override
    public ItemStack extractItem(int slot, int amount, boolean simulate) {
        ItemStack preview = machine.extractItem(slot, amount, true);
        if (preview.isEmpty() || !isOutput.test(preview))
            return ItemStack.EMPTY;
        return simulate ? preview : machine.extractItem(slot, amount, false);
    }

    @Override
    public int getSlotLimit(int slot) {
        return machine.getSlotLimit(slot);
    }

    @Override
    public boolean isItemValid(int slot, ItemStack stack) {
        return false;
    }
}
