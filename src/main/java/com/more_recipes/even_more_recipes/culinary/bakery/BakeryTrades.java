package com.more_recipes.even_more_recipes.culinary.bakery;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.BasicItemListing;
import net.neoforged.neoforge.event.village.VillagerTradesEvent;
import net.neoforged.neoforge.event.village.WandererTradesEvent;

/**
 * Bakery chat 5, baker trades: Farmers sell the cake toppings one tier per villager level and the Cake Knife at Master; the
 * Wandering Trader sells Sprinkles and Fondant Flowers. Toppings only (rank 4 ingredients, no frosting, no food, no metal): an
 * emerald price never lets a trade skip a machine of the food chain. Guide: {@code guide/systems/bakery.md}.
 */
@EventBusSubscriber(modid = CreateEvenMoreRecipes.MODID)
public final class BakeryTrades {

    private BakeryTrades() {}

    private static VillagerTrades.ItemListing sell(int emeralds, Item item, int count, int maxTrades, int xp) {
        return new BasicItemListing(emeralds, new ItemStack(item, count), maxTrades, xp);
    }

    @SubscribeEvent
    public static void onVillagerTrades(VillagerTradesEvent event) {
        if (event.getType() != VillagerProfession.FARMER)
            return;
        var trades = event.getTrades();
        trades.get(2).add(sell(1, BakeryFoods.SPRINKLES.get(), 8, 12, 5));
        trades.get(2).add(sell(1, BakeryFoods.CINNAMON_SUGAR.get(), 8, 12, 5));
        trades.get(3).add(sell(1, BakeryFoods.CANDIED_BERRY.get(), 6, 12, 10));
        trades.get(3).add(sell(2, BakeryFoods.CHOCOLATE_SHAVINGS.get(), 6, 12, 10));
        trades.get(4).add(sell(2, BakeryFoods.FONDANT_FLOWER.get(), 4, 8, 15));
        trades.get(4).add(sell(2, BakeryFoods.HONEYCOMB_CRUNCH.get(), 4, 8, 15));
        trades.get(5).add(sell(5, BakeryCakes.CAKE_KNIFE.get(), 1, 4, 30));
    }

    @SubscribeEvent
    public static void onWandererTrades(WandererTradesEvent event) {
        List<VillagerTrades.ItemListing> generic = event.getGenericTrades();
        generic.add(sell(2, BakeryFoods.SPRINKLES.get(), 8, 6, 1));
        generic.add(sell(3, BakeryFoods.FONDANT_FLOWER.get(), 4, 6, 1));
    }
}
