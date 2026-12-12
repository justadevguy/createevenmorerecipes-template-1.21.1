package com.more_recipes.even_more_recipes.compat.jei.industry2;

import java.util.List;

import com.simibubi.create.compat.jei.category.CreateRecipeCategory;

import com.more_recipes.even_more_recipes.industry2.world.decor.WorldDecor;
import com.more_recipes.even_more_recipes.industry2.world.paver.AsphaltPavers;
import com.more_recipes.even_more_recipes.industry2.world.press.EnchantmentPresses;
import com.more_recipes.even_more_recipes.industry2.world.trap.CryogenicTraps;

import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

/** JEI categories, info pages and catalysts of Industry II holder C. */
public final class Industry2CJEI {

    private Industry2CJEI() {}

    public static void addCategories(List<CreateRecipeCategory<?>> categories) {
        categories.add(EnchantPressingCategory.create());
    }

    public static void registerRecipes(IRecipeRegistration registration) {
        info(registration, "cryogenic_trap", CryogenicTraps.CRYOGENIC_TRAP_ITEM.get());
        info(registration, "asphalt_paver", AsphaltPavers.ASPHALT_PAVER_ITEM.get());
        info(registration, "rolled_asphalt", AsphaltPavers.ROLLED_ASPHALT_ITEM.get());
        registration.addIngredientInfo(EnchantmentPresses.PRESS.stack(), VanillaTypes.ITEM_STACK,
            Component.translatable("jei.createevenmorerecipes.industry2.enchantment_press"));
        info(registration, "reinforced_steel_door", WorldDecor.REINFORCED_STEEL_DOOR_ITEM.get());
        info(registration, "steel_hatch", WorldDecor.STEEL_HATCH_ITEM.get());
        info(registration, "steel_pipe_rack", WorldDecor.STEEL_PIPE_RACK_ITEM.get());
        info(registration, "industrial_lamp", WorldDecor.INDUSTRIAL_LAMP_ITEM.get());
        info(registration, "hazard_stripe_block", WorldDecor.HAZARD_STRIPE_BLOCK_ITEM.get());
        info(registration, "steel_chimney", WorldDecor.STEEL_CHIMNEY_ITEM.get());
        info(registration, "steel_water_tower_tank", WorldDecor.STEEL_WATER_TOWER_TANK_ITEM.get());
    }

    private static void info(IRecipeRegistration registration, String id, ItemLike item) {
        registration.addIngredientInfo(new ItemStack(item), VanillaTypes.ITEM_STACK,
            Component.translatable("jei.createevenmorerecipes.industry2." + id));
    }

    public static void registerCatalysts(IRecipeCatalystRegistration registration) {
    }
}
