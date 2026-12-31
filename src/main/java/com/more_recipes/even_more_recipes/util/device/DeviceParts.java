package com.more_recipes.even_more_recipes.util.device;

import com.more_recipes.even_more_recipes.fitting.FittingState;
import com.more_recipes.even_more_recipes.compressed_kinetics.CompressionTier;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntSupplier;
import java.util.function.Predicate;

import com.more_recipes.even_more_recipes.util.DisplayKit;
import com.more_recipes.even_more_recipes.util.InputOutputItemHandler;
import com.more_recipes.even_more_recipes.util.ItemStackLists;
import com.simibubi.create.foundation.blockEntity.SyncedBlockEntity;
import com.simibubi.create.foundation.utility.CreateLang;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.IItemHandlerModifiable;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.wrapper.CombinedInvWrapper;
import org.jetbrains.annotations.Nullable;

/**
 * The tanks, slots, work cycle and numbers of a device, declared once in its block entity's constructor. From that come save,
 * load, sync, the outside item and fluid handlers, goggle lines, comparator, Display Link lines and the drops.
 * <pre>
 * slag = parts.input("slag", 4000, fluid -&gt; fluid.is(SLAG));
 * sand = parts.outputSlots("sand", 1);
 * parts.cycle(40).when(...).room(...).then(...);
 * </pre>
 * The name is the NBT key and the goggle label ({@code createevenmorerecipes.device.part.<name>}).
 */
public final class DeviceParts {
    private static final String KEY = "createevenmorerecipes.device.";

    private record Tank(String name, FluidTank tank, boolean input) {}

    private record Slots(String name, ItemStackHandler slots, boolean input) {}

    private final SyncedBlockEntity owner;
    private final List<Tank> tanks = new ArrayList<>();
    private final List<Slots> slots = new ArrayList<>();
    @Nullable
    private DeviceCycle cycle;
    @Nullable
    private IntSupplier signal;
    @Nullable
    private IItemHandler items;
    @Nullable
    private IFluidHandler fluids;
    private int lastSignal = -1;
    final FittingState fittings;

    public DeviceParts(SyncedBlockEntity owner) {
        this.owner = owner;
        fittings = new FittingState(owner);
    }

    /** A tank pipes fill and never drain. */
    public FluidTank input(String name, int capacity, Predicate<FluidStack> valid) {
        return tank(name, capacity, valid, true);
    }

    /** A tank pipes drain and never fill. */
    public FluidTank output(String name, int capacity) {
        return tank(name, capacity, fluid -> true, false);
    }

    private FluidTank tank(String name, int capacity, Predicate<FluidStack> valid, boolean input) {
        CompressionTier tier = tier(); // a twin holds 4x (Compressed) or 16x (Supercompressed)
        FluidTank tank = new FluidTank(tier.isCompressed() ? tier.tanks(capacity * 4) : capacity, valid) {
            @Override
            protected void onContentsChanged() {
                changed();
            }
        };
        tanks.add(new Tank(name, tank, input));
        return tank;
    }

    /** Slots that automation fills and never empties. */
    public ItemStackHandler inputSlots(String name, int size, Predicate<ItemStack> valid) {
        return slots(name, size, valid, true);
    }

    /** Slots that automation empties and never fills; the device itself may insert. */
    public ItemStackHandler outputSlots(String name, int size) {
        return slots(name, size, stack -> true, false);
    }

    private ItemStackHandler slots(String name, int size, Predicate<ItemStack> valid, boolean input) {
        ItemStackHandler handler = new ItemStackHandler(size) {
            @Override
            public boolean isItemValid(int slot, ItemStack stack) {
                return valid.test(stack);
            }

            @Override
            protected void onContentsChanged(int slot) {
                changed();
            }
        };
        slots.add(new Slots(name, handler, input));
        return handler;
    }

    /** The one work cycle of this device, ticked by the base class. */
    public DeviceCycle cycle(int ticks) {
        cycle = new DeviceCycle(owner, ticks);
        return cycle;
    }

    @Nullable
    public DeviceCycle cycle() {
        return cycle;
    }

    /** Replaces the default comparator (how full the fullest tank or slot group is). */
    public void comparator(IntSupplier value) {
        signal = value;
    }

    /** Marks for saving, syncs to the client and tells comparators when the signal changed. */
    public void changed() {
        owner.setChanged();
        Level level = owner.getLevel();
        if (level == null || level.isClientSide)
            return;
        owner.sendData();
        updateComparator();
    }

    private void updateComparator() {
        int now = comparatorSignal();
        if (now != lastSignal) {
            lastSignal = now;
            owner.getLevel().updateNeighbourForOutputSignal(owner.getBlockPos(), owner.getBlockState().getBlock());
        }
    }

    public void tick() {
        Level level = owner.getLevel();
        if (cycle == null || level == null || level.isClientSide)
            return;
        cycle.tick();
        if (signal != null)
            updateComparator();
    }

    public int comparatorSignal() {
        if (signal != null)
            return signal.getAsInt();
        float best = 0;
        for (Tank t : tanks)
            best = Math.max(best, (float) t.tank.getFluidAmount() / t.tank.getCapacity());
        for (Slots s : slots) {
            float sum = 0;
            for (int i = 0; i < s.slots.getSlots(); i++) {
                ItemStack stack = s.slots.getStackInSlot(i);
                if (!stack.isEmpty())
                    sum += (float) stack.getCount() / Math.min(s.slots.getSlotLimit(i), stack.getMaxStackSize());
            }
            best = Math.max(best, sum / s.slots.getSlots());
        }
        return best <= 0 ? 0 : 1 + (int) (Math.min(1, best) * 14);
    }

    /** The outside view of the slots (inputs first), or null when there are none. */
    @Nullable
    public IItemHandler items() {
        if (items == null && !slots.isEmpty())
            items = new InputOutputItemHandler(combined(true), combined(false), stack -> true);
        return items;
    }

    private IItemHandlerModifiable combined(boolean input) {
        return new CombinedInvWrapper(slots.stream().filter(s -> s.input == input).map(Slots::slots)
            .toArray(IItemHandlerModifiable[]::new));
    }

    /** The outside view of the tanks, or null when there are none. */
    @Nullable
    public IFluidHandler fluids() {
        if (fluids == null && !tanks.isEmpty())
            fluids = new DeviceFluidHandler(tanks.stream().filter(Tank::input).map(Tank::tank).toList(),
                tanks.stream().filter(t -> !t.input).map(Tank::tank).toList());
        return fluids;
    }

    /** Gives a player every finished item. */
    public boolean takeOutputs(Player player) {
        boolean took = false;
        for (Slots s : slots)
            if (!s.input)
                took |= ItemStackLists.takeAll(s.slots, player);
        return took;
    }

    public void drop(Level level, BlockPos pos) {
        fittings.drop();
        for (Slots s : slots)
            for (int i = 0; i < s.slots.getSlots(); i++)
                Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), s.slots.getStackInSlot(i));
    }

    public void write(CompoundTag tag, HolderLookup.Provider registries) {
        for (Tank t : tanks)
            tag.put(t.name, t.tank.writeToNBT(registries, new CompoundTag()));
        for (Slots s : slots)
            tag.put(s.name, s.slots.serializeNBT(registries));
        if (cycle != null)
            cycle.write(tag);
        fittings.write(tag, registries);
    }

    public void read(CompoundTag tag, HolderLookup.Provider registries) {
        for (Tank t : tanks)
            t.tank.readFromNBT(registries, tag.getCompound(t.name));
        for (Slots s : slots)
            if (tag.contains(s.name))
                s.slots.deserializeNBT(registries, tag.getCompound(s.name));
        if (cycle != null)
            cycle.read(tag);
        fittings.read(tag, registries);
    }

    /** Goggle lines: the state of the cycle, then every tank and the filled slots. */
    CompressionTier tier() {
        return WorkshopMachines.twinTier(owner.getBlockState().getBlock());
    }

    public boolean goggles(List<Component> tooltip) {
        tier().addGoggleLine(tooltip);
        if (cycle != null)
            CreateLang.builder().add(cycle.statusLine().withStyle(cycle.state().colour())).forGoggles(tooltip, 1);
        for (MutableComponent line : contentLines())
            CreateLang.builder().add(line.withStyle(ChatFormatting.GRAY)).forGoggles(tooltip, 1);
        fittings.goggles(tooltip);
        return cycle != null || !tanks.isEmpty() || !slots.isEmpty();
    }

    /** One line per tank and per filled slot. */
    public List<MutableComponent> contentLines() {
        List<MutableComponent> lines = new ArrayList<>();
        for (Tank t : tanks)
            lines.add(Component.translatable(KEY + "line", Component.translatable(KEY + "part." + t.name), DisplayKit.tank(t.tank)));
        for (Slots s : slots)
            for (int i = 0; i < s.slots.getSlots(); i++) {
                ItemStack stack = s.slots.getStackInSlot(i);
                if (!stack.isEmpty())
                    lines.add(Component.translatable(KEY + "line", Component.translatable(KEY + "part." + s.name),
                        Component.translatable(KEY + "stack", stack.getCount(), stack.getHoverName())));
            }
        return lines;
    }

    public List<MutableComponent> statusLines() {
        return List.of(cycle == null ? DisplayKit.signal(comparatorSignal()) : cycle.statusLine());
    }
}
