package com.more_recipes.even_more_recipes.culinary2.dining;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;

/**
 * Hub of Culinary II chat 5, Dining and Feasts: six placeable Feasts ({@link Feasts}, servings in {@link FeastFoods}), the Lunch Box,
 * Thermos and Picnic Basket ({@link Packed}), the Food Journal and Chef's Hat ({@link FoodJournal}) and the Balanced Diet
 * ({@link BalancedDiet}, {@link FoodGroup}). Client side (tooltips, HUD, journal screen): {@code dining/client/DiningClient}.
 * Everything here is event driven: no block entity, no ticking item, no per-tick scan. Guide: {@code guide/systems/culinary-2.md}.
 */
public final class Dining {

    private Dining() {}

    public static void init() {
        FeastFoods.init();
        Feasts.init();
        Packed.init();
        FoodJournal.init();
    }

    /** In {@code commonSetup}'s {@code enqueueWork}. */
    public static void commonSetup() {
        Feasts.commonSetup();
    }

    public static void register(IEventBus modEventBus) {
        FoodJournal.register(modEventBus);
        BalancedDiet.register(modEventBus);
    }

    /** From {@code FoodEvents.record}, after Well Fed: the Food Journal and the Balanced Diet see every finished food. */
    public static void onEaten(ServerPlayer player, ItemStack eaten) {
        FoodJournal.onEaten(player, eaten);
        BalancedDiet.onEaten(player, eaten);
    }

    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>(Feasts.tabItems());
        items.addAll(FeastFoods.tabItems());
        items.addAll(Packed.tabItems());
        items.addAll(FoodJournal.tabItems());
        return items;
    }
}
