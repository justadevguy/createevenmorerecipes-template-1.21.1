package com.more_recipes.even_more_recipes.supply;

import com.simibubi.create.content.logistics.packagerLink.LogisticallyLinkedBehaviour;
import net.minecraft.core.BlockPos;
import java.util.UUID;
import java.util.Set;
import java.util.HashSet;
import com.more_recipes.even_more_recipes.logistics2.fluid.CanisterStock;
import com.more_recipes.even_more_recipes.logistics2.fluid.FluidPackagerBlockEntity;
import com.more_recipes.even_more_recipes.supply.tracking.Tracking;
import com.simibubi.create.content.logistics.box.PackageItem;
import com.simibubi.create.content.logistics.BigItemStack;
import com.simibubi.create.content.logistics.packager.InventorySummary;
import com.simibubi.create.content.logistics.packager.PackagerBlockEntity;
import com.simibubi.create.content.logistics.packager.PackagingRequest;
import com.simibubi.create.content.logistics.packagerLink.LogisticsManager;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.items.ItemStackHandler;

import java.util.List;

/**
 * Packs a fluid order: the Fluid Packager's {@code attemptToSend} hands a queue whose head is a {@link FluidStock}
 * request here. It fills empty Canisters from the tank (the last one only partly, so the amount is exact) and makes one
 * package, with the order data Create's own {@code attemptToSend} writes.
 */
public final class FluidPacking {

    private FluidPacking() {}

    /** mB the buffered empty canisters can carry. */
    public static int emptyCapacity(FluidPackagerBlockEntity packager) {
        ItemStackHandler buffer = packager.buffer();
        long total = 0;
        for (int slot = 0; slot < buffer.getSlots(); slot++)
            total += CanisterStock.capacity(buffer.getStackInSlot(slot));
        return (int) Math.min(Integer.MAX_VALUE, total);
    }

    public static void send(FluidPackagerBlockEntity packager, List<PackagingRequest> queue) {
        PackagingRequest request = queue.get(0);
        IFluidHandler tank = packager.tank();
        FluidStack wanted = FluidStock.fluid(request.item());
        ItemStackHandler buffer = packager.buffer();
        ItemStackHandler packed = new ItemStackHandler(PackageItem.SLOTS);
        int filled = 0;
        int moved = 0;
        for (int slot = 0; slot < buffer.getSlots() && filled < PackageItem.SLOTS && !request.isEmpty(); slot++) {
            ItemStack empty = buffer.getStackInSlot(slot);
            if (empty.isEmpty() || tank == null)
                continue;
            int amount = Math.min(CanisterStock.capacity(empty), request.getCount());
            FluidStack drained = tank.drain(wanted.copyWithAmount(amount), IFluidHandler.FluidAction.EXECUTE);
            if (drained.isEmpty())
                break;
            ItemStack full = CanisterStock.filled(empty, drained);
            full.set(com.more_recipes.even_more_recipes.canister.Canisters.FLUID_CONTENT.get(),
                net.neoforged.neoforge.fluids.SimpleFluidContent.copyOf(drained));
            packed.setStackInSlot(filled++, full);
            buffer.setStackInSlot(slot, ItemStack.EMPTY);
            request.subtract(drained.getAmount());
            moved += drained.getAmount();
        }
        // Nothing to give (no empties or the tank ran dry): drop the request, as Create does for a missing item.
        if (filled == 0) {
            queue.remove(0);
            return;
        }

        int index = request.packageCounter().getAndIncrement();
        boolean last = false;
        if (request.isEmpty() || tank == null || tank.drain(wanted, IFluidHandler.FluidAction.SIMULATE).isEmpty()
            || emptyCapacity(packager) <= 0) {
            queue.remove(0);
            last = true;
            if (!queue.isEmpty()) {
                PackagingRequest next = queue.get(0);
                if (next.orderId() == request.orderId() && next.linkIndex() == request.linkIndex()) {
                    next.packageCounter().setValue(request.packageCounter().intValue());
                    last = false;
                }
            }
        }

        ItemStack box = PackageItem.containing(packed);
        PackageItem.clearAddress(box);
        PackageItem.addAddress(box, request.address());
        PackageItem.setOrder(box, request.orderId(), request.linkIndex(), request.finalLink().booleanValue(), index,
            last, request.context());

        deductSummary(packager, wanted, moved);

        Tracking.packed(packager.getLevel(), packager.getBlockPos(), box);
        if (!packager.heldBox.isEmpty() || packager.animationTicks != 0) {
            Tracking.enqueue(packager.queuedExitingPackages, new BigItemStack(box, 1));
            return;
        }
        packager.heldBox = box;
        packager.animationInward = false;
        packager.animationTicks = PackagerBlockEntity.CYCLE;
        packager.notifyUpdate();
    }

    /** Takes the packed fluid off the networks' fresh summaries and off the level the tank's links compare with. */
    private static void deductSummary(FluidPackagerBlockEntity packager, FluidStack fluid, int moved) {
        ItemStack standIn = FluidStock.of(fluid);
        BlockPos tank = packager.tankKey();
        Set<UUID> networks = new HashSet<>();
        for (Direction d : Direction.values())
            if (packager.getLevel().getBlockEntity(packager.getBlockPos().relative(d)) instanceof FluidStockLinkBlockEntity link
                && link.getPackager() == packager)
                networks.add(link.behaviour.freqId);
        for (UUID network : networks) {
            InventorySummary summary = LogisticsManager.ACCURATE_SUMMARIES.getIfPresent(network);
            if (summary != null)
                summary.add(standIn, -Math.min(summary.getCountOf(standIn), moved));
            for (LogisticallyLinkedBehaviour other : LogisticallyLinkedBehaviour.getAllPresent(network, false))
                if (other.blockEntity instanceof FluidStockLinkBlockEntity link && link.getLevel() == packager.getLevel()
                    && link.fluidPackager() != null && tank != null && tank.equals(link.fluidPackager().tankKey()))
                    link.sent(moved);
        }
    }
}
