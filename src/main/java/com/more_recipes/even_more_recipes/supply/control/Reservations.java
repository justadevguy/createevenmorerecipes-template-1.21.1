package com.more_recipes.even_more_recipes.supply.control;

import com.simibubi.create.content.logistics.BigItemStack;
import com.simibubi.create.content.logistics.packager.InventorySummary;
import com.simibubi.create.content.logistics.packagerLink.LogisticsManager;
import com.simibubi.create.content.logistics.stockTicker.PackageOrderWithCrafts;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.saveddata.SavedData;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Stock a network holds back: no order, restock or tap takes it below the reserved count (mB for a fluid stand-in).
 * The request planner and the Factory Gauge ask here (LogisticsManagerMixin, FactoryPanelBehaviourReserveMixin).
 */
public class Reservations extends SavedData {

    public static final int PER_NETWORK = 32;
    private static final String FILE = "createevenmorerecipes_reservations";

    private final Map<UUID, List<BigItemStack>> networks = new HashMap<>();

    private static Reservations get() {
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        return server == null ? null : server.overworld().getDataStorage()
            .computeIfAbsent(new Factory<>(Reservations::new, Reservations::load), FILE);
    }

    /** The network's reservations; empty for most networks, so callers pay a map lookup and nothing else. */
    public static List<BigItemStack> of(UUID network) {
        Reservations data = get();
        return data == null ? List.of() : data.networks.getOrDefault(network, List.of());
    }

    public static int reserved(UUID network, ItemStack stack) {
        for (BigItemStack entry : of(network))
            if (ItemStack.isSameItemSameComponents(entry.stack, stack))
                return entry.count;
        return 0;
    }

    /** {@code amount} of 0 or less drops the reservation. */
    public static void set(UUID network, ItemStack stack, int amount) {
        Reservations data = get();
        if (data == null || stack.isEmpty())
            return;
        List<BigItemStack> list = data.networks.computeIfAbsent(network, key -> new ArrayList<>());
        list.removeIf(entry -> ItemStack.isSameItemSameComponents(entry.stack, stack));
        if (amount > 0 && list.size() < PER_NETWORK)
            list.add(new BigItemStack(stack.copyWithCount(1), amount));
        if (list.isEmpty())
            data.networks.remove(network);
        data.setDirty();
    }

    /** What may still be ordered of a stack, given a count of it on the network. */
    public static int free(UUID network, ItemStack stack, int stock) {
        return Math.max(0, stock - reserved(network, stack));
    }

    /** The summary without the reserved stock, for callers that record what they order. */
    public static InventorySummary unreserved(UUID network, InventorySummary summary) {
        if (of(network).isEmpty())
            return summary;
        InventorySummary free = new InventorySummary();
        for (BigItemStack entry : summary.getStacks()) {
            int count = free(network, entry.stack, entry.count);
            if (count > 0)
                free.add(entry.stack, count);
        }
        return free;
    }

    /**
     * The order cut down to what is not reserved. An order with crafting recipes that would be cut is emptied: half a
     * recipe jams the crafter. An untouched order is returned as it is.
     */
    public static PackageOrderWithCrafts limit(UUID network, PackageOrderWithCrafts order) {
        if (of(network).isEmpty())
            return order;
        InventorySummary summary = LogisticsManager.getSummaryOfNetwork(network, true);
        InventorySummary taken = new InventorySummary();
        List<BigItemStack> kept = new ArrayList<>();
        boolean cut = false;
        for (BigItemStack wanted : order.stacks()) {
            int count = wanted.count;
            if (reserved(network, wanted.stack) > 0) {
                int free = free(network, wanted.stack, summary.getCountOf(wanted.stack)) - taken.getCountOf(wanted.stack);
                count = Math.min(count, Math.max(0, free));
                taken.add(wanted.stack, count);
                cut |= count < wanted.count;
            }
            if (count > 0)
                kept.add(new BigItemStack(wanted.stack, count));
        }
        if (!cut)
            return order;
        return order.orderedCrafts().isEmpty() ? PackageOrderWithCrafts.simple(kept) : PackageOrderWithCrafts.empty();
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        ListTag all = new ListTag();
        networks.forEach((network, list) -> {
            CompoundTag row = new CompoundTag();
            row.putUUID("Network", network);
            row.put("Stacks", StackRows.write(list, registries));
            all.add(row);
        });
        tag.put("Networks", all);
        return tag;
    }

    private static Reservations load(CompoundTag tag, HolderLookup.Provider registries) {
        Reservations data = new Reservations();
        for (Tag each : tag.getList("Networks", Tag.TAG_COMPOUND)) {
            CompoundTag row = (CompoundTag) each;
            data.networks.put(row.getUUID("Network"),
                StackRows.read(row.getList("Stacks", Tag.TAG_COMPOUND), registries));
        }
        return data;
    }
}
