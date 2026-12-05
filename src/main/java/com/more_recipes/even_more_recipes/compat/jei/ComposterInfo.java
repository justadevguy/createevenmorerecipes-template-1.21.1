package com.more_recipes.even_more_recipes.compat.jei;

import com.more_recipes.even_more_recipes.workshop.WorkshopFluids;
import com.more_recipes.even_more_recipes.workshop.composter.ComposterDrums;

import mezz.jei.api.neoforge.NeoForgeTypes;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * JEI info pages of the Composter Drums, Rich Compost, Composted Soil, Peat and Biogas
 * ({@code createevenmorerecipes.info.workshop.composter_*}). The numbers in that text are copied by hand from
 * {@code ComposterDrumBlockEntity}, {@code RichCompostItem}, {@code GrowingBlocks} and {@code ComposterDrums.commonSetup}.
 */
final class ComposterInfo {

    private static final String KEY = "createevenmorerecipes.info.workshop.";

    static void register(IRecipeRegistration registration) {
        registration.addItemStackInfo(ComposterDrums.DRUM.stack(), Component.translatable(KEY + "composter_drum"));
        registration.addItemStackInfo(ComposterDrums.COMPRESSED_DRUM.stack(), Component.translatable(KEY + "composter_drum"));
        registration.addItemStackInfo(new ItemStack(Items.COMPOSTER), Component.translatable(KEY + "composter_drum"));
        registration.addItemStackInfo(new ItemStack(ComposterDrums.RICH_COMPOST.get()), Component.translatable(KEY + "rich_compost"));
        registration.addItemStackInfo(ComposterDrums.COMPOSTED_SOIL_ITEM.toStack(), Component.translatable(KEY + "composted_soil"));
        registration.addItemStackInfo(ComposterDrums.PEAT_ITEM.toStack(), Component.translatable(KEY + "peat"));
        registration.addItemStackInfo(ComposterDrums.DRIED_PEAT_ITEM.toStack(), Component.translatable(KEY + "dried_peat"));
        registration.addIngredientInfo(new FluidStack(WorkshopFluids.BIOGAS.source().get(), 1000), NeoForgeTypes.FLUID_STACK,
            Component.translatable(KEY + "biogas"));
    }

    private ComposterInfo() {}
}
