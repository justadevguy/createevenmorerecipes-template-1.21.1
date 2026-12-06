package com.more_recipes.even_more_recipes.compat.jei;

import com.more_recipes.even_more_recipes.workshop.vacuum.ItemVacuums;

import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;

/**
 * JEI "info" pages of the Andesite, Brass and Galvanized Item Vacuums ({@code createevenmorerecipes.info.workshop.*}). The
 * numbers in that text (radius 2 blocks at 16 RPM to 8 at 256 RPM, Galvanized 3 to 12, 8 RPM minimum, 9 slots (18
 * Galvanized), 3 XP per nugget, 1 item or 8 stacks per tick, 2 / 4 / 6 SU per RPM) are copied by hand from
 * {@code VacuumTier} and {@code ItemVacuumBlockEntity}: update both together.
 */
final class VacuumInfo {

    static void register(IRecipeRegistration registration) {
        registration.addItemStackInfo(ItemVacuums.ANDESITE.stack(), Component.translatable("createevenmorerecipes.info.workshop.andesite_item_vacuum"));
        registration.addItemStackInfo(ItemVacuums.BRASS.stack(), Component.translatable("createevenmorerecipes.info.workshop.brass_item_vacuum"));
        registration.addItemStackInfo(ItemVacuums.GALVANIZED.stack(), Component.translatable("createevenmorerecipes.info.workshop.galvanized_item_vacuum"));
    }

    private VacuumInfo() {}
}
