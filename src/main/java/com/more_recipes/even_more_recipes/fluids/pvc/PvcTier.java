package com.more_recipes.even_more_recipes.fluids.pvc;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.tiered_fluids.FluidSet;
import com.more_recipes.even_more_recipes.tiered_fluids.FluidTier;

import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Fluid Expansion F5p: the PVC fluid tier (grade 0.5, no steam engine, no Compressed version). Corrosion resistant,
 * melts above 400 K (see FluidDecay). Its blocks are the usual FluidSet: tank, pipe (plus encased and glass forms),
 * pump, smart pipe and valve.
 */
public final class PvcTier {

    public static final FluidSet FLUIDS = new FluidSet(FluidTier.PVC, CreateEvenMoreRecipes.BLOCKS,
        CreateEvenMoreRecipes.ITEMS, CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES);

    private PvcTier() {}

    /** Mod constructor: loading the class registers the set. */
    public static void init() {}

    public static List<ItemStack> tabItems() {
        List<ItemStack> stacks = new ArrayList<>();
        for (DeferredItem<?> item : FLUIDS.items())
            stacks.add(new ItemStack(item.get()));
        return stacks;
    }
}
