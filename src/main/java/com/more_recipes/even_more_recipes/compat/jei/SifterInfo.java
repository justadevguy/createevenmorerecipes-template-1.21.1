package com.more_recipes.even_more_recipes.compat.jei;

import java.util.List;

import com.more_recipes.even_more_recipes.workshop.gravel.Gravels;
import com.more_recipes.even_more_recipes.workshop.sifter.Sifters;
import com.more_recipes.even_more_recipes.workshop.trip_hammer.TripHammers;

import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/**
 * JEI info pages of the Kinetic Sifter and its meshes ({@code createevenmorerecipes.info.workshop.sifter*}). The
 * numbers in that text are copied by hand from {@code tools/workshop/gen_sifter_recipes.py} and {@code Sifters}: update
 * them together.
 */
final class SifterInfo {

    private static final String KEY = "createevenmorerecipes.info.workshop.";

    static void register(IRecipeRegistration registration) {
        MeshUpkeepInfo.register(registration);
        registration.addItemStackInfo(List.of(Sifters.SIFTER.stack(), Sifters.COMPRESSED_SIFTER.stack()),
            Component.translatable(KEY + "sifter"), Component.translatable(KEY + "sifter_loot"),
            Component.translatable(KEY + "sifter_metals"), Component.translatable(KEY + "sifter_organics"),
            Component.translatable(KEY + "sifter_wet"), Component.translatable(KEY + "sifter_hot_wash"));
        registration.addItemStackInfo(Gravels.tabItems(), Component.translatable(KEY + "sifter_metals"));
        registration.addItemStackInfo(List.<ItemStack>of(Sifters.STRING_MESH.toStack(), Sifters.NETTING_MESH.toStack(),
            Sifters.IRON_MESH.toStack(), Sifters.BRONZE_MESH.toStack(), Sifters.CAST_IRON_MESH.toStack(), Sifters.STEEL_MESH.toStack(),
            Sifters.BLAZESTEEL_MESH.toStack(), Sifters.TITANIUM_MESH.toStack(), Sifters.CRYOSTEEL_MESH.toStack()),
            Component.translatable(KEY + "sifter_meshes"));
        registration.addItemStackInfo(List.<ItemStack>of(Sifters.TITANIUM_MESH.toStack(), Sifters.CRYOSTEEL_MESH.toStack()),
            Component.translatable(KEY + "sifter_meshes_high"));
        registration.addItemStackInfo(List.<ItemStack>of(Sifters.COARSE_MESH.toStack(), Sifters.FINE_MESH.toStack(),
            Sifters.MAGNETIC_MESH.toStack(), Sifters.SILK_MESH.toStack()), Component.translatable(KEY + "sifter_meshes_special"));
        registration.addItemStackInfo(List.<ItemStack>of(Sifters.STEEL_MESH.toStack(), Sifters.BLAZESTEEL_MESH.toStack(),
            TripHammers.STEEL_WIRE.toStack()), Component.translatable(KEY + "sifter_meshes_metal"));
    }

    private SifterInfo() {}
}
