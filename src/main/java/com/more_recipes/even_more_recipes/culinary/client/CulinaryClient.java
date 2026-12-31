package com.more_recipes.even_more_recipes.culinary.client;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.culinary.eating.FoodTier;
import com.more_recipes.even_more_recipes.culinary.eating.WellFed;

import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.food.FoodProperties;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

/** Client side of the Culinary update: the tier line on every food's tooltip. */
@EventBusSubscriber(modid = CreateEvenMoreRecipes.MODID, value = Dist.CLIENT)
public final class CulinaryClient {

    private CulinaryClient() {}

    @SubscribeEvent
    public static void onTooltip(ItemTooltipEvent event) {
        if (!WellFed.counts(event.getItemStack()))
            return;
        FoodProperties food = event.getItemStack().get(DataComponents.FOOD);
        FoodTier tier = FoodTier.of(food);
        event.getToolTip().add(Component.translatable(tier.langKey()).withStyle(ChatFormatting.GOLD)
            .append(Component.translatable("createevenmorerecipes.food_tier.hint").withStyle(ChatFormatting.DARK_GRAY)));
    }
}
