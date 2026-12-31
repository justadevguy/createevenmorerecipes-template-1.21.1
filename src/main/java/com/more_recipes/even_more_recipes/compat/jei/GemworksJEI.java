package com.more_recipes.even_more_recipes.compat.jei;

import java.util.List;

import com.more_recipes.even_more_recipes.compat.jei.gemworks.GemworksCategory;
import com.more_recipes.even_more_recipes.gemworks.GemTiers;
import com.more_recipes.even_more_recipes.gemworks.GemUses;
import com.more_recipes.even_more_recipes.gemworks.Gemworks;
import com.more_recipes.even_more_recipes.gemworks.LabGems;
import com.simibubi.create.compat.jei.category.CreateRecipeCategory;

import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

/**
 * JEI pages of Gemworks (lab gems). {@link CreateEvenMoreRecipesJEI} calls each method once; every chat adds ONE line per
 * method under its own comment. Title lang key {@code createevenmorerecipes.recipe.<id>}; info keys
 * {@code createevenmorerecipes.info.gemworks.*}.
 */
public final class GemworksJEI {

    private GemworksJEI() {}

    static void addCategories(List<CreateRecipeCategory<?>> categories) {
        // Chat 1 Lab Diamond
        categories.add(GemworksCategory.hpht());
        categories.add(GemworksCategory.cvd());
        // Chat 2 New Gems
        categories.add(GemworksCategory.verneuil());
        // Chat 3 Lapidary and Uses
        categories.add(GemworksCategory.lapidary());
    }

    /** Info pages and extra recipes. */
    static void registerRecipes(IRecipeRegistration registration) {
        // Chat 1 Lab Diamond
        GemworksCategory.registerInfo(registration);
        info(registration, Gemworks.GRAPHITE.toStack(), "graphite");
        info(registration, Gemworks.GRAPHITE_BLOCK_ITEM.toStack(), "graphite");
        info(registration, Gemworks.INDUSTRIAL_DIAMOND_GRIT.toStack(), "grit");
        info(registration, Gemworks.DIAMOND_SEED_PLATE.toStack(), "seed_plate");
        info(registration, Gemworks.LAB_ROUGH_DIAMOND.toStack(), "lab_rough_diamond");
        info(registration, Gemworks.FLAWLESS_LAB_ROUGH_DIAMOND.toStack(), "lab_rough_diamond");
        info(registration, Gemworks.DIAMOND_SANDPAPER.toStack(), "diamond_sandpaper");
        // Chat 2 New Gems
        info(registration, Gemworks.KAOLIN.toStack(), "kaolin");
        info(registration, Gemworks.ALUMINIUM_HYDROXIDE.toStack(), "aluminium_hydroxide");
        info(registration, Gemworks.ALUMINA.toStack(), "alumina");
        for (String id : LabGems.IDS) {
            if (LabGems.DOPANT.containsKey(id))
                info(registration, LabGems.DOPANT.get(id).toStack(), "dopant");
            info(registration, LabGems.ROUGH.get(id).toStack(), "rough_" + id);
            info(registration, LabGems.FLAWLESS.get(id).toStack(), "rough_" + id);
            info(registration, LabGems.CUT.get(id).toStack(), "gem_" + id);
            info(registration, LabGems.BLOCK_ITEM.get(id).toStack(), "gem_" + id);
        }
        // Chat 4 Tiers
        for (GemTiers.Twin twin : GemTiers.TWINS)
            info(registration, twin.machine().stack(), "tier_compressed");
        // Chat 3 Lapidary and Uses
        for (String id : GemUses.IDS) {
            info(registration, GemUses.CUTS.get(id + "_cabochon").toStack(), "cabochon");
            info(registration, GemUses.CUTS.get(id + "_brilliant").toStack(), "brilliant");
            info(registration, GemUses.CUTS.get(id + "_flawless_brilliant").toStack(), "flawless_brilliant");
            info(registration, GemUses.LAMP_ITEM.get(id).toStack(), "gem_lamp");
            info(registration, GemUses.GLASS_ITEM.get(id).toStack(), "gem_glass");
        }
        for (String id : GemUses.LENS_IDS) {
            info(registration, GemUses.LENS.get(id).toStack(), "gem_lens");
            registration.addItemStackInfo(GemUses.KIT.get(id).toStack(),
                Component.translatable("createevenmorerecipes.info.hardware.upgrade.lens"));
        }
    }

    /** Category id of each plain machine (every twin is a catalyst and an info page of the same). */
    private static String category(String base) {
        return switch (base) {
            case "hpht_press" -> "hpht_pressing";
            case "cvd_reactor" -> "cvd_growing";
            case "verneuil_furnace" -> "flame_fusion";
            default -> "faceting";
        };
    }

    private static void info(IRecipeRegistration registration, net.minecraft.world.item.ItemStack stack, String key) {
        registration.addItemStackInfo(stack, Component.translatable("createevenmorerecipes.info.gemworks." + key));
    }

    /** Our sandpaper on Create's sandpaper_polishing category (it is a SandPaperItem, so every recipe takes it). */
    static void registerCatalysts(IRecipeCatalystRegistration registration) {
        registration.getJeiHelpers()
            .getRecipeType(ResourceLocation.fromNamespaceAndPath("create", "sandpaper_polishing"))
            .ifPresent(type -> registration.addRecipeCatalysts(type, Gemworks.DIAMOND_SANDPAPER.get()));
        for (GemTiers.Twin twin : GemTiers.TWINS)
            registration.getJeiHelpers()
                .getRecipeType(ResourceLocation.fromNamespaceAndPath("createevenmorerecipes", category(twin.base())))
                .ifPresent(type -> registration.addRecipeCatalysts(type, twin.machine().block().get()));
    }
}
