package com.more_recipes.even_more_recipes.tacz.rockets;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.simibubi.create.content.processing.sequenced.SequencedAssemblyItem;

import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * TaCZ Rockets: the Rocket Mechanism (Thermal-gated: made from a Thermal Mechanism) and its parts, then the
 * rocket launchers and rockets. Guide: guide/systems/tacz.md "TaCZ Rockets".
 */
public final class Rockets {

    // --- Parts (Stage 1) ---
    public static final DeferredItem<Item> ROCKET_MOTOR =
        CreateEvenMoreRecipes.ITEMS.registerSimpleItem("rocket_motor");
    public static final DeferredItem<Item> WARHEAD_CASING =
        CreateEvenMoreRecipes.ITEMS.registerSimpleItem("warhead_casing");
    public static final DeferredItem<Item> ROCKET_MECHANISM =
        CreateEvenMoreRecipes.ITEMS.registerSimpleItem("rocket_mechanism");
    public static final DeferredItem<SequencedAssemblyItem> INCOMPLETE_ROCKET_MECHANISM =
        CreateEvenMoreRecipes.ITEMS.registerItem("incomplete_rocket_mechanism", SequencedAssemblyItem::new,
            new Item.Properties().stacksTo(1));
    public static final DeferredItem<Item> GUIDANCE_MODULE =
        CreateEvenMoreRecipes.ITEMS.registerSimpleItem("guidance_module");
    public static final DeferredItem<Item> BOMBLET_DISPENSER =
        CreateEvenMoreRecipes.ITEMS.registerSimpleItem("bomblet_dispenser");

    private Rockets() {}

    public static void init() {}

    public static List<DeferredItem<? extends Item>> tabItems() {
        return List.of(
            ROCKET_MOTOR,
            WARHEAD_CASING,
            ROCKET_MECHANISM,
            GUIDANCE_MODULE,
            BOMBLET_DISPENSER);
    }
}
