package com.more_recipes.even_more_recipes.culinary2.orchard;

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

/** Fruit tree saplings are sold, never found: farmers at level 4 (Olive, Peach) and 5 (Lemon, Orange), the Wandering Trader (Lemon, Orange). */
@EventBusSubscriber(modid = CreateEvenMoreRecipes.MODID)
public final class OrchardTrades {

    private OrchardTrades() {}

    private static VillagerTrades.ItemListing sell(int emeralds, Item item, int maxTrades, int xp) {
        return new BasicItemListing(emeralds, new ItemStack(item, 1), maxTrades, xp);
    }

    @SubscribeEvent
    public static void onVillagerTrades(VillagerTradesEvent event) {
        if (event.getType() != VillagerProfession.FARMER)
            return;
        var trades = event.getTrades();
        trades.get(4).add(sell(4, OrchardTrees.OLIVE.saplingItem().get(), 4, 15));
        trades.get(4).add(sell(4, OrchardTrees.PEACH.saplingItem().get(), 4, 15));
        trades.get(5).add(sell(5, OrchardTrees.LEMON.saplingItem().get(), 3, 30));
        trades.get(5).add(sell(5, OrchardTrees.ORANGE.saplingItem().get(), 3, 30));
    }

    @SubscribeEvent
    public static void onWandererTrades(WandererTradesEvent event) {
        List<VillagerTrades.ItemListing> generic = event.getGenericTrades();
        generic.add(sell(6, OrchardTrees.LEMON.saplingItem().get(), 2, 1));
        generic.add(sell(6, OrchardTrees.ORANGE.saplingItem().get(), 2, 1));
    }
}
