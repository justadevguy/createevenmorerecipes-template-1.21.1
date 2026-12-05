package com.more_recipes.even_more_recipes.compat.jei;

import com.more_recipes.even_more_recipes.workshop.honey.HoneyExtractors;

import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * JEI info pages of the Honey Extractor and the Apiary Frames ({@code createevenmorerecipes.info.workshop.honey_*}).
 * The numbers in that text are copied by hand from {@code HoneyExtractorBlockEntity} and {@code HiveSweetening}.
 */
final class HoneyInfo {

    private static final String KEY = "createevenmorerecipes.info.workshop.";

    static void register(IRecipeRegistration registration) {
        registration.addItemStackInfo(new ItemStack(HoneyExtractors.APIARY_FRAME.get()), Component.translatable(KEY + "apiary_frame"));
        registration.addItemStackInfo(new ItemStack(HoneyExtractors.FULL_APIARY_FRAME.get()), Component.translatable(KEY + "full_apiary_frame"));
        registration.addItemStackInfo(HoneyExtractors.EXTRACTOR.stack(), Component.translatable(KEY + "honey_extractor"));
        registration.addItemStackInfo(new ItemStack(Items.BEEHIVE), Component.translatable(KEY + "beehive"));
        registration.addItemStackInfo(new ItemStack(Items.BEE_NEST), Component.translatable(KEY + "beehive"));
    }

    private HoneyInfo() {}
}
