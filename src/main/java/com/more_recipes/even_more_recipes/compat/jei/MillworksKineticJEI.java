package com.more_recipes.even_more_recipes.compat.jei;

import com.more_recipes.even_more_recipes.millworks.kinetic.MillKinetics;

import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

/**
 * JEI for Millworks M10 Kinetic: an info page each for the Industrial Fan, Bronze Shaft Bushing and Scissor Lift, and the
 * Industrial Fan as a catalyst on every fan processing category. The numbers in the lang text (150% range, 2x speed, 2x
 * stress, 2% per bushing, 20% cap, 24,000 ticks of grease, 1 to 8 blocks) are copied by hand from
 * {@code IndustrialFans}, {@code BronzeShaftBushingBlockEntity}, {@code StressReducers} and
 * {@code ScissorLiftBlockEntity}: update both together.
 */
final class MillworksKineticJEI {

    private static final String[] CREATE_FANS = {"fan_washing", "fan_smoking", "fan_blasting", "fan_haunting"};
    private static final String[] MOD_FANS = {"fan_sweetening", "fan_growing", "fan_sanding", "fan_melting",
        "fan_fluxing", "fan_drying", "fan_freezing"};

    static void registerRecipes(IRecipeRegistration registration) {
        registration.addItemStackInfo(MillKinetics.INDUSTRIAL_FAN_ITEM.toStack(),
            Component.translatable(MillworksJEI.KEY + "industrial_fan"));
        registration.addItemStackInfo(MillKinetics.BRONZE_SHAFT_BUSHING_ITEM.toStack(),
            Component.translatable(MillworksJEI.KEY + "bronze_shaft_bushing"));
        registration.addItemStackInfo(MillKinetics.SCISSOR_LIFT_ITEM.toStack(),
            Component.translatable(MillworksJEI.KEY + "scissor_lift"));
    }

    static void registerCatalysts(IRecipeCatalystRegistration registration) {
        for (String page : CREATE_FANS)
            add(registration, "create", page);
        for (String page : MOD_FANS)
            add(registration, "createevenmorerecipes", page);
    }

    private static void add(IRecipeCatalystRegistration registration, String namespace, String page) {
        registration.getJeiHelpers().getRecipeType(ResourceLocation.fromNamespaceAndPath(namespace, page))
            .ifPresent(type -> registration.addRecipeCatalysts(type, MillKinetics.INDUSTRIAL_FAN_ITEM.get()));
    }

    private MillworksKineticJEI() {}
}
