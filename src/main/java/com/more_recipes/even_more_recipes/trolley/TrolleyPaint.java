package com.more_recipes.even_more_recipes.trolley;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.DyedItemColor;

/**
 * The paint of a trolley: the vanilla {@code dyed_color} component holding the RGB of one of the 16 dyes (set by the
 * {@link TrolleyPainterBlock}, drawn as a band round the cargo body by {@code TrolleyClient}'s item colour handler, read by the
 * {@link ColourSorterBlockEntity}). A trolley with another RGB (some other mod dyed it) counts as unpainted for the sorter.
 */
public final class TrolleyPaint {

    private TrolleyPaint() {}

    /** The RGB (no alpha) the painter writes for a dye. */
    public static int rgb(DyeColor dye) {
        return dye.getTextureDiffuseColor() & 0xFFFFFF;
    }

    /** Paints a trolley; the vanilla tooltip line is hidden (the trolley's own tooltip names the colour). */
    public static void paint(ItemStack trolley, DyeColor dye) {
        trolley.set(DataComponents.DYED_COLOR, new DyedItemColor(rgb(dye), false));
    }

    public static void clear(ItemStack trolley) {
        trolley.remove(DataComponents.DYED_COLOR);
    }

    /** The dye colour of a painted trolley, or null (unpainted, or a colour that is none of the 16 dyes). */
    public static DyeColor dyeOf(ItemStack trolley) {
        DyedItemColor colour = trolley.get(DataComponents.DYED_COLOR);
        if (colour == null)
            return null;
        int rgb = colour.rgb() & 0xFFFFFF;
        for (DyeColor dye : DyeColor.values())
            if (rgb(dye) == rgb)
                return dye;
        return null;
    }
}
