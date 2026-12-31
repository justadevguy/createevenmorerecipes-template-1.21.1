package com.more_recipes.even_more_recipes.compat.jei;

import com.more_recipes.even_more_recipes.workshop.vacuum.ItemVacuums;

import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;

/**
 * JEI "info" pages of the Andesite, Brass and Galvanized Item Vacuums ({@code createevenmorerecipes.info.workshop.*}). The
 * numbers in that text (radius 2 blocks at 16 RPM to 8 at 256 RPM, Galvanized 3 to 12, Compressed 4 to 16, 8 RPM minimum, 9 slots (18
 * Galvanized, 27 Compressed), 3 XP per nugget, 1 item or 8 / 16 stacks per tick, 2 / 4 / 6 / 12 SU per RPM, magnet reach 2.5 / 4, moving RPM 64 with radius 3.2 / 4.8 / 6.4) are copied by hand from
 * {@code VacuumTier} and {@code ItemVacuumBlockEntity}: update both together.
 */
final class VacuumInfo {

    static void register(IRecipeRegistration registration) {
        registration.addItemStackInfo(ItemVacuums.ANDESITE.stack(), Component.translatable("createevenmorerecipes.info.workshop.andesite_item_vacuum"));
        registration.addItemStackInfo(ItemVacuums.BRASS.stack(), Component.translatable("createevenmorerecipes.info.workshop.brass_item_vacuum"));
        registration.addItemStackInfo(ItemVacuums.CALLOY.stack(), Component.translatable("createevenmorerecipes.info.workshop.calloy_item_vacuum"));
        registration.addItemStackInfo(ItemVacuums.GALVANIZED.stack(), Component.translatable("createevenmorerecipes.info.workshop.galvanized_item_vacuum"));
        registration.addItemStackInfo(ItemVacuums.COMPRESSED.stack(), Component.translatable("createevenmorerecipes.info.workshop.compressed_item_vacuum"));
    }

    private VacuumInfo() {}
}
