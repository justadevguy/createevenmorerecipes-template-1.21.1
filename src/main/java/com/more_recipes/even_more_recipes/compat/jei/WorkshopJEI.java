package com.more_recipes.even_more_recipes.compat.jei;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.simibubi.create.compat.jei.category.CreateRecipeCategory;

import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.resources.ResourceLocation;

/**
 * JEI pages of the Workshop machines. {@link CreateEvenMoreRecipesJEI} calls each method once; every machine adds
 * ONE line to {@link #addCategories} (its category class has a static {@code create()}), so parallel stages only add
 * lines. Title lang key: {@code createevenmorerecipes.recipe.<id>}.
 */
public final class WorkshopJEI {

    private WorkshopJEI() {}

    static void addCategories(List<CreateRecipeCategory<?>> categories) {
        categories.add(OilPressingCategory.create());
        categories.add(SiftingCategory.create());
        categories.add(WeavingCategory.create());
        categories.add(WeavingCategory.createMeshWeaving());
        categories.add(WeavingCategory.createRockBreaking());
        categories.add(FanDryingCategory.create());
        categories.add(HoneyExtractingCategory.create());
        categories.add(HammeringCategory.create());
        categories.add(DrumCompostingCategory.create());
        categories.add(CokingCategory.create());
    }

    /** Info pages and extra recipes (none yet). */
    static void registerRecipes(IRecipeRegistration registration) {
        WorkshopInfo.register(registration);
        SifterInfo.register(registration);
        GravelSupplyInfo.register(registration);
        LoomInfo.register(registration);
        HoneyInfo.register(registration);
        VacuumInfo.register(registration);
        SupercompressedInfo.register(registration);
        TripHammerInfo.register(registration);
        ComposterInfo.register(registration);
        FisherInfo.register(registration);
        CokeOvenInfo.register(registration);
        GrindingInfo.register(registration);
    }

    /** Workshop machines as catalysts on Create's own pages (none yet). */
    static void registerCatalysts(IRecipeCatalystRegistration registration) {}

    static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, path);
    }
}
