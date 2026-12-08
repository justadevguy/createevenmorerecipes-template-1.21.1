package com.more_recipes.even_more_recipes.compat.jei;

import java.util.List;

import com.simibubi.create.compat.jei.category.CreateRecipeCategory;

import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeRegistration;

/**
 * JEI pages of the Millworks update. {@link CreateEvenMoreRecipesJEI} calls each method once; every stage adds ONE
 * line per method under its own comment (its own class {@code Millworks<Stage>JEI} in this package does the work), so
 * parallel stages only add lines. Category titles {@code createevenmorerecipes.recipe.<type>}; info pages
 * {@code createevenmorerecipes.info.millworks.<id>} (use {@link #KEY}). The numbers in the info text are copied by hand
 * from the stage classes: update both together.
 */
public final class MillworksJEI {

    static final String KEY = "createevenmorerecipes.info.millworks.";

    private MillworksJEI() {}

    static void addCategories(List<CreateRecipeCategory<?>> categories) {
        // M1 Steam
        MillworksSteamJEI.addCategories(categories);
        // M2 Gas and Fire
        // M3 Kitchen
        MillworksKitchenJEI.addCategories(categories);
        // M4 Mills
        MillworksMillsJEI.addCategories(categories);
        // M5a Water
        // M5b Fountains
        // M6a Tracks
        // M6b Railway
        // M7a Pneumatics
        // M7b Conveyance
        // M8 Storage
        // M9 Instruments
        // M10 Kinetic
        // M11 Fabrication routes
        // M12 Advancements
        // M13 Ponder
        // M14 Mixin hooks (Opus)
    }

    /** Info pages and extra recipes. */
    static void registerRecipes(IRecipeRegistration registration) {
        // M1 Steam
        MillworksSteamJEI.registerRecipes(registration);
        // M2 Gas and Fire
        MillworksGasJEI.registerRecipes(registration);
        // M3 Kitchen
        MillworksKitchenJEI.registerRecipes(registration);
        // M4 Mills
        MillworksMillsJEI.registerRecipes(registration);
        // M5a Water
        MillworksWaterJEI.registerRecipes(registration);
        // M5b Fountains
        MillworksFountainJEI.registerRecipes(registration);
        // M6a Tracks
        // M6b Railway
        MillworksRailwayJEI.registerRecipes(registration);
        // M7a Pneumatics
        MillworksPneumaticJEI.registerRecipes(registration);
        // M7b Conveyance
        MillworksConveyanceJEI.registerRecipes(registration);
        // M8 Storage
        MillworksStorageJEI.register(registration);
        // M9 Instruments
        MillworksInstrumentsJEI.registerRecipes(registration);
        // M10 Kinetic
        MillworksKineticJEI.registerRecipes(registration);
        // M11 Fabrication routes
        // M12 Advancements
        // M13 Ponder
        // M14 Mixin hooks (Opus)
    }

    static void registerCatalysts(IRecipeCatalystRegistration registration) {
        // M1 Steam
        MillworksSteamJEI.registerCatalysts(registration);
        // M2 Gas and Fire
        // M3 Kitchen
        MillworksKitchenJEI.registerCatalysts(registration);
        // M4 Mills
        MillworksMillsJEI.registerCatalysts(registration);
        // M5a Water
        // M5b Fountains
        // M6a Tracks
        // M6b Railway
        // M7a Pneumatics
        // M7b Conveyance
        // M8 Storage
        // M9 Instruments
        // M10 Kinetic
        MillworksKineticJEI.registerCatalysts(registration);
        // M11 Fabrication routes
        // M12 Advancements
        // M13 Ponder
        // M14 Mixin hooks (Opus)
    }
}
