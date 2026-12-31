package com.more_recipes.even_more_recipes.compat.jei;

import com.more_recipes.even_more_recipes.travel.Travel;

import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

/** JEI info pages for Fast Travel. Numbers: SeatTier, BoardingStationBlockEntity, CableMath, CableRoute, CarrierTier, GliderItem, JetpackItem, Waterways, Wearables, GrapplingHookItem. */
public final class TravelInfo {

    private TravelInfo() {}

    public static void register(IRecipeRegistration reg) {
        for (var item : Travel.tabItems())
            add(reg, item.get(), item.getId().getPath());
    }

    private static void add(IRecipeRegistration reg, ItemLike item, String key) {
        reg.addIngredientInfo(new ItemStack(item), VanillaTypes.ITEM_STACK,
            Component.translatable("createevenmorerecipes.info.travel." + key));
    }
}
