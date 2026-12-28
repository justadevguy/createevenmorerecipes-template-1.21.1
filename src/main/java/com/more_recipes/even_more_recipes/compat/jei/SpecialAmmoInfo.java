package com.more_recipes.even_more_recipes.compat.jei;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.tacz.specialammo.GeneratedRounds;
import com.tacz.guns.api.TimelessAPI;
import com.tacz.guns.api.item.builder.AmmoItemBuilder;

import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

/** One JEI info page per kind of special round, on every caliber of it. */
final class SpecialAmmoInfo {

    static void register(IRecipeRegistration registration) {
        for (String type : GeneratedRounds.ROUNDS.keySet()) {
            List<ItemStack> rounds = GeneratedRounds.CALIBERS.stream().sorted()
                .map(caliber -> ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, type + "_" + caliber))
                .filter(id -> TimelessAPI.getCommonAmmoIndex(id).isPresent())
                .map(id -> AmmoItemBuilder.create().setId(id).build())
                .toList();
            if (!rounds.isEmpty())
                registration.addItemStackInfo(rounds, Component.translatable(CreateEvenMoreRecipes.MODID + ".info.ammo." + type));
        }
    }

    private SpecialAmmoInfo() {}
}
