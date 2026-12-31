package com.more_recipes.even_more_recipes.supply.tracking;

import com.simibubi.create.AllDataComponents;
import net.minecraft.world.entity.player.Player;
import com.more_recipes.even_more_recipes.supply.SupplyChain;
import com.simibubi.create.content.logistics.BigItemStack;
import com.simibubi.create.content.logistics.box.PackageItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.List;

/**
 * Tracking numbers, history and queue priority of Create's packages. Everything here runs on the server; the number and
 * priority ride on the package as components, the history lives in {@link PackageLedger}.
 */
public final class Tracking {

    private Tracking() {}

    /** The package's tracking number, 0 = none. */
    public static int numberOf(ItemStack box) {
        return box.getOrDefault(SupplyChain.TRACKING_NUMBER.get(), 0);
    }

    public static int priorityOf(ItemStack box) {
        return box.getOrDefault(SupplyChain.PACKAGE_PRIORITY.get(), 0);
    }

    /** "x y z", with the dimension when not the overworld. */
    public static String place(Level level, BlockPos pos) {
        String at = pos.getX() + " " + pos.getY() + " " + pos.getZ();
        return level.dimension() == Level.OVERWORLD ? at : at + " (" + level.dimension().location().getPath() + ")";
    }

    private static long now(ServerLevel level) {
        return level.getServer().overworld().getGameTime();
    }

    /**
     * A packager made (or re-sent) this box: number it, give it its rule's priority and record it. A box with neither an
     * address nor an order is no shipment and stays as Create made it, so equal ones still count as one kind of item.
     */
    public static void packed(Level level, BlockPos pos, ItemStack box) {
        if (!(level instanceof ServerLevel server) || !PackageItem.isPackage(box))
            return;
        if (numberOf(box) == 0 && PackageItem.getAddress(box).isBlank() && !box.has(AllDataComponents.PACKAGE_ORDER_DATA))
            return;
        PackageLedger ledger = PackageLedger.get(server.getServer());
        PackageLedger.Shipment shipment = ledger.shipment(numberOf(box));
        String before = shipment == null ? null : shipment.address;
        if (shipment == null) {
            shipment = ledger.create();
            box.set(SupplyChain.TRACKING_NUMBER.get(), shipment.number);
        }
        shipment.describe(box);
        int priority = ledger.priorityFor(shipment.address);
        if (priority > 0)
            box.set(SupplyChain.PACKAGE_PRIORITY.get(), priority);
        else if (before != null && !before.equals(shipment.address))
            box.remove(SupplyChain.PACKAGE_PRIORITY.get()); // re-addressed: the old address's priority is gone
        shipment.priority = priorityOf(box);
        shipment.status = PackageLedger.Status.IN_TRANSIT;
        ledger.event(shipment, now(server), "packed", place(level, pos));
    }

    /**
     * A scan or arrival of a tracked box. {@code status} null keeps the shipment's status. Untracked boxes are ignored.
     */
    public static void record(Level level, ItemStack box, String key, String place, PackageLedger.Status status) {
        if (!(level instanceof ServerLevel server) || numberOf(box) == 0)
            return;
        PackageLedger ledger = PackageLedger.get(server.getServer());
        PackageLedger.Shipment shipment = ledger.shipment(numberOf(box));
        if (shipment == null)
            return;
        if (!PackageItem.getAddress(box).isBlank())
            shipment.address = PackageItem.getAddress(box);
        if (status != null)
            shipment.status = status;
        ledger.event(shipment, now(server), key, place);
    }

    /** A packager unpacked the box. */
    public static void delivered(Level level, BlockPos pos, ItemStack box) {
        record(level, box, "unpacked", place(level, pos), PackageLedger.Status.DELIVERED);
    }

    /** Numbers an untracked box by hand (Scan Post right-click) and records the scan. */
    public static int scanByHand(ServerLevel level, BlockPos pos, ItemStack box, String postName) {
        PackageLedger ledger = PackageLedger.get(level.getServer());
        PackageLedger.Shipment shipment = ledger.shipment(numberOf(box));
        if (shipment == null) {
            shipment = ledger.create();
            box.set(SupplyChain.TRACKING_NUMBER.get(), shipment.number);
            shipment.describe(box);
            shipment.priority = priorityOf(box);
        }
        record(level, box, "scanned", postName + " (" + place(level, pos) + ")", PackageLedger.Status.IN_TRANSIT);
        return shipment.number;
    }

    /** Adds a box to a packager's exit queue: before the first box of a lower priority, else at the end. */
    public static void enqueue(List<BigItemStack> queue, BigItemStack entry) {
        int priority = priorityOf(entry.stack);
        if (priority > 0)
            for (int i = 0; i < queue.size(); i++)
                if (priorityOf(queue.get(i).stack) < priority) {
                    queue.add(i, entry);
                    return;
                }
        queue.add(entry);
    }

    /** A player who opens a tracked package has received it ({@code PackageItemTrackingMixin}). */
    public static void opened(Player player, ItemStack box) {
        record(player.level(), box, "opened", player.getName().getString(), PackageLedger.Status.DELIVERED);
    }

    /** The name shown for a named item or block, or the fallback. */
    public static String name(ItemStack stack, String fallback) {
        Component custom = stack.get(DataComponents.CUSTOM_NAME);
        return custom == null ? fallback : custom.getString();
    }
}
