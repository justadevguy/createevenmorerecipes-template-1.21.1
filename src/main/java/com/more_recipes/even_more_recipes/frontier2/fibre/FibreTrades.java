package com.more_recipes.even_more_recipes.frontier2.fibre;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.BasicItemListing;
import net.neoforged.neoforge.event.village.VillagerTradesEvent;

/** Farmers sell Flax Seeds at level 1 and Hemp Seeds at level 2 (the other way to the first seed is tall grass, see {@code CulinarySeedsLootModifier}). */
@EventBusSubscriber(modid = CreateEvenMoreRecipes.MODID)
public final class FibreTrades {

    private FibreTrades() {}

    @SubscribeEvent
    public static void onVillagerTrades(VillagerTradesEvent event) {
        if (event.getType() != VillagerProfession.FARMER)
            return;
        var trades = event.getTrades();
        trades.get(1).add(new BasicItemListing(1, new ItemStack(FibreCrops.FLAX.seed().get(), 6), 12, 2));
        trades.get(2).add(new BasicItemListing(1, new ItemStack(FibreCrops.HEMP.seed().get(), 6), 12, 5));
    }
}
