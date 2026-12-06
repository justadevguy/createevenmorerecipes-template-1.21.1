package com.more_recipes.even_more_recipes.compat.jei;

import mezz.jei.api.registration.IRecipeRegistration;

/**
 * JEI "info" pages of the Infrastructure update ({@code createevenmorerecipes.info.infrastructure.<id>}). The numbers in
 * that text (ranges, rates, capacities, bonuses) are copied by hand from the stage classes: update both together.
 * Each stage adds its lines under its own comment (keep the blank line after it), using its own holder's fields.
 */
final class InfrastructureInfo {

    static final String KEY = "createevenmorerecipes.info.infrastructure.";

    static void register(IRecipeRegistration registration) {
        // I1 Bronze Casing

        // I2 Fluid Instruments
        InstrumentsInfo.register(registration);

        // I3 Water Devices
        registration.addItemStackInfo(com.more_recipes.even_more_recipes.infrastructure.water.WaterDevices.FAUCET_ITEM.toStack(),
            net.minecraft.network.chat.Component.translatable(KEY + "faucet"));
        registration.addItemStackInfo(com.more_recipes.even_more_recipes.infrastructure.water.WaterDevices.SPRINKLER_ITEM.toStack(),
            net.minecraft.network.chat.Component.translatable(KEY + "sprinkler"));
        registration.addItemStackInfo(com.more_recipes.even_more_recipes.infrastructure.water.WaterDevices.STEEL_SPRINKLER_ITEM.toStack(),
            net.minecraft.network.chat.Component.translatable(KEY + "steel_sprinkler"));
        registration.addItemStackInfo(com.more_recipes.even_more_recipes.infrastructure.water.WaterDevices.FIRE_HYDRANT_ITEM.toStack(),
            net.minecraft.network.chat.Component.translatable(KEY + "fire_hydrant"));

        // I4 Signals
        SignalsInfo.register(registration);

        // I5 Cast Iron Utilities
        UtilitiesInfo.register(registration);

        // I6 Heavy Steel
        registration.addItemStackInfo(com.more_recipes.even_more_recipes.infrastructure.heavy.HeavySteel.BLAST_DOOR_ITEM.toStack(), net.minecraft.network.chat.Component.translatable(KEY + "blast_door"));
        registration.addItemStackInfo(com.more_recipes.even_more_recipes.infrastructure.heavy.HeavySteel.STEEL_SCAFFOLDING_ITEM.toStack(), net.minecraft.network.chat.Component.translatable(KEY + "steel_scaffolding"));
        registration.addItemStackInfo(com.more_recipes.even_more_recipes.infrastructure.heavy.HeavySteel.WEIGHBRIDGE_ITEM.toStack(), net.minecraft.network.chat.Component.translatable(KEY + "weighbridge"));

        // I7 Storage
        InfraStorageInfo.register(registration);

        // I8 Smokestacks
        registration.addItemStackInfo(com.more_recipes.even_more_recipes.infrastructure.smokestack.Smokestacks.SMOKESTACK_ITEM.toStack(),
            net.minecraft.network.chat.Component.translatable(KEY + "smokestack"));
        registration.addItemStackInfo(com.more_recipes.even_more_recipes.infrastructure.smokestack.Smokestacks.COMPRESSED_SMOKESTACK_ITEM.toStack(),
            net.minecraft.network.chat.Component.translatable(KEY + "compressed_smokestack"));

        // I9 Classic Decor (Bronze, Cast Iron)

        // I10 Modern Decor (Steel, paint)

        // I11 Fabrication routes

        // I12 Advancements

        // I13 Ponder

        // I14 Mixin hooks (Opus)

    }

    private InfrastructureInfo() {}
}
