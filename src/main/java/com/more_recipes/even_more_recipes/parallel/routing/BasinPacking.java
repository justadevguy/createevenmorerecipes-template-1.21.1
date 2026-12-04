package com.more_recipes.even_more_recipes.parallel.routing;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;

import javax.annotation.Nullable;

import com.more_recipes.even_more_recipes.parallel.LaneBasins;
import com.simibubi.create.content.logistics.box.PackageItem;
import com.simibubi.create.content.processing.basin.BasinBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.items.IItemHandlerModifiable;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/**
 * Packages in the basins of a Routed Mixer or Press (compacting).
 * <ul>
 * <li>Unpacking: a package in a lane's basin that the lane's route accepts is opened into the basin, and the lane
 * remembers where its results go (the route's output, or the package's own address).</li>
 * <li>Packing: while a lane has an address, its item results don't go into the basin: {@code BasinBlockEntityMixin}
 * hands them to {@link #acceptOutputs}, which collects them in the lane's buffer. A full package goes into the basin's
 * outputs at once; the rest is packed when the lane has nothing left to process. Fluid results are left alone.</li>
 * </ul>
 * Repacked packages are marked done by the machine, so putting one back in does nothing.
 */
public final class BasinPacking {

    /** Ticks between scans of the basins for packages. */
    private static final int SCAN_INTERVAL = 10;

    /** The lane whose recipe Create is applying right now (server thread), set by {@link #applying}. */
    @Nullable
    private static Applying current;

    private record Applying(BasinPacking packing, int lane, BasinBlockEntity basin) {}

    private final BlockEntity machine;
    private final RoutedMachine routes;
    /** Per lane: where results are sent, or null when the lane isn't packing. */
    private final String[] address = new String[LaneBasins.LANES];
    /** Per lane: the package style to pack results in. */
    private final ItemStack[] style = new ItemStack[LaneBasins.LANES];
    /** Per lane: results not packed yet. */
    @SuppressWarnings("unchecked")
    private final List<ItemStack>[] buffer = new List[LaneBasins.LANES];
    private int scanCooldown;

    public <T extends BlockEntity & RoutedMachine> BasinPacking(T machine) {
        this.machine = machine;
        this.routes = machine;
        for (int lane = 0; lane < LaneBasins.LANES; lane++) {
            style[lane] = ItemStack.EMPTY;
            buffer[lane] = new ArrayList<>();
        }
    }

    private BlockPos pos() {
        return machine.getBlockPos();
    }

    /**
     * Server tick: opens accepted packages in the basins and packs a lane's results once it has nothing left to do
     * ({@code idle} for that lane).
     */
    public void tick(LaneBasins lanes, java.util.function.IntPredicate idle) {
        if (!routes.isRouted())
            return;
        boolean scan = --scanCooldown <= 0;
        if (scan)
            scanCooldown = SCAN_INTERVAL;
        for (int lane = 0; lane < LaneBasins.LANES; lane++) {
            int l = lane;
            lanes.basin(lane).ifPresent(basin -> {
                if (!buffer[l].isEmpty() && idle.test(l))
                    flush(basin, l);
                if (scan)
                    unpack(basin, l);
                if (buffer[l].isEmpty() && address[l] != null && isEmpty(basin.getInputInventory()))
                    address[l] = null;
            });
        }
    }

    private static boolean isEmpty(IItemHandlerModifiable inv) {
        for (int slot = 0; slot < inv.getSlots(); slot++)
            if (!inv.getStackInSlot(slot).isEmpty())
                return false;
        return true;
    }

    /** Opens the first package in the basin that the lane accepts, if its contents fit. */
    private void unpack(BasinBlockEntity basin, int lane) {
        IItemHandlerModifiable inv = basin.getInputInventory();
        LaneRoute route = routes.route(lane);
        for (int slot = 0; slot < inv.getSlots(); slot++) {
            ItemStack box = inv.getStackInSlot(slot);
            if (!route.accepts(box) || PackageProcessing.isDone(box, pos()))
                continue;
            String to = route.outputFor(PackageItem.getAddress(box));
            if (address[lane] != null && !address[lane].equals(to)) {
                // Results for another address are still waiting: send them first.
                if (!buffer[lane].isEmpty() && !flush(basin, lane))
                    return;
            }
            List<ItemStack> contents = PackageProcessing.contents(box);
            if (!fits(inv, slot, contents))
                continue;
            inv.setStackInSlot(slot, ItemStack.EMPTY);
            for (ItemStack stack : contents)
                ItemHandlerHelper.insertItemStacked(inv, stack, false);
            address[lane] = to;
            style[lane] = box.copyWithCount(1);
            basin.notifyChangeOfContents();
            machine.setChanged();
            return;
        }
    }

    /**
     * Whether {@code contents} fit in the basin's inputs once {@code freed} is emptied, following the basin's rule
     * of one slot per item.
     */
    private static boolean fits(IItemHandlerModifiable inv, int freed, List<ItemStack> contents) {
        List<ItemStack> slots = new ArrayList<>();
        for (int slot = 0; slot < inv.getSlots(); slot++)
            slots.add(slot == freed ? ItemStack.EMPTY : inv.getStackInSlot(slot).copy());
        for (ItemStack stack : contents) {
            ItemStack left = stack.copy();
            for (int slot = 0; slot < slots.size() && !left.isEmpty(); slot++) {
                ItemStack in = slots.get(slot);
                if (!in.isEmpty() && ItemStack.isSameItemSameComponents(in, left)) {
                    int room = Math.min(inv.getSlotLimit(slot), in.getMaxStackSize()) - in.getCount();
                    int moved = Math.max(0, Math.min(room, left.getCount()));
                    in.grow(moved);
                    left.shrink(moved);
                    if (!left.isEmpty())
                        return false;
                }
            }
            if (left.isEmpty())
                continue;
            int empty = -1;
            for (int slot = 0; slot < slots.size() && empty < 0; slot++)
                if (slots.get(slot).isEmpty())
                    empty = slot;
            if (empty < 0 || left.getCount() > inv.getSlotLimit(empty))
                return false;
            slots.set(empty, left);
        }
        return true;
    }

    /** Puts the lane's buffered results into the basin's outputs as packages. Returns false if they didn't fit. */
    private boolean flush(BasinBlockEntity basin, int lane) {
        List<ItemStack> packages = PackageProcessing.pack(buffer[lane], style[lane], address[lane], pos());
        if (!basin.acceptOutputs(packages, List.of(), true))
            return false;
        basin.acceptOutputs(packages, List.of(), false);
        buffer[lane].clear();
        machine.setChanged();
        return true;
    }

    /** Runs {@code apply} (Create applying lane {@code lane}'s recipe) with that lane's results going to its buffer. */
    public boolean applying(int lane, BasinBlockEntity basin, BooleanSupplier apply) {
        if (!routes.isRouted() || address[lane] == null)
            return apply.getAsBoolean();
        Applying previous = current;
        current = new Applying(this, lane, basin);
        try {
            return apply.getAsBoolean();
        } finally {
            current = previous;
        }
    }

    /** Whether a lane's results are being collected for an address. */
    public boolean isPacking(int lane) {
        return address[lane] != null;
    }

    /**
     * {@code BasinBlockEntity.acceptOutputs} while a packing lane's recipe is applied to {@code basin}: items join the
     * lane's buffer, and only whole packages (and fluids) go into the basin. Returns null if this basin isn't packing
     * (Create's own handling then runs).
     */
    @Nullable
    public static Boolean acceptOutputs(BasinBlockEntity basin, List<ItemStack> items, List<FluidStack> fluids,
                                        boolean simulate, Original original) {
        Applying applying = current;
        if (applying == null || applying.basin() != basin || items.stream().allMatch(ItemStack::isEmpty))
            return null;
        BasinPacking packing = applying.packing();
        int lane = applying.lane();
        List<ItemStack> combined = new ArrayList<>(packing.buffer[lane]);
        items.stream().filter(s -> !s.isEmpty()).map(ItemStack::copy).forEach(combined::add);
        List<ItemStack> packages = PackageProcessing.pack(combined, packing.style[lane], packing.address[lane], packing.pos());
        List<ItemStack> full = packages.subList(0, packages.size() - 1);
        if (!original.accept(full, fluids, simulate))
            return false;
        if (!simulate) {
            packing.buffer[lane].clear();
            packing.buffer[lane].addAll(PackageProcessing.contents(packages.getLast()));
            packing.machine.setChanged();
        }
        return true;
    }

    @FunctionalInterface
    public interface Original {
        boolean accept(List<ItemStack> items, List<FluidStack> fluids, boolean simulate);
    }

    public void write(CompoundTag tag, HolderLookup.Provider registries) {
        ListTag lanes = new ListTag();
        boolean any = false;
        for (int lane = 0; lane < LaneBasins.LANES; lane++) {
            CompoundTag entry = new CompoundTag();
            if (address[lane] != null) {
                any = true;
                entry.putString("Address", address[lane]);
                if (!style[lane].isEmpty())
                    entry.put("Style", style[lane].save(registries));
                ListTag items = new ListTag();
                for (ItemStack stack : buffer[lane])
                    items.add(stack.save(registries));
                entry.put("Buffer", items);
            }
            lanes.add(entry);
        }
        if (any)
            tag.put("LanePacking", lanes);
    }

    public void read(CompoundTag tag, HolderLookup.Provider registries) {
        ListTag lanes = tag.getList("LanePacking", Tag.TAG_COMPOUND);
        for (int lane = 0; lane < LaneBasins.LANES; lane++) {
            CompoundTag entry = lane < lanes.size() ? lanes.getCompound(lane) : new CompoundTag();
            address[lane] = entry.contains("Address") ? entry.getString("Address") : null;
            style[lane] = ItemStack.parseOptional(registries, entry.getCompound("Style"));
            buffer[lane].clear();
            ListTag items = entry.getList("Buffer", Tag.TAG_COMPOUND);
            for (int i = 0; i < items.size(); i++)
                ItemStack.parse(registries, items.getCompound(i)).ifPresent(buffer[lane]::add);
        }
    }
}
