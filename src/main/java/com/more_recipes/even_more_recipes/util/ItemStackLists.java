package com.more_recipes.even_more_recipes.util;

import java.util.List;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.ItemStackHandler;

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

    /** Moves every stack of {@code inv} into the player's inventory (dropping what does not fit); true if anything moved. */
    public static boolean takeAll(ItemStackHandler inv, Player player) {
        boolean any = false;
        for (int slot = 0; slot < inv.getSlots(); slot++) {
            ItemStack inSlot = inv.getStackInSlot(slot);
            if (inSlot.isEmpty())
                continue;
            any = true;
            player.getInventory().placeItemBackInInventory(inSlot.copy());
            inv.setStackInSlot(slot, ItemStack.EMPTY);
        }
        return any;
    }

    private ItemStackLists() {}
}
