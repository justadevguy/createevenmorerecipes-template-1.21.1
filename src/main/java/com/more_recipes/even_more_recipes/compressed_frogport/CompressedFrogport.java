package com.more_recipes.even_more_recipes.compressed_frogport;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.simibubi.create.AllBlocks;

import net.minecraft.world.item.ItemStack;

/** Helpers shared by the frogport mixins (the mixin package can't hold helper classes). */
public final class CompressedFrogport {

    /** Reach in blocks. Create's frogport uses the {@code packagePortRange} server config (default 5). */
    public static final int RANGE = 16;

    /** Create's "is this a frogport item" check, also accepting the Compressed Frogport. */
    public static boolean isFrogportItem(Object entry, ItemStack stack, boolean original) {
        return original || entry == AllBlocks.PACKAGE_FROGPORT && stack.is(CreateEvenMoreRecipes.COMPRESSED_FROGPORT_ITEM.get());
    }

    /** Create's configured reach (boxed, as Create's config getter returns it), raised for the Compressed Frogport. */
    public static Object range(Object configValue, boolean compressed) {
        return compressed ? Math.max(RANGE, (Integer) configValue) : configValue;
    }

    private CompressedFrogport() {}
}
