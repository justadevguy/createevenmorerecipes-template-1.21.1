package com.more_recipes.even_more_recipes.quartz.verdant;

import net.minecraft.world.item.ItemStack;

/**
 * The Verdant Nozzle (Quartz Q10): an item right-clicked onto an Irrigation Sprinkler. The sprinkler stores it as a
 * flag, drops it when broken and reads the numbers below (see {@code IrrigationSprinklerBlockEntity#radius()} and
 * {@code #randomTicksFor}).
 */
public final class VerdantNozzle {
    /** The sprinkler's radius cap with the nozzle (7 without). */
    public static final int MAX_RADIUS = 9;
    /** Random ticks added to every pass. */
    public static final int EXTRA_RANDOM_TICKS = 4;

    private VerdantNozzle() {}

    public static boolean matches(ItemStack stack) {
        return stack.is(Verdant.VERDANT_NOZZLE.get());
    }

    public static ItemStack stack() {
        return Verdant.VERDANT_NOZZLE.toStack();
    }
}
