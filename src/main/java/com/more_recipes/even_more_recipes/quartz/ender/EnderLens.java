package com.more_recipes.even_more_recipes.quartz.ender;

import net.minecraft.world.item.ItemStack;

/**
 * The Ender Lens (Quartz Q9): an item right-clicked onto an Item Vacuum of any tier. The vacuum stores it as a flag,
 * drops it when broken and adds {@link #EXTRA_RADIUS} blocks to its reach (see {@code ItemVacuumBlockEntity#radiusFor}).
 */
public final class EnderLens {
    /** Blocks added to the vacuum's pull radius while it runs. */
    public static final int EXTRA_RADIUS = 2;

    private EnderLens() {}

    public static boolean matches(ItemStack stack) {
        return stack.is(Ender.ENDER_LENS.get());
    }

    public static ItemStack stack() {
        return Ender.ENDER_LENS.toStack();
    }
}
