package com.more_recipes.even_more_recipes.util;

import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.function.ObjIntConsumer;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.content.kinetics.belt.behaviour.TransportedItemStackHandlerBehaviour;
import com.simibubi.create.content.kinetics.belt.behaviour.TransportedItemStackHandlerBehaviour.TransportedResult;
import com.simibubi.create.content.kinetics.belt.transport.TransportedItemStack;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.capabilities.BlockCapabilityCache;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.items.IItemHandler;

/**
 * Watches the items of one neighbouring block by polling it, without hooks or world scans.
 *
 * Belts and depots (anything with a {@link TransportedItemStackHandlerBehaviour}): every {@link #BELT_INTERVAL} ticks it
 * remembers the stacks on the segment; the ones gone at the next look have passed. Everything else (chutes, chests,
 * basins...): it reads the item handler and counts increases per item; a one-slot handler (a chute) every tick, a bigger
 * one every {@link #INVENTORY_INTERVAL} ticks. With {@code fluids} on, a fluid handler's contents count as activity.
 */
public final class ItemWatcher {

    public static final int BELT_INTERVAL = 2;
    public static final int INVENTORY_INTERVAL = 4;

    private final boolean fluids;

    private Map<TransportedItemStack, ItemStack> beltStacks = new IdentityHashMap<>();
    private Map<TransportedItemStack, Long> beltSince = new IdentityHashMap<>();
    private Map<Item, Integer> inventory = new HashMap<>();
    private int fluidSignature;
    private boolean primed;

    private boolean readable;
    private boolean occupied;
    private long lastChange;
    private long oldestSince;

    private @Nullable BlockCapabilityCache<IItemHandler, Direction> items;
    private @Nullable BlockCapabilityCache<IFluidHandler, Direction> tanks;

    public ItemWatcher(boolean fluids) {
        this.fluids = fluids;
    }

    /** Whether the block had a belt, item handler (or fluid handler) at the last look. */
    public boolean readable() {
        return readable;
    }

    /** Ticks since the contents last changed. */
    public long quietTicks(long time) {
        return Math.max(0, time - lastChange);
    }

    /** Ticks the oldest thing has been sitting there: 0 when empty. */
    public long stuckTicks(long time) {
        return occupied ? Math.max(0, time - oldestSince) : 0;
    }

    /** Forgets everything; the next look only primes. */
    public void reset() {
        primed = false;
        beltStacks.clear();
        beltSince.clear();
        inventory.clear();
    }

    /**
     * Looks at the block at {@code target} from {@code side} when a look is due.
     *
     * @param flow told of every item that passed (belt) or arrived (inventory)
     */
    public void tick(ServerLevel level, BlockPos target, Direction side, ObjIntConsumer<ItemStack> flow) {
        long time = level.getGameTime();
        if (!level.isLoaded(target))
            return;
        TransportedItemStackHandlerBehaviour belt =
            BlockEntityBehaviour.get(level, target, TransportedItemStackHandlerBehaviour.TYPE);
        if (belt != null) {
            items = null; // the inventory look starts over if the belt goes away
            if (time % BELT_INTERVAL == 0)
                sampleBelt(belt, time, flow);
            return;
        }
        if (!beltStacks.isEmpty())
            reset();
        if (items == null || !items.pos().equals(target) || items.context() != side) {
            items = BlockCapabilityCache.create(Capabilities.ItemHandler.BLOCK, level, target, side);
            tanks = fluids ? BlockCapabilityCache.create(Capabilities.FluidHandler.BLOCK, level, target, side) : null;
            reset();
        }
        IItemHandler handler = items.getCapability();
        IFluidHandler fluid = tanks == null ? null : tanks.getCapability();
        readable = handler != null || fluid != null;
        if (!readable) {
            reset();
            return;
        }
        if ((handler == null || handler.getSlots() > 1) && time % INVENTORY_INTERVAL != 0)
            return;
        sampleInventory(handler, fluid, time, flow);
    }

    private void sampleInventory(@Nullable IItemHandler handler, @Nullable IFluidHandler fluid, long time,
                                 ObjIntConsumer<ItemStack> flow) {
        Map<Item, Integer> now = new HashMap<>();
        Map<Item, ItemStack> samples = new HashMap<>();
        if (handler != null)
            for (int slot = 0; slot < handler.getSlots(); slot++) {
                ItemStack stack = handler.getStackInSlot(slot);
                if (stack.isEmpty())
                    continue;
                now.merge(stack.getItem(), stack.getCount(), Integer::sum);
                samples.putIfAbsent(stack.getItem(), stack);
            }
        int signature = 0;
        boolean wet = false;
        if (fluid != null)
            for (int tank = 0; tank < fluid.getTanks(); tank++) {
                FluidStack stack = fluid.getFluidInTank(tank);
                wet |= !stack.isEmpty();
                signature = signature * 31 + (stack.isEmpty() ? 0 : stack.getFluid().hashCode() * 31 + stack.getAmount());
            }
        boolean changed = !primed || !now.equals(inventory) || signature != fluidSignature;
        if (primed)
            for (Map.Entry<Item, Integer> entry : now.entrySet()) {
                int more = entry.getValue() - inventory.getOrDefault(entry.getKey(), 0);
                if (more > 0)
                    flow.accept(samples.get(entry.getKey()), more);
            }
        inventory = now;
        fluidSignature = signature;
        primed = true;
        occupied = !now.isEmpty() || wet;
        if (changed) {
            lastChange = time;
            oldestSince = time;
        }
    }

    private void sampleBelt(TransportedItemStackHandlerBehaviour belt, long time, ObjIntConsumer<ItemStack> flow) {
        Map<TransportedItemStack, ItemStack> now = new IdentityHashMap<>();
        Map<TransportedItemStack, Long> since = new IdentityHashMap<>();
        belt.handleProcessingOnAllItems(stack -> {
            now.put(stack, stack.stack.copy());
            since.put(stack, beltSince.getOrDefault(stack, time));
            return TransportedResult.doNothing();
        });
        boolean changed = !primed || !now.keySet().equals(beltStacks.keySet());
        if (primed)
            for (Map.Entry<TransportedItemStack, ItemStack> entry : beltStacks.entrySet())
                if (!now.containsKey(entry.getKey()))
                    flow.accept(entry.getValue(), entry.getValue().getCount());
        beltStacks = now;
        beltSince = since;
        primed = true;
        readable = true;
        occupied = !now.isEmpty();
        oldestSince = time;
        for (long first : since.values())
            oldestSince = Math.min(oldestSince, first);
        if (changed)
            lastChange = time;
    }
}
