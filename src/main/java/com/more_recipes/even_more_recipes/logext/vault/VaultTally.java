package com.more_recipes.even_more_recipes.logext.vault;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;

/**
 * One pass over a vault's inventory: how many of each item kind it holds (biggest first) and how full it is. Shared by the
 * Vault Ledger and the Vault Label; callers run it on a timer, never per tick.
 */
public final class VaultTally {

    /** One item kind (a copy with count 1) and how many the vault holds. */
    public record Entry(ItemStack stack, int count) {}

    /** {@code kinds} is sorted by count, biggest first; {@code fill} is 0 to 1 (slots against their real size). */
    public record Result(List<Entry> kinds, float fill) {}

    private VaultTally() {}

    /** Item and components as one map key. */
    private static final class Key {
        final ItemStack stack;
        final int hash;

        Key(ItemStack stack) {
            this.stack = stack;
            this.hash = ItemStack.hashItemAndComponents(stack);
        }

        @Override
        public int hashCode() {
            return hash;
        }

        @Override
        public boolean equals(Object other) {
            return other instanceof Key key && ItemStack.isSameItemSameComponents(stack, key.stack);
        }
    }

    public static Result scan(IItemHandler inventory, VaultExt ext) {
        Map<Key, int[]> totals = new HashMap<>();
        float fill = 0;
        int slots = inventory.getSlots();
        for (int slot = 0; slot < slots; slot++) {
            ItemStack stack = inventory.getStackInSlot(slot);
            if (stack.isEmpty())
                continue;
            totals.computeIfAbsent(new Key(stack), key -> new int[1])[0] += stack.getCount();
            fill += Math.min(1f, (float) stack.getCount() / Math.max(1, ext.slotLimitFor(stack)));
        }
        List<Map.Entry<Key, int[]>> sorted = new ArrayList<>(totals.entrySet());
        sorted.sort(Comparator.comparingInt((Map.Entry<Key, int[]> e) -> e.getValue()[0]).reversed());
        List<Entry> kinds = new ArrayList<>(sorted.size());
        for (Map.Entry<Key, int[]> e : sorted)
            kinds.add(new Entry(e.getKey().stack.copyWithCount(1), e.getValue()[0]));
        return new Result(kinds, slots > 0 ? fill / slots : 0f);
    }
}
