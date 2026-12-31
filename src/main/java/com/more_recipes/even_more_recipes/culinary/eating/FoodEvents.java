package com.more_recipes.even_more_recipes.culinary.eating;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import com.more_recipes.even_more_recipes.culinary2.dining.Dining;
import com.more_recipes.even_more_recipes.culinary2.industrial.Industrial;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;

/**
 * Feeds every finished meal into {@link WellFed} and the Culinary II Food Journal and Balanced Diet ({@link #record}). The event carries a
 * copy of the item that was eaten. Feast blocks and the lunch boxes call {@link #record} themselves (they never finish a food item).
 */
@EventBusSubscriber(modid = CreateEvenMoreRecipes.MODID)
public final class FoodEvents {

    private FoodEvents() {}

    @SubscribeEvent
    public static void onFinished(LivingEntityUseItemEvent.Finish event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            record(player, event.getItem());
            Industrial.onEaten(player, event.getItem()); // a plated meal hands the plate back, dirty (Culinary II chat 6)
        }
    }

    /** One meal eaten: Well Fed first (it updates the recent-foods list), then the journal and the Balanced Diet. */
    public static void record(ServerPlayer player, ItemStack eaten) {
        WellFed.onEaten(player, eaten);
        Dining.onEaten(player, eaten);
    }
}
