package com.more_recipes.even_more_recipes.kinetic.wireless;

import com.simibubi.create.content.redstone.link.LinkBehaviour;
import com.simibubi.create.content.redstone.link.RedstoneLinkNetworkHandler.Frequency;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueBoxTransform;

import net.createmod.catnip.data.Couple;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * Create's redstone link frequency (two ghost item slots) on a Kinetic Transmitter or Receiver. Being a
 * {@link LinkBehaviour} (same behaviour type), Create's own code draws the slots, highlights them, sets them on click
 * ({@code LinkHandler}), copies them with a clipboard and renders the items, with no mixin. What it never does is join
 * Create's redstone link network: {@link #initialize}, {@link #unload} and {@link #setFrequency} are replaced, so
 * transmitters go into {@link WirelessNetwork} instead, and the behaviour transmits and hears no redstone.
 * <p>
 * The frequency fields are package-private in Create, so a new frequency is written through
 * {@link LinkBehaviour#read}, which parses both slots from NBT.
 */
public class WirelessLinkBehaviour extends LinkBehaviour {

    private final boolean transmitter;
    private final Runnable onChange;

    public WirelessLinkBehaviour(SmartBlockEntity be, boolean transmitter, Runnable onChange) {
        super(be, ValueBoxTransform.Dual.makeSlots(WirelessFrequencySlot::new));
        this.transmitter = transmitter;
        this.onChange = onChange;
    }

    /** With other frequency slots (the Ender Relay's, Quartz Q9); {@code transmitter} false keeps it out of {@link WirelessNetwork}. */
    public WirelessLinkBehaviour(SmartBlockEntity be, boolean transmitter, Runnable onChange,
                                 java.util.function.Function<Boolean, ? extends ValueBoxTransform.Dual> slots) {
        super(be, ValueBoxTransform.Dual.makeSlots(slots));
        this.transmitter = transmitter;
        this.onChange = onChange;
    }

    public Couple<Frequency> frequency() {
        return getNetworkKey();
    }

    @Override
    public void initialize() {
        Level level = getWorld();
        if (level.isClientSide)
            return;
        if (transmitter)
            WirelessNetwork.add(level, getNetworkKey(), getPos());
        onChange.run();
    }

    @Override
    public void unload() {
        Level level = getWorld();
        if (level == null || level.isClientSide)
            return;
        if (transmitter)
            WirelessNetwork.remove(level, getNetworkKey(), getPos());
    }

    @Override
    public void setFrequency(boolean first, ItemStack stack) {
        stack = stack.copy();
        stack.setCount(1);
        Couple<Frequency> key = getNetworkKey();
        ItemStack current = key.get(first).getStack();
        if (ItemStack.isSameItemSameComponents(stack, current))
            return;
        Level level = getWorld();
        if (transmitter)
            WirelessNetwork.remove(level, key, getPos());

        ItemStack firstStack = first ? stack : key.getFirst().getStack();
        ItemStack lastStack = first ? key.getSecond().getStack() : stack;
        HolderLookup.Provider registries = level.registryAccess();
        CompoundTag tag = new CompoundTag();
        tag.put("FrequencyFirst", firstStack.saveOptional(registries));
        tag.put("FrequencyLast", lastStack.saveOptional(registries));
        tag.putLong("LastKnownPosition", getPos().asLong());
        super.read(tag, registries, false);

        blockEntity.sendData();
        blockEntity.setChanged();
        if (level.isClientSide)
            return;
        if (transmitter)
            WirelessNetwork.add(level, getNetworkKey(), getPos());
        onChange.run();
    }

    // No redstone in or out.

    @Override
    public boolean isListening() {
        return false;
    }

    @Override
    public int getTransmittedStrength() {
        return 0;
    }

    @Override
    public void setReceivedStrength(int networkPower) {}

    @Override
    public void notifySignalChange() {}

    /** Both slots as a pair of plain stacks (for game tests and tools). */
    public void setFrequencies(ItemStack first, ItemStack last) {
        setFrequency(true, first);
        setFrequency(false, last);
    }
}
