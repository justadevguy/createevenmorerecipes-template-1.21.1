package com.more_recipes.even_more_recipes.compat.jei;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.tacz.guns.GeneratedGunMods;
import com.more_recipes.even_more_recipes.tacz.guns.GeneratedGuns;
import com.tacz.guns.api.TimelessAPI;
import com.tacz.guns.api.item.builder.AttachmentItemBuilder;
import com.tacz.guns.api.item.builder.GunItemBuilder;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/** JEI info pages of the guns and attachments of guns_table.py and gun_mods_table.py. */
final class GunsInfo {
    static void register(IRecipeRegistration registration) {
        info(registration, guns(GeneratedGuns.PLAIN), "new_models");
        for (String gun : GeneratedGuns.SPECIAL)
            info(registration, guns(List.of(gun)), gun);
        info(registration, GeneratedGuns.ATTACHMENTS.stream().map(GunsInfo::id)
            .filter(id -> TimelessAPI.getCommonAttachmentIndex(id).isPresent())
            .map(id -> AttachmentItemBuilder.create().setId(id).build())
            .toList(), "attachments");
        GeneratedGunMods.PAGES.forEach((page, names) -> info(registration, names.stream().map(GunsInfo::id)
            .filter(id -> TimelessAPI.getCommonAttachmentIndex(id).isPresent())
            .map(id -> AttachmentItemBuilder.create().setId(id).build())
            .toList(), "mods." + page));
    }

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, path);
    }

    private static List<ItemStack> guns(List<String> names) {
        return names.stream().map(GunsInfo::id)
            .filter(id -> TimelessAPI.getCommonGunIndex(id).isPresent())
            .map(id -> GunItemBuilder.create().setId(id).build())
            .toList();
    }

    private static void info(IRecipeRegistration registration, List<ItemStack> stacks, String key) {
        if (!stacks.isEmpty())
            registration.addItemStackInfo(stacks, Component.translatable(CreateEvenMoreRecipes.MODID + ".info.gun." + key));
    }

    private GunsInfo() {}
}
