package com.more_recipes.even_more_recipes.quartz.ember;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Quartz Q11, Ember: the Ember Lining (mid, fitted to a Create Blaze Burner) and the Ember Core (end, fitted to an
 * Extreme Blaze Burner). Both halve the fuel a burner burns; see {@link EmberLining}. Guide:
 * {@code guide/systems/quartz.md}. Loading the class (from {@link #init()}) registers the items and the loot
 * modifier; {@link #register(IEventBus)} adds the attachment type.
 */
public final class Ember {

    /** Right-click a Create Blaze Burner: its solid fuel lasts twice as long. */
    public static final DeferredItem<Item> EMBER_LINING = CreateEvenMoreRecipes.ITEMS.registerSimpleItem(
        "ember_lining", new Item.Properties().stacksTo(16).fireResistant());

    /** Right-click an Extreme Blaze Burner: its fuel lasts twice as long while Ultra-heated. */
    public static final DeferredItem<Item> EMBER_CORE = CreateEvenMoreRecipes.ITEMS.registerSimpleItem(
        "ember_core", new Item.Properties().stacksTo(16).fireResistant());

    static {
        CreateEvenMoreRecipes.LOOT_MODIFIERS.register("ember_fittings", () -> EmberLootModifier.CODEC);
    }

    private Ember() {}

    public static void init() {}

    public static void register(IEventBus modEventBus) {
        EmberLining.register(modEventBus);
    }

    public static List<ItemStack> tabItems() {
        return List.of(EMBER_LINING.toStack(), EMBER_CORE.toStack());
    }
}
