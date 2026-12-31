package com.more_recipes.even_more_recipes.trolley;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.simibubi.create.content.logistics.BigItemStack;
import com.simibubi.create.content.logistics.box.PackageItem;
import com.simibubi.create.content.logistics.packagerLink.LogisticallyLinkedBehaviour.RequestType;
import com.simibubi.create.content.logistics.packagerLink.LogisticsManager;
import com.simibubi.create.content.logistics.stockTicker.PackageOrderWithCrafts;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * What an ordering block asked a logistics network for and has not seen arrive yet, so it never orders the same goods
 * twice. An order that never arrives is forgotten after {@link #TIMEOUT} ticks and may be placed again.
 */
final class OrderBook {

    /** Ticks an order is waited for. */
    static final int TIMEOUT = 2400;

    private static final class Pending {
        final ItemStack item;
        int count;
        long since;

        Pending(ItemStack item, int count, long since) {
            this.item = item;
            this.count = count;
            this.since = since;
        }
    }

    private final List<Pending> pending = new ArrayList<>();

    int pending(ItemStack item) {
        for (Pending p : pending)
            if (ItemStack.isSameItemSameComponents(p.item, item))
                return p.count;
        return 0;
    }

    boolean isEmpty() {
        return pending.isEmpty();
    }

    /** That much of the item turned up. */
    void arrived(ItemStack item, int count) {
        for (Pending p : pending)
            if (ItemStack.isSameItemSameComponents(p.item, item))
                p.count -= count;
        pending.removeIf(p -> p.count <= 0);
    }

    void expire(Level level) {
        pending.removeIf(p -> level.getGameTime() - p.since >= TIMEOUT);
    }

    void clear() {
        pending.clear();
    }

    /**
     * Orders the wanted amounts (cut to what the network has) as one package order to {@code address} and remembers them.
     * False when nothing was in stock, the network has no free packager, or there is no network.
     */
    boolean order(Level level, TrolleyOrder order, List<BigItemStack> wanted, String address, RequestType type) {
        UUID network = order.network().orElse(null);
        if (network == null || wanted.isEmpty())
            return false;
        List<BigItemStack> available = new ArrayList<>();
        for (BigItemStack want : wanted) {
            int stock = LogisticsManager.getStockOf(network, want.stack, null);
            if (stock > 0)
                available.add(new BigItemStack(want.stack, Math.min(stock, want.count)));
        }
        if (available.isEmpty()
            || !LogisticsManager.broadcastPackageRequest(network, type, PackageOrderWithCrafts.simple(available), null, address))
            return false;
        for (BigItemStack sent : available) {
            boolean found = false;
            for (Pending p : pending)
                if (ItemStack.isSameItemSameComponents(p.item, sent.stack)) {
                    p.count += sent.count;
                    p.since = level.getGameTime();
                    found = true;
                }
            if (!found)
                pending.add(new Pending(sent.stack.copyWithCount(1), sent.count, level.getGameTime()));
        }
        return true;
    }

    /** How many of {@code item} the inventory holds, including the contents of its packages. */
    static int countIn(IItemHandler inventory, ItemStack item) {
        int count = 0;
        for (int slot = 0; slot < inventory.getSlots(); slot++) {
            ItemStack stack = inventory.getStackInSlot(slot);
            if (stack.isEmpty())
                continue;
            if (PackageItem.isPackage(stack)) {
                ItemStackHandler contents = PackageItem.getContents(stack);
                for (int i = 0; i < contents.getSlots(); i++)
                    if (ItemStack.isSameItemSameComponents(contents.getStackInSlot(i), item))
                        count += contents.getStackInSlot(i).getCount() * stack.getCount();
            } else if (ItemStack.isSameItemSameComponents(stack, item)) {
                count += stack.getCount();
            }
        }
        return count;
    }

    /** Whether a package may be unpacked for this ticket: addressed to it (or it has no address) and holding only listed items. */
    static boolean unpackable(ItemStack box, TrolleyOrder order, String address) {
        if (!PackageItem.isPackage(box) || !address.isEmpty() && !PackageItem.matchAddress(PackageItem.getAddress(box), address))
            return false;
        ItemStackHandler contents = PackageItem.getContents(box);
        boolean any = false;
        for (int i = 0; i < contents.getSlots(); i++) {
            ItemStack stack = contents.getStackInSlot(i);
            if (stack.isEmpty())
                continue;
            if (order.line(stack) == null)
                return false;
            any = true;
        }
        return any;
    }

    ListTag write(HolderLookup.Provider registries) {
        ListTag list = new ListTag();
        for (Pending p : pending) {
            CompoundTag tag = new CompoundTag();
            tag.put("Item", p.item.save(registries));
            tag.putInt("Count", p.count);
            tag.putLong("Since", p.since);
            list.add(tag);
        }
        return list;
    }

    void read(CompoundTag from, String key, HolderLookup.Provider registries) {
        pending.clear();
        ListTag list = from.getList(key, Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag tag = list.getCompound(i);
            ItemStack item = ItemStack.parseOptional(registries, tag.getCompound("Item"));
            if (!item.isEmpty())
                pending.add(new Pending(item, tag.getInt("Count"), tag.getLong("Since")));
        }
    }
}
