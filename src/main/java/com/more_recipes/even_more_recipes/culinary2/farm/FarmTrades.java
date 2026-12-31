package com.more_recipes.even_more_recipes.culinary2.farm;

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

/** Farmers sell the Culinary II seeds and cuttings one tier per villager level; the Wandering Trader sells ginger and sesame. */
@EventBusSubscriber(modid = CreateEvenMoreRecipes.MODID)
public final class FarmTrades {

    private FarmTrades() {}

    private static VillagerTrades.ItemListing sell(int emeralds, Item item, int count, int maxTrades, int xp) {
        return new BasicItemListing(emeralds, new ItemStack(item, count), maxTrades, xp);
    }

    @SubscribeEvent
    public static void onVillagerTrades(VillagerTradesEvent event) {
        if (event.getType() != VillagerProfession.FARMER)
            return;
        var trades = event.getTrades();
        trades.get(1).add(sell(1, FarmCrops.CABBAGE.seed().get(), 6, 12, 2));
        trades.get(1).add(sell(1, FarmCrops.SPINACH.seed().get(), 6, 12, 2));
        trades.get(2).add(sell(1, FarmCrops.ZUCCHINI.seed().get(), 6, 12, 5));
        trades.get(2).add(sell(1, FarmCrops.BELL_PEPPER.seed().get(), 6, 12, 5));
        trades.get(2).add(sell(1, FarmCrops.SWEET_POTATO.seed().get(), 6, 12, 5));
        trades.get(3).add(sell(1, FarmCrops.EGGPLANT.seed().get(), 6, 12, 10));
        trades.get(3).add(sell(1, FarmCrops.PEANUT.seed().get(), 6, 12, 10));
        trades.get(3).add(sell(1, FarmCrops.SOYBEAN.seed().get(), 6, 12, 10));
        trades.get(3).add(sell(2, FarmBushes.BASIL.cuttings().get(), 2, 8, 10));
        trades.get(3).add(sell(2, FarmBushes.MINT.cuttings().get(), 2, 8, 10));
        trades.get(4).add(sell(2, FarmBushes.STRAWBERRY.cuttings().get(), 2, 8, 15));
        trades.get(4).add(sell(2, FarmBushes.BLUEBERRY.cuttings().get(), 2, 8, 15));
        trades.get(4).add(sell(2, FarmBushes.RASPBERRY.cuttings().get(), 2, 8, 15));
        trades.get(4).add(sell(2, FarmBushes.ROSEMARY.cuttings().get(), 2, 8, 15));
        trades.get(4).add(sell(2, FarmBushes.THYME.cuttings().get(), 2, 8, 15));
        trades.get(5).add(sell(3, FarmCrops.GINGER.seed().get(), 4, 8, 30));
        trades.get(5).add(sell(3, FarmCrops.SESAME.seed().get(), 4, 8, 30));
    }

    @SubscribeEvent
    public static void onWandererTrades(WandererTradesEvent event) {
        List<VillagerTrades.ItemListing> generic = event.getGenericTrades();
        generic.add(sell(3, FarmCrops.GINGER.seed().get(), 4, 6, 1));
        generic.add(sell(3, FarmCrops.SESAME.seed().get(), 4, 6, 1));
    }
}
