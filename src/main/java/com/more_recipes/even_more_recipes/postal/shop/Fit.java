package com.more_recipes.even_more_recipes.postal.shop;

import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;

/** Small helpers for counting and fitting stacks in a plain {@link Container} (shop stock, earnings, till). */
final class Fit {

    /** How many items of {@code like} the container holds (same item and components). */
    static int count(Container container, ItemStack like) {
        if (like.isEmpty())
            return 0;
        int total = 0;
        for (int i = 0; i < container.getContainerSize(); i++) {
            ItemStack stack = container.getItem(i);
            if (ItemStack.isSameItemSameComponents(stack, like))
                total += stack.getCount();
        }
        return total;
    }

    /** How many more items of {@code like} the container could take. */
    static int room(Container container, ItemStack like) {
        if (like.isEmpty())
            return 0;
        int max = Math.min(like.getMaxStackSize(), container.getMaxStackSize());
        int room = 0;
        for (int i = 0; i < container.getContainerSize(); i++) {
            ItemStack stack = container.getItem(i);
            if (stack.isEmpty())
                room += max;
            else if (ItemStack.isSameItemSameComponents(stack, like))
                room += Math.max(0, max - stack.getCount());
        }
        return room;
    }

    /** Removes {@code amount} items of {@code like}; the caller checked {@link #count} first. */
    static void take(Container container, ItemStack like, int amount) {
        for (int i = 0; i < container.getContainerSize() && amount > 0; i++) {
            ItemStack stack = container.getItem(i);
            if (!ItemStack.isSameItemSameComponents(stack, like))
                continue;
            int moved = Math.min(amount, stack.getCount());
            stack.shrink(moved);
            amount -= moved;
            container.setItem(i, stack.isEmpty() ? ItemStack.EMPTY : stack);
        }
    }

    private Fit() {}
}
