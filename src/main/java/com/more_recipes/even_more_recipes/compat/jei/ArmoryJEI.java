package com.more_recipes.even_more_recipes.compat.jei;

import java.util.List;

import com.more_recipes.even_more_recipes.tacz.armory.Armory;
import com.more_recipes.even_more_recipes.tacz.armory.ArmoryKind;
import com.simibubi.create.compat.jei.category.CreateRecipeCategory;

import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;

/** JEI of the Armory: a page per machine ({@link ArmoryCategory}) and info pages on tools, wear and the weapons. Numbers in the lang text are copied from the code. */
final class ArmoryJEI {

    private static final String KEY = "createevenmorerecipes.info.tacz_armory.";

    static void addCategories(List<CreateRecipeCategory<?>> categories) {
        for (ArmoryKind kind : ArmoryKind.values())
            categories.add(ArmoryCategory.create(kind));
    }

    static void registerRecipes(IRecipeRegistration registration) {
        registration.addItemStackInfo(List.of(Armory.machine(ArmoryKind.RIFLING_BENCH).stack(), Armory.machine(ArmoryKind.RECEIVER_MILL).stack()),
            Component.translatable(KEY + "tools"));
        registration.addItemStackInfo(List.of(Armory.machine(ArmoryKind.FORGE_FOLD_ANVIL).stack()), Component.translatable(KEY + "forge"));
        registration.addItemStackInfo(List.of(Armory.machine(ArmoryKind.FILLING_STATION).stack()), Component.translatable(KEY + "filling"));
    }

    private ArmoryJEI() {}
}
