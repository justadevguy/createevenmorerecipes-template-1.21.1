package com.more_recipes.even_more_recipes.compat.jei.fluids2;

import java.util.List;
import java.util.function.Supplier;

import com.more_recipes.even_more_recipes.fluids.crude.CrudeWorks;
import com.more_recipes.even_more_recipes.fluids2.charge.ChargeLoading;
import com.more_recipes.even_more_recipes.fluids2.charge.Charges;
import com.more_recipes.even_more_recipes.fluids2.medical.Medical;
import com.more_recipes.even_more_recipes.fluids2.pharmacy.Pharmacy;
import com.more_recipes.even_more_recipes.fluids2.mending.Mending;
import com.more_recipes.even_more_recipes.fluids2.nitrator.Nitrating;
import com.more_recipes.even_more_recipes.fluids2.soulstill.SoulStilling;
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
        categories.add(BrewingCategory.chem("soul_distilling", SoulStilling.SOUL_DISTILLING, true,
            SoulStilling.SOUL_STILL_ITEM.get(), List.<Supplier<ItemLike>>of(SoulStilling.SOUL_STILL::get,
                SoulStilling.COMPRESSED_SOUL_STILL::get, com.more_recipes.even_more_recipes.supercompressed.SupercompressedMachines5c.SOUL_STILL.block()::get)));
        categories.add(BrewingCategory.chem("charge_loading", ChargeLoading.CHARGE_LOADING, false,
            ChargeLoading.CHARGE_LOADER_ITEM.get(), List.<Supplier<ItemLike>>of(ChargeLoading.CHARGE_LOADER::get)));
        categories.add(BrewingCategory.chem("compounding", Pharmacy.COMPOUNDING, false, Pharmacy.REACTOR_ITEM.get(),
            List.<Supplier<ItemLike>>of(Pharmacy.REACTOR::get, Pharmacy.COMPRESSED_REACTOR::get, com.more_recipes.even_more_recipes.supercompressed.SupercompressedMachines3.PHARMACY_REACTOR.block()::get,
                () -> Pharmacy.PARALLEL.master().get(), () -> Pharmacy.ROUTED.master().get())));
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
        info(registration, SoulStilling.SOUL_STILL_ITEM.toStack(), "soul_still");
        info(registration, SoulStilling.COMPRESSED_SOUL_STILL_ITEM.toStack(), "compressed_soul_still");
        info(registration, SoulStilling.SOUL_OIL_LANTERN_ITEM.toStack(), "soul_oil_lantern");
        info(registration, Mending.MENDING_BATH_ITEM.toStack(), "mending_bath");
        info(registration, ChargeLoading.CHARGE_LOADER_ITEM.toStack(), "charge_loader");
        info(registration, Charges.BLASTING_CHARGE_ITEM.toStack(), "blasting_charge");
        info(registration, CrudeWorks.WELLHEAD_MACHINE.stack(), "fracking");
        info(registration, Pharmacy.REACTOR_ITEM.toStack(), "pharmacy_reactor");
        info(registration, Pharmacy.COMPRESSED_REACTOR_ITEM.toStack(), "compressed_pharmacy_reactor");
        info(registration, Pharmacy.PARALLEL.item().toStack(), "parallel_pharmacy_reactor");
        info(registration, Pharmacy.ROUTED.item().toStack(), "routed_pharmacy_reactor");
        info(registration, Medical.BANDAGE.toStack(), "bandage");
        info(registration, Medical.ANTIDOTE_VIAL.toStack(), "antidote_vial");
        info(registration, Medical.STIM_SHOT.toStack(), "stim_shot");
        info(registration, Medical.TONIC_FLASK.toStack(), "tonic_flask");
        info(registration, Medical.MEDKIT.toStack(), "medkit");
    }

    public static void registerCatalysts(IRecipeCatalystRegistration registration) {}

    private static void info(IRecipeRegistration registration, ItemStack stack, String id) {
        registration.addItemStackInfo(stack, Component.translatable("createevenmorerecipes.info.fluids2." + id));
    }
}
