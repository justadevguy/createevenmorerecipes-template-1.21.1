package com.more_recipes.even_more_recipes.util;

import java.util.List;

import net.minecraft.world.item.ItemStack;

public final class ItemStackLists {

    /** Adds a stack to a list of outputs, topping up earlier identical stacks first (up to their max stack size). */
    public static void addMerged(List<ItemStack> outputs, ItemStack stack) {
        if (stack.isEmpty())
            return;
        for (ItemStack existing : outputs) {
            if (!ItemStack.isSameItemSameComponents(existing, stack) || existing.getCount() >= existing.getMaxStackSize())
                continue;
            int moved = Math.min(stack.getCount(), existing.getMaxStackSize() - existing.getCount());
            existing.grow(moved);
            stack.shrink(moved);
            if (stack.isEmpty())
                return;
        }
        outputs.add(stack);
    }

    private ItemStackLists() {}
}
