package com.more_recipes.even_more_recipes.fitting;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import net.neoforged.neoforge.registries.DeferredItem;

/** Table lines written by tools/tables/gen_fittings.py: never edit them by hand, add an entry to tools/tables/fittings_table.py instead. */
public final class GeneratedFittings {

    /** Every table fitting, for the creative tab. */
    public static final List<DeferredItem<FittingItem>> ITEMS = new ArrayList<>();

    private GeneratedFittings() {}

    /** Registers everything; called once by {@link Fittings#register}. */
    static void init() {
        // <table>
        // </table>
    }

    /** {@code uses} 0: it never wears out. */
    private static void fitting(String id, String slot, int uses, float speed, float yield, boolean required, String... machines) {
        if (required)
            Fittings.require(slot, machines);
        ITEMS.add(CreateEvenMoreRecipes.ITEMS.registerItem(id, props -> new FittingItem(
            uses > 0 ? props.durability(uses) : props.stacksTo(16), slot, speed, yield, Set.of(machines))));
    }
}
