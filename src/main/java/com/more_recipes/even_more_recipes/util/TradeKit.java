package com.more_recipes.even_more_recipes.util;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.common.BasicItemListing;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.village.VillagerTradesEvent;
import net.neoforged.neoforge.event.village.WandererTradesEvent;

/** Villager and wandering trader offers in one line each; the crop and treasure tables write theirs. */
public final class TradeKit {

    /** Who: a villager profession id, or this for the wandering trader. */
    public static final String WANDERER = "wanderer";

    private record Offer(String who, int level, Supplier<VillagerTrades.ItemListing> listing) {}

    private static final List<Offer> OFFERS = new ArrayList<>();

    private TradeKit() {}

    /** They sell {@code count} of the item for emeralds. Level 1 to 5 (for the wandering trader 2 is his rare offer). */
    public static void sells(String who, int level, String item, int count, int emeralds) {
        OFFERS.add(new Offer(who, level, () -> new BasicItemListing(emeralds, stack(item, count), 8, 2 + level * 4)));
    }

    /** They buy {@code count} of the item for emeralds. */
    public static void buys(String who, int level, String item, int count, int emeralds) {
        OFFERS.add(new Offer(who, level, () -> new BasicItemListing(stack(item, count), new ItemStack(Items.EMERALD, emeralds), 8, 2 + level * 4, 0.05f)));
    }

    private static ItemStack stack(String item, int count) {
        return new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.parse(item)), count);
    }

    public static void init() {
        NeoForge.EVENT_BUS.addListener(TradeKit::villagers);
        NeoForge.EVENT_BUS.addListener(TradeKit::wanderer);
    }

    private static void villagers(VillagerTradesEvent event) {
        String who = BuiltInRegistries.VILLAGER_PROFESSION.getKey(event.getType()).toString();
        for (Offer offer : OFFERS)
            if (offer.who.equals(who))
                event.getTrades().get(offer.level).add(offer.listing.get());
    }

    private static void wanderer(WandererTradesEvent event) {
        for (Offer offer : OFFERS)
            if (offer.who.equals(WANDERER))
                (offer.level > 1 ? event.getRareTrades() : event.getGenericTrades()).add(offer.listing.get());
    }
}
