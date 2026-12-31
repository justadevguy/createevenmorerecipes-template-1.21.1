package com.more_recipes.even_more_recipes.awayfactory;

import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/** Turns away time into items: one calculation over the docked storages, inputs out first, then outputs in. */
public final class Payout {

    /** Items per hour away that all Harvest Docks of a Ledger give at most: measuring cannot raise it. */
        private static final int SEARCH_STEPS = 24;
    private static final double EPSILON = 1e-6;

    /** What a payout did: items put out, and what ended it early (NONE if the whole time was paid). */
    public record Result(int items, FactoryLedgerBlockEntity.Problem stop, Map<Object, Long> made) {}

    private record Out(@Nullable IItemHandler storage, @Nullable IFluidHandler tank, @Nullable UUID channel, Map<Object, Long> made) {}

    /**
     * @param ticks     time away after the tier's speed
     * @param awayTicks time away that is paid at all, for the harvest cap
     */
    static Result pay(List<FactoryDockBlockEntity> docks, Measurement measured, RecipeSolver.Plan plan, double ticks, int awayTicks,
                      AwayClock clock) {
        if (measured.ticks <= 0)
            return new Result(0, FactoryLedgerBlockEntity.Problem.NO_RECIPE, Map.of());
        for (FactoryDockBlockEntity dock : docks)
            if (!dock.hasStorage())
                return new Result(0, FactoryLedgerBlockEntity.Problem.NO_STORAGE, Map.of());
        Map<Object, Long> paidOut = new HashMap<>();
        int harvested = harvest(docks, measured, ticks / measured.ticks * measured.steadiness(), awayTicks, paidOut);
        if (measured.outputs.isEmpty())
            return new Result(harvested, FactoryLedgerBlockEntity.Problem.NONE, paidOut);
        if (plan.noFuel())
            return new Result(harvested, FactoryLedgerBlockEntity.Problem.NO_FUEL, paidOut);
        if (plan.paid().isEmpty())
            return new Result(harvested, FactoryLedgerBlockEntity.Problem.NO_RECIPE, paidOut);
        FactoryLedgerBlockEntity.Problem stop = FactoryLedgerBlockEntity.Problem.NONE;
        double times = ticks / measured.ticks * measured.steadiness() * plan.speedLimit();
        List<FactoryDockBlockEntity> inputs = new ArrayList<>();
        Map<Object, Long> stock = new HashMap<>();
        List<Out> outputs = new ArrayList<>();
        for (FactoryDockBlockEntity dock : docks) {
            if (dock.isInput()) {
                inputs.add(dock);
                (dock.kind().fluid ? DockStorage.count(dock.tank()) : DockStorage.count(dock.storage()))
                    .forEach((key, count) -> stock.merge(key, count, Long::sum));
            } else {
                Map<Object, Long> made = new HashMap<>(measured.outputs.getOrDefault(dock.getBlockPos(), Map.of()));
                made.keySet().retainAll(plan.paid());
                if (!made.isEmpty())
                    outputs.add(new Out(dock.storage(), dock.tank(), dock.channel(), made));
            }
        }
        for (Map.Entry<Object, Double> cost : plan.costs().entrySet()) {
            double enough = stock.getOrDefault(cost.getKey(), 0L) / cost.getValue();
            if (enough < times) {
                times = enough;
                stop = FactoryLedgerBlockEntity.Problem.OUT_OF_INPUT;
            }
        }
        if (!fits(outputs, times, clock)) {
            double low = 0;
            double high = times;
            for (int i = 0; i < SEARCH_STEPS; i++) {
                double middle = (low + high) / 2;
                if (fits(outputs, middle, clock))
                    low = middle;
                else
                    high = middle;
            }
            times = low;
            stop = FactoryLedgerBlockEntity.Problem.OUTPUT_FULL;
        }
        long items = 0;
        for (Out out : outputs)
            for (Map.Entry<Object, Long> made : out.made.entrySet())
                items += made.getKey() instanceof Fluid ? whole(made.getValue(), times) / 1000 : whole(made.getValue(), times);
        if (items == 0)
            return new Result(harvested, stop, paidOut);
        for (Map.Entry<Object, Double> cost : plan.costs().entrySet()) {
            long need = (long) Math.ceil(cost.getValue() * times - EPSILON);
            for (FactoryDockBlockEntity dock : inputs) {
                if (cost.getKey() instanceof Item item && !dock.kind().fluid)
                    need -= extract(dock.storage(), item, need);
                else if (cost.getKey() instanceof Fluid fluid && dock.kind().fluid && need > 0)
                    need -= dock.tank().drain(new FluidStack(fluid, (int) Math.min(need, Integer.MAX_VALUE)),
                        IFluidHandler.FluidAction.EXECUTE).getAmount();
            }
            if (need > 0) // a storage that shows items it does not give: nothing is paid for them
                return new Result(harvested, FactoryLedgerBlockEntity.Problem.OUT_OF_INPUT, paidOut);
        }
        for (Out out : outputs)
            for (Map.Entry<Object, Long> made : out.made.entrySet()) {
                long left = whole(made.getValue(), times);
                if (left <= 0)
                    continue;
                paidOut.merge(made.getKey(), left, Long::sum);
                if (made.getKey() instanceof Fluid fluid)
                    out.tank.fill(new FluidStack(fluid, (int) Math.min(left, Integer.MAX_VALUE)), IFluidHandler.FluidAction.EXECUTE);
                else if (out.channel != null)
                    clock.send(out.channel, (Item) made.getKey(), left);
                else
                    insert(out.storage, (Item) made.getKey(), left);
            }
        return new Result((int) Math.min(Integer.MAX_VALUE, items + harvested), stop, paidOut);
    }

    /** Renewables need no inputs; what does not fit is not made. */
    private static int harvest(List<FactoryDockBlockEntity> docks, Measurement measured, double times, int awayTicks,
                               Map<Object, Long> paidOut) {
        long total = 0;
        for (Map<Object, Long> dock : measured.harvest.values())
            for (long count : dock.values())
                total += count;
        if (total == 0)
            return 0;
        double capped = Math.min(times, AwayConfig.harvestPerHour() * (awayTicks / 72000.0) / total);
        int paid = 0;
        for (FactoryDockBlockEntity dock : docks) {
            if (dock.kind() != FactoryDockBlock.Kind.HARVEST)
                continue;
            for (Map.Entry<Object, Long> made : measured.harvest.getOrDefault(dock.getBlockPos(), Map.of()).entrySet()) {
                if (measured.inputs.containsKey(made.getKey()) || !(made.getKey() instanceof Item item)
                    || !item.builtInRegistryHolder().is(DockStorage.RENEWABLES))
                    continue;
                long count = whole(made.getValue(), capped);
                long added = count - insert(dock.storage(), item, count);
                paid += (int) added;
                if (added > 0)
                    paidOut.merge(item, added, Long::sum);
            }
        }
        return paid;
    }

    /** Returns what did not fit. */
    private static long insert(IItemHandler storage, Item item, long left) {
        while (left > 0) {
            ItemStack stack = new ItemStack(item);
            stack.setCount((int) Math.min(left, stack.getMaxStackSize()));
            int put = stack.getCount() - ItemHandlerHelper.insertItemStacked(storage, stack, false).getCount();
            if (put == 0)
                break;
            left -= put;
        }
        return left;
    }

    private static long whole(long count, double times) {
        return (long) Math.floor(count * times + EPSILON);
    }
    private static long extract(IItemHandler storage, Item item, long wanted) {
        long got = 0;
        for (int slot = 0; slot < storage.getSlots() && got < wanted; slot++)
            while (got < wanted) {
                ItemStack there = storage.getStackInSlot(slot);
                if (!there.is(item) || !there.isComponentsPatchEmpty())
                    break;
                int taken = storage.extractItem(slot, (int) Math.min(wanted - got, there.getCount()), false).getCount();
                if (taken == 0)
                    break;
                got += taken;
            }
        return got;
    }

    /** Whether every output storage has room for {@code times} measurements, all its items together. */
    private static boolean fits(List<Out> outputs, double times, AwayClock clock) {
        Map<UUID, Long> sent = new HashMap<>();
        for (Out out : outputs) {
            Map<Item, Long> left = new HashMap<>();
            for (Map.Entry<Object, Long> made : out.made.entrySet()) {
                long amount = whole(made.getValue(), times);
                if (amount <= 0)
                    continue;
                if (made.getKey() instanceof Fluid fluid) {
                    if (amount > Integer.MAX_VALUE || out.tank.fill(new FluidStack(fluid, (int) amount),
                            IFluidHandler.FluidAction.SIMULATE) < amount)
                        return false;
                } else if (out.channel != null) {
                    sent.merge(out.channel, amount, Long::sum);
                } else {
                    left.put((Item) made.getKey(), amount);
                }
            }
            if (left.isEmpty())
                continue;
            IItemHandler storage = out.storage;
            for (int slot = 0; slot < storage.getSlots() && !left.isEmpty(); slot++) {
                ItemStack there = storage.getStackInSlot(slot);
                if (!there.isEmpty() && there.isComponentsPatchEmpty() && left.containsKey(there.getItem()))
                    take(left, there.getItem(), room(storage, slot, there) - there.getCount());
            }
            for (int slot = 0; slot < storage.getSlots() && !left.isEmpty(); slot++) {
                if (!storage.getStackInSlot(slot).isEmpty())
                    continue;
                for (Item item : left.keySet()) {
                    ItemStack stack = new ItemStack(item);
                    if (storage.isItemValid(slot, stack)) {
                        take(left, item, room(storage, slot, stack));
                        break;
                    }
                }
            }
            if (!left.isEmpty())
                return false;
        }
        return sent.entrySet().stream().allMatch(each -> each.getValue() <= clock.freightRoom(each.getKey()));
    }

    private static int room(IItemHandler storage, int slot, ItemStack stack) {
        return Math.min(storage.getSlotLimit(slot), stack.getMaxStackSize());
    }

    private static void take(Map<Item, Long> left, Item item, int room) {
        long rest = left.get(item) - Math.max(0, room);
        if (rest > 0)
            left.put(item, rest);
        else
            left.remove(item);
    }

    private Payout() {}
}
