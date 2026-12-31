package com.more_recipes.even_more_recipes.compat.jei;

import java.util.List;

import com.more_recipes.even_more_recipes.multiblocks.GrandMultiblocks;
import com.more_recipes.even_more_recipes.multiblocks.HatchRole;
import com.more_recipes.even_more_recipes.multiblocks.MultiblockDef;
import com.simibubi.create.compat.jei.category.CreateRecipeCategory;

import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;

/**
 * JEI registration for Grand Multiblocks: processing category and info pages for every controller,
 * hatch, upgrade kit, and the Structure Projector.
 */
public final class GrandMultiblockJEI {

    private GrandMultiblockJEI() {}

    public static void addCategories(List<CreateRecipeCategory<?>> categories) {
        categories.add(GrandMultiblockCategory.create());
    }

    public static void registerRecipes(IRecipeRegistration registration) {
        for (MultiblockDef def : MultiblockDef.values()) {
            registration.addItemStackInfo(
                GrandMultiblocks.CONTROLLER_ITEMS.get(def.id).toStack(),
                Component.translatable("createevenmorerecipes.info.gm." + def.id));
        }
        for (HatchRole role : HatchRole.values()) {
            registration.addItemStackInfo(
                GrandMultiblocks.HATCH_ITEMS.get(role).toStack(),
                Component.translatable(role.special()
                    ? "createevenmorerecipes.info.gm.hatch." + role.id
                    : "createevenmorerecipes.info.gm.hatches"));
        }
        registration.addItemStackInfo(
            List.of(
                GrandMultiblocks.KINETIC_PORT_ITEM.toStack(),
                GrandMultiblocks.STEEL_HATCH_UPGRADE.toStack(),
                GrandMultiblocks.TITANIUM_HATCH_UPGRADE.toStack(),
                GrandMultiblocks.CARBON_STEEL_HATCH_UPGRADE.toStack(),
                GrandMultiblocks.BLAZESTEEL_HATCH_UPGRADE.toStack(),
                GrandMultiblocks.CRYOSTEEL_HATCH_UPGRADE.toStack()),
            Component.translatable("createevenmorerecipes.info.gm.upgrades"));
        registration.addItemStackInfo(
            GrandMultiblocks.WALL_ITEMS.get("lagging_panel").toStack(),
            Component.translatable("createevenmorerecipes.info.gm.lagging_panel"));
        registration.addItemStackInfo(
            GrandMultiblocks.LINK_TOOL.toStack(),
            Component.translatable("createevenmorerecipes.info.gm.hatch.gm_link_bus"));
        registration.addItemStackInfo(
            List.of(
                com.more_recipes.even_more_recipes.infrastructure.smokestack.Smokestacks.SMOKESTACK.get().asItem().getDefaultInstance(),
                com.more_recipes.even_more_recipes.infrastructure.smokestack.Smokestacks.COMPRESSED_SMOKESTACK.get().asItem().getDefaultInstance()),
            Component.translatable("createevenmorerecipes.info.gm.flue"));
        registration.addItemStackInfo(
            GrandMultiblocks.STRUCTURE_PROJECTOR.toStack(),
            Component.translatable("createevenmorerecipes.info.gm.projector"));
    }
}
