package com.more_recipes.even_more_recipes.compat.jei.fluids2;

import java.util.List;
import java.util.function.Supplier;

import com.more_recipes.even_more_recipes.fluids.sprayer.LiquidSprayers;
import com.more_recipes.even_more_recipes.fluids2.Fluids2;
import com.more_recipes.even_more_recipes.fluids2.algae.Algae;
import com.more_recipes.even_more_recipes.fluids2.digester.Digesting;
import com.more_recipes.even_more_recipes.fluids2.fertigation.Fertigation;
import com.more_recipes.even_more_recipes.fluids2.hydrolyzer.Hydrolysis;
import com.more_recipes.even_more_recipes.fluids2.osmosis.Osmosis;
import com.more_recipes.even_more_recipes.fluids2.septic.Septic;
import com.simibubi.create.compat.jei.category.CreateRecipeCategory;

import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

/**
 * JEI of Fluid Expansion II stage X4 (Agrochemistry and Sewage, Biorefinery): categories and info pages. Hooked from
 * {@code FluidExpansion2JEI}. Title lang keys: {@code createevenmorerecipes.recipe.<id>}.
 */
public final class AgroJEI {

    private AgroJEI() {}

    public static void addCategories(List<CreateRecipeCategory<?>> categories) {
        categories.add(BrewingCategory.chem("digesting", Digesting.DIGESTING, true, Digesting.DIGESTER_ITEM.get(),
            List.<Supplier<ItemLike>>of(Digesting.DIGESTER::get, Digesting.COMPRESSED_DIGESTER::get, com.more_recipes.even_more_recipes.supercompressed.SupercompressedMachines5c.SEWAGE_DIGESTER.block()::get,
                () -> Digesting.PARALLEL.master().get(), () -> Digesting.ROUTED.master().get())));
        categories.add(BrewingCategory.chem("osmosis", Osmosis.OSMOSIS, false, Osmosis.UNIT_ITEM.get(),
            List.<Supplier<ItemLike>>of(Osmosis.UNIT::get, Osmosis.COMPRESSED_UNIT::get,
                com.more_recipes.even_more_recipes.supercompressed.SupercompressedMachines3.REVERSE_OSMOSIS_UNIT.block()::get)));
        categories.add(BrewingCategory.chem("algae_growing", Algae.ALGAE_GROWING, false, Algae.BIOREACTOR_ITEM.get(),
            List.<Supplier<ItemLike>>of(Algae.BIOREACTOR::get, Algae.COMPRESSED_BIOREACTOR::get,
                com.more_recipes.even_more_recipes.supercompressed.SupercompressedMachines3.ALGAE_BIOREACTOR.block()::get)));
        categories.add(BrewingCategory.chem("hydrolyzing", Hydrolysis.HYDROLYZING, true, Hydrolysis.HYDROLYZER_ITEM.get(),
            List.<Supplier<ItemLike>>of(Hydrolysis.HYDROLYZER::get)));
    }

    public static void register(IRecipeRegistration registration) {
        info(registration, Digesting.DIGESTER_ITEM.toStack(), "sewage_digester");
        info(registration, Digesting.COMPRESSED_DIGESTER_ITEM.toStack(), "compressed_sewage_digester");
        info(registration, Digesting.PARALLEL.item().toStack(), "parallel_sewage_digester");
        info(registration, Digesting.ROUTED.item().toStack(), "routed_sewage_digester");
        info(registration, Osmosis.UNIT_ITEM.toStack(), "reverse_osmosis_unit");
        info(registration, Osmosis.COMPRESSED_UNIT_ITEM.toStack(), "compressed_reverse_osmosis_unit");
        info(registration, Osmosis.MEMBRANE.toStack(), "membrane");
        info(registration, Algae.BIOREACTOR_ITEM.toStack(), "algae_bioreactor");
        info(registration, Algae.COMPRESSED_BIOREACTOR_ITEM.toStack(), "compressed_algae_bioreactor");
        info(registration, Hydrolysis.HYDROLYZER_ITEM.toStack(), "hydrolyzer");
        info(registration, Fertigation.MANIFOLD_ITEM.toStack(), "fertigation_manifold");
        info(registration, Septic.INLET_ITEM.toStack(), "septic_inlet");
        info(registration, LiquidSprayers.ITEM.toStack(), "agro_sprayer");
        if (Fluids2.BIO_JET_FUEL.bucket() != null)
            info(registration, Fluids2.BIO_JET_FUEL.bucket().get().getDefaultInstance(), "agro_fuels");
    }

    public static void registerCatalysts(IRecipeCatalystRegistration registration) {}

    private static void info(IRecipeRegistration registration, ItemStack stack, String id) {
        registration.addItemStackInfo(stack, Component.translatable("createevenmorerecipes.info.fluids2." + id));
    }
}
