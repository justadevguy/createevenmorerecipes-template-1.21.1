package com.more_recipes.even_more_recipes.ore_processing;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.items.IItemHandler;

/**
 * Input matching shared by the machines whose recipes take a handful of counted item ingredients out of input slots
 * (Flotation Cell, Autoclave): each ingredient entry takes one item, so a repeated entry is a count.
 */
public final class ProcessingInputs {

    private ProcessingInputs() {}

    /** True if the slots hold every ingredient. */
    public static boolean matches(List<Ingredient> ingredients, IItemHandler items) {
        return plan(ingredients, items) != null;
    }

    /** Takes one run's items out of the slots (call after {@link #matches}). */
    public static void consume(List<Ingredient> ingredients, IItemHandler items) {
        int[] used = plan(ingredients, items);
        if (used == null)
            return;
        for (int slot = 0; slot < used.length; slot++)
            if (used[slot] > 0)
                items.extractItem(slot, used[slot], false);
    }

    /** How many items each slot gives to the ingredients, or null if some ingredient can't be satisfied. */
    private static int @Nullable [] plan(List<Ingredient> ingredients, IItemHandler items) {
        int slots = items.getSlots();
        int[] left = new int[slots];
        int[] used = new int[slots];
        for (int slot = 0; slot < slots; slot++)
            left[slot] = items.getStackInSlot(slot).getCount();
        for (Ingredient ingredient : ingredients) {
            int found = -1;
            for (int slot = 0; slot < slots && found < 0; slot++)
                if (left[slot] > 0 && ingredient.test(items.getStackInSlot(slot)))
                    found = slot;
            if (found < 0)
                return null;
            left[found]--;
            used[found]++;
        }
        return used;
    }
}
