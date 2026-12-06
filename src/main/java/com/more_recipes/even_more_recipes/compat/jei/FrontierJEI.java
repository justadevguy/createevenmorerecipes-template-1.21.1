package com.more_recipes.even_more_recipes.compat.jei;

import java.util.List;

import com.simibubi.create.compat.jei.category.CreateRecipeCategory;

import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeRegistration;

/**
 * JEI pages of the Frontier update. {@link CreateEvenMoreRecipesJEI} calls each method once; every stage adds ONE
 * line per method under its own comment (its category class has a static {@code create()}, its info class a static
 * {@code register(registration)}), so parallel stages only add lines. Title lang key:
 * {@code createevenmorerecipes.recipe.<id>}; info keys {@code createevenmorerecipes.info.frontier.*}.
 */
public final class FrontierJEI {

    private FrontierJEI() {}

    static void addCategories(List<CreateRecipeCategory<?>> categories) {
        // FR1 Materials
        // FR2 Jaw Crusher
        categories.add(JawCrushingCategory.create());
        // FR3 Debarker, Tanning Vat
        TanningJEI.addCategories(categories);
        // FR4 Pottery Kiln
        categories.add(KilnFiringCategory.create());
        // FR5 Horse Gin
        // FR6 Copper Kettle
        // FR7 Pot Still
        categories.add(PotDistillingCategory.create());
        // FR8 Bulk Weathering
        categories.add(FanWeatheringCategory.create());
        // FR9 Irrigation Sprinkler
        // FR10 Galvanizing Vat
        categories.add(GalvanizingCategory.create());
        // FR11 Galvanized Casing and Decor
        // FR13 Brass Crafting Bench
        // FR14 Glassworks
        categories.add(GlassblowingCategory.create());
        // FR15 Brass Lathe
        categories.add(TurningCategory.create());
        // FR16 Storm Collector
        categories.add(ChargingCategory.create());
        // FR17 Catwalks
        // FR18 Andesite Alloy Decor
        // FR19 Copper Tools
        // FR20 Galvanized Item Vacuum
        // FR21 Ponder and Advancements
    }

    /** Info pages and extra recipes. */
    static void registerRecipes(IRecipeRegistration registration) {
        // FR1 Materials
        // FR2 Jaw Crusher
        // FR3 Debarker, Tanning Vat
        TanningJEI.registerRecipes(registration);
        // FR4 Pottery Kiln
        KilnInfo.register(registration);
        // FR5 Horse Gin
        HorseGinInfo.register(registration);
        // FR6 Copper Kettle
        CopperKettleInfo.register(registration);
        // FR7 Pot Still
        PotStillInfo.register(registration);
        // FR8 Bulk Weathering
        // FR9 Irrigation Sprinkler
        SprinklerInfo.register(registration);
        // FR10 Galvanizing Vat
        GalvanizingCategory.registerInfo(registration);
        // FR11 Galvanized Casing and Decor
        // FR13 Brass Crafting Bench
        CraftingBenchInfo.register(registration);
        // FR14 Glassworks
        GlassblowingCategory.registerInfo(registration);
        // FR15 Brass Lathe
        // FR16 Storm Collector
        StormCollectorInfo.register(registration);
        // FR17 Catwalks
        // FR18 Andesite Alloy Decor
        // FR19 Copper Tools
        CopperToolsInfo.register(registration);
        // FR20 Galvanized Item Vacuum
        // FR21 Ponder and Advancements
    }

    /** Frontier machines as catalysts on Create's (or other updates') pages. */
    static void registerCatalysts(IRecipeCatalystRegistration registration) {
        // FR1 Materials
        // FR2 Jaw Crusher
        // FR3 Debarker, Tanning Vat
        // FR4 Pottery Kiln
        // FR5 Horse Gin
        // FR6 Copper Kettle
        // FR7 Pot Still
        // FR8 Bulk Weathering
        // FR9 Irrigation Sprinkler
        // FR10 Galvanizing Vat
        // FR11 Galvanized Casing and Decor
        // FR13 Brass Crafting Bench
        CraftingBenchInfo.registerCatalysts(registration);
        // FR14 Glassworks
        // FR15 Brass Lathe
        // FR16 Storm Collector
        // FR17 Catwalks
        // FR18 Andesite Alloy Decor
        // FR19 Copper Tools
        // FR20 Galvanized Item Vacuum
        // FR21 Ponder and Advancements
    }
}
