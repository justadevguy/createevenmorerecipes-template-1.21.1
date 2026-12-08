package com.more_recipes.even_more_recipes.quartz.ender;

import net.minecraft.world.item.ItemStack;

/**
 * The Ender Amplifier (Quartz Q9): an item right-clicked onto a Kinetic Receiver. The receiver stores it as a flag,
 * drops it when broken and hears transmitters up to {@link #RANGE} blocks away instead of
 * {@code WirelessNetwork.RANGE} (see {@code KineticReceiverBlockEntity#range}). Only the receiver measures the
 * distance, so transmitters need nothing.
 */
public final class EnderAmplifier {
    /** The fitted receiver's hearing range, in blocks. */
    public static final int RANGE = 1024;

    private EnderAmplifier() {}

    public static boolean matches(ItemStack stack) {
        return stack.is(Ender.ENDER_AMPLIFIER.get());
    }

    public static ItemStack stack() {
        return Ender.ENDER_AMPLIFIER.toStack();
    }
}
