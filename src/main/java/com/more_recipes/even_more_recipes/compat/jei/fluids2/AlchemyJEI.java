package com.more_recipes.even_more_recipes.compat.jei.fluids2;

import java.util.List;
import java.util.function.Supplier;

import com.more_recipes.even_more_recipes.fluids2.nitrator.Nitrating;
import com.more_recipes.even_more_recipes.fluids2.propellant.PropellantMixing;
import com.more_recipes.even_more_recipes.fluids2.propellant.Propellants;
import com.simibubi.create.compat.jei.category.CreateRecipeCategory;

import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

/**
 * JEI of Fluid Expansion II stage X5 (Propellants, Nether and End Alchemy, Pharmacy, Mining): categories and info pages.
 * Hooked from {@code FluidExpansion2JEI}. Title lang keys: {@code createevenmorerecipes.recipe.<id>}.
 */
public final class AlchemyJEI {

    private AlchemyJEI() {}

    public static void addCategories(List<CreateRecipeCategory<?>> categories) {
        categories.add(BrewingCategory.chem("nitrating", Nitrating.NITRATING, false, Nitrating.NITRATOR_ITEM.get(),
            List.<Supplier<ItemLike>>of(Nitrating.NITRATOR::get)));
        categories.add(BrewingCategory.chem("propellant_mixing", PropellantMixing.PROPELLANT_MIXING, false,
            PropellantMixing.PROPELLANT_MIXER_ITEM.get(), List.<Supplier<ItemLike>>of(PropellantMixing.PROPELLANT_MIXER::get)));
    }

    public static void register(IRecipeRegistration registration) {
        info(registration, Nitrating.NITRATOR_ITEM.toStack(), "nitrator");
        info(registration, PropellantMixing.PROPELLANT_MIXER_ITEM.toStack(), "propellant_mixer");
        info(registration, Propellants.PROPELLANT_GRAIN.toStack(), "propellant_grain");
        info(registration, Propellants.INCENDIARY_FLASK.toStack(), "incendiary_flask");
        info(registration, Propellants.FIRE_POT.toStack(), "fire_pot");
        info(registration, Propellants.SMOKE_CANISTER.toStack(), "smoke_canister");
        info(registration, Propellants.FLARE_CARTRIDGE.toStack(), "flare_cartridge");
        info(registration, Propellants.SIGNAL_FLARE_ITEM.toStack(), "signal_flare");
    }

    public static void registerCatalysts(IRecipeCatalystRegistration registration) {}

    private static void info(IRecipeRegistration registration, ItemStack stack, String id) {
        registration.addItemStackInfo(stack, Component.translatable("createevenmorerecipes.info.fluids2." + id));
    }
}
