package com.more_recipes.even_more_recipes.culinary.crops;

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

/** Farmers sell the Culinary seeds, one tier of crops per villager level; the Wandering Trader sells the rare ones. */
@EventBusSubscriber(modid = CreateEvenMoreRecipes.MODID)
public final class CulinaryTrades {

    private CulinaryTrades() {}

    private static VillagerTrades.ItemListing sell(int emeralds, Item item, int count, int maxTrades, int xp) {
        return new BasicItemListing(emeralds, new ItemStack(item, count), maxTrades, xp);
    }

    @SubscribeEvent
    public static void onVillagerTrades(VillagerTradesEvent event) {
        if (event.getType() != VillagerProfession.FARMER)
            return;
        var trades = event.getTrades();
        trades.get(1).add(sell(1, CulinaryCrops.LETTUCE.seed().get(), 6, 12, 2));
        trades.get(1).add(sell(1, CulinaryCrops.CUCUMBER.seed().get(), 6, 12, 2));
        trades.get(2).add(sell(1, CulinaryCrops.TOMATO.seed().get(), 6, 12, 5));
        trades.get(2).add(sell(1, CulinaryCrops.ONION.seed().get(), 6, 12, 5));
        trades.get(2).add(sell(1, CulinaryCrops.GARLIC.seed().get(), 6, 12, 5));
        trades.get(3).add(sell(1, CulinaryCrops.CORN.seed().get(), 6, 12, 10));
        trades.get(3).add(sell(1, CulinaryCrops.RICE.seed().get(), 6, 12, 10));
        trades.get(3).add(sell(2, CulinaryCrops.CHILI.seed().get(), 4, 12, 10));
        trades.get(4).add(sell(2, Perennials.TEA_CUTTINGS.get(), 2, 8, 15));
        trades.get(4).add(sell(2, Perennials.GRAPE_CUTTINGS.get(), 2, 8, 15));
        trades.get(4).add(sell(2, Perennials.CARDAMOM_CUTTINGS.get(), 2, 8, 15));
        trades.get(5).add(sell(3, CulinaryCrops.PEPPER.seed().get(), 4, 8, 30));
        trades.get(5).add(sell(4, CulinaryCrops.VANILLA.seed().get(), 2, 8, 30));
    }

    @SubscribeEvent
    public static void onWandererTrades(WandererTradesEvent event) {
        List<VillagerTrades.ItemListing> generic = event.getGenericTrades();
        generic.add(sell(2, CulinaryCrops.RICE.seed().get(), 6, 6, 1));
        generic.add(sell(3, Perennials.TEA_CUTTINGS.get(), 2, 6, 1));
        generic.add(sell(3, Perennials.CARDAMOM_CUTTINGS.get(), 2, 6, 1));
        generic.add(sell(4, CulinaryCrops.VANILLA.seed().get(), 2, 6, 1));
    }
}
