package com.more_recipes.even_more_recipes.linkkit;

import net.minecraft.util.Mth;

/**
 * Two end blocks joined by a line (hose, pipe, cable).
 *
 * @param rate     fluid: mB a tick; items: items every {@link LinkEndBlockEntity#ITEM_INTERVAL} ticks; redstone: unused
 * @param range    longest distance between the ends, in blocks
 * @param perItem  blocks one line item covers
 * @param colour   0xRRGGBB of the hanging line, or -1 for one nobody sees (buried)
 */
public record LinkSpec(Carries carries, int rate, int range, int perItem, int colour) {

    public enum Carries { FLUID, ITEMS, REDSTONE }

    public int linesFor(double distance) {
        return Math.max(1, Mth.ceil(distance / perItem));
    }
}
