package com.more_recipes.even_more_recipes.parallel.routing;

import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nullable;

import com.more_recipes.even_more_recipes.logistics_node.LogisticsNodes;
import com.simibubi.create.AllDataComponents;
import com.simibubi.create.content.logistics.box.PackageItem;
import com.simibubi.create.foundation.item.ItemHelper;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * Opening, processing and repacking packages on a Routed machine's lane (belt or depot).
 * <p>
 * A lane holds a package it {@linkplain #accepts accepts} and processes one stack per stroke (Routed), or every stack
 * in one stroke (Compressed Parallel, {@code whole}). Results stay in the package, in the processed stack's slot and
 * free ones, and the slots holding results are recorded on the package ({@link RouteMark}) so they aren't processed
 * again. When nothing is left to process (or the results wouldn't fit), the contents are repacked: addressed by the
 * lane's route, marked done so the same machine lets them pass, and split over more packages if needed. Repacked
 * packages are new packages: Create's order data (used to reassemble orders) is not carried over, since the contents
 * changed.
 */
public final class PackageProcessing {

    private PackageProcessing() {}

    /** What processing one stack gave: the results, and the part of the input that wasn't processed (if any). */
    public record Processed(List<ItemStack> results, ItemStack leftover) {
        public static Processed all(List<ItemStack> results) {
            return new Processed(results, ItemStack.EMPTY);
        }
    }

    /** One machine's processing of one stack. */
    public interface Processor {
        /** Whether {@code stack} can be processed now. Must not change anything. */
        boolean canProcess(ItemStack stack);

        /** Processes {@code stack} (as much of it as the machine can now); only called if {@link #canProcess}. */
        Processed process(ItemStack stack);

        /**
         * Whether the machine can't process anything right now but may later (a Deployer with an empty hand): the
         * package is then kept until it can, instead of being sent on.
         */
        default boolean waiting() {
            return false;
        }
    }

    /** The package's 9 slots (copies, empty slots included). */
    public static List<ItemStack> slots(ItemStack box) {
        ItemStackHandler inv = PackageItem.getContents(box);
        List<ItemStack> list = new ArrayList<>(inv.getSlots());
        for (int slot = 0; slot < inv.getSlots(); slot++)
            list.add(inv.getStackInSlot(slot).copy());
        return list;
    }

    /** The package's contents (copies, empty slots left out). */
    public static List<ItemStack> contents(ItemStack box) {
        return slots(box).stream().filter(s -> !s.isEmpty()).toList();
    }

    /** The slots this machine has already processed on this visit (none if another machine marked the package). */
    private static int processedMask(ItemStack box, BlockPos machine) {
        RouteMark mark = box.get(LogisticsNodes.ROUTE_MARK.get());
        return mark != null && !mark.done() && mark.machine().equals(machine) ? mark.processed() : 0;
    }

    /** Whether the machine at {@code machine} has already finished this package. */
    public static boolean isDone(ItemStack box, BlockPos machine) {
        RouteMark mark = box.get(LogisticsNodes.ROUTE_MARK.get());
        return mark != null && mark.done() && mark.machine().equals(machine);
    }

    /** The first slot this machine hasn't processed yet that it can process now, or -1. */
    private static int nextSlot(List<ItemStack> slots, int mask, Processor processor) {
        for (int slot = 0; slot < slots.size(); slot++) {
            ItemStack stack = slots.get(slot);
            if ((mask & (1 << slot)) == 0 && !stack.isEmpty() && !PackageItem.isPackage(stack) && processor.canProcess(stack))
                return slot;
        }
        return -1;
    }

    private static boolean hasUnprocessed(List<ItemStack> slots, int mask) {
        for (int slot = 0; slot < slots.size(); slot++)
            if ((mask & (1 << slot)) == 0 && !slots.get(slot).isEmpty() && !PackageItem.isPackage(slots.get(slot)))
                return true;
        return false;
    }

    /**
     * Whether a lane with {@code route} on the machine at {@code machine} takes up this item as a package to process:
     * the route allows its address, the machine hasn't finished it, and something in it can be processed now (or the
     * machine is part-way through it).
     */
    public static boolean accepts(ItemStack stack, LaneRoute route, BlockPos machine, Processor processor) {
        if (!route.accepts(stack) || isDone(stack, machine))
            return false;
        return processedMask(stack, machine) != 0 || nextSlot(slots(stack), 0, processor) >= 0;
    }

    /**
     * One stroke on an accepted package: processes the next stack (or, if {@code whole}, every stack). Returns the
     * package with its progress recorded, or the repacked results once it is finished.
     */
    public static List<ItemStack> stroke(ItemStack box, LaneRoute route, BlockPos machine, Processor processor,
                                         boolean whole) {
        List<ItemStack> slots = slots(box);
        int mask = processedMask(box, machine);
        boolean full = false;
        do {
            int slot = nextSlot(slots, mask, processor);
            if (slot < 0)
                break;
            int placed = processSlot(slots, slot, mask, processor);
            if (placed < 0) {
                // The results wouldn't fit in the package: send it on as it is.
                full = true;
                break;
            }
            mask = placed;
        } while (whole);

        boolean more = nextSlot(slots, mask, processor) >= 0 || processor.waiting() && hasUnprocessed(slots, mask);
        if (!full && more) {
            ItemStack progress = withSlots(box, slots);
            progress.set(LogisticsNodes.ROUTE_MARK.get(), new RouteMark(machine, mask, false));
            return List.of(progress);
        }
        return pack(slots.stream().filter(s -> !s.isEmpty()).toList(), box, route.outputFor(PackageItem.getAddress(box)), machine);
    }

    /**
     * Processes {@code slots[slot]} in place: its leftover stays in the slot (unprocessed), results go into that slot
     * if it emptied and into free slots, each marked processed. Returns the new mask, or -1 (nothing changed) if the
     * results wouldn't fit.
     */
    private static int processSlot(List<ItemStack> slots, int slot, int mask, Processor processor) {
        ItemStack input = slots.get(slot);
        Processed processed = processor.process(input.copy());
        List<ItemStack> results = new ArrayList<>();
        for (ItemStack result : processed.results())
            split(result, results);

        List<Integer> free = new ArrayList<>();
        if (processed.leftover().isEmpty())
            free.add(slot);
        for (int i = 0; i < slots.size(); i++)
            if (i != slot && slots.get(i).isEmpty())
                free.add(i);
        if (results.size() > free.size())
            return -1;

        slots.set(slot, processed.leftover().copy());
        for (int i = 0; i < results.size(); i++) {
            slots.set(free.get(i), results.get(i));
            mask |= 1 << free.get(i);
        }
        return mask;
    }

    /** Adds {@code stack} to {@code into} as stacks no bigger than its max stack size. */
    private static void split(ItemStack stack, List<ItemStack> into) {
        int count = stack.getCount();
        int max = Math.max(1, stack.getMaxStackSize());
        while (count > 0) {
            int part = Math.min(count, max);
            into.add(stack.copyWithCount(part));
            count -= part;
        }
    }

    private static ItemStack withSlots(ItemStack box, List<ItemStack> slots) {
        ItemStack copy = box.copy();
        ItemStackHandler inv = new ItemStackHandler(PackageItem.SLOTS);
        for (int slot = 0; slot < Math.min(slots.size(), inv.getSlots()); slot++)
            inv.setStackInSlot(slot, slots.get(slot));
        copy.set(AllDataComponents.PACKAGE_CONTENTS, ItemHelper.containerContentsFromHandler(inv));
        return copy;
    }

    /**
     * Packs {@code stacks} into packages of {@link PackageItem#SLOTS} slots in the style of {@code like}, addressed
     * to {@code address}, marked done by {@code machine} (if given). Returns no packages for no items.
     */
    public static List<ItemStack> pack(List<ItemStack> stacks, ItemStack like, String address, @Nullable BlockPos machine) {
        List<ItemStackHandler> boxes = new ArrayList<>();
        for (ItemStack stack : stacks) {
            ItemStack remainder = stack.copy();
            for (ItemStackHandler inv : boxes)
                remainder = ItemHandlerHelper.insertItemStacked(inv, remainder, false);
            while (!remainder.isEmpty()) {
                ItemStackHandler inv = new ItemStackHandler(PackageItem.SLOTS);
                boxes.add(inv);
                remainder = ItemHandlerHelper.insertItemStacked(inv, remainder, false);
            }
        }
        List<ItemStack> packages = new ArrayList<>();
        for (ItemStackHandler inv : boxes) {
            ItemStack box = like.getItem() instanceof PackageItem ? new ItemStack(like.getItem()) : PackageItem.containing(List.of());
            box.set(AllDataComponents.PACKAGE_CONTENTS, ItemHelper.containerContentsFromHandler(inv));
            if (!address.isEmpty())
                PackageItem.addAddress(box, address);
            if (machine != null)
                box.set(LogisticsNodes.ROUTE_MARK.get(), new RouteMark(machine, 0, true));
            packages.add(box);
        }
        return packages;
    }
}
