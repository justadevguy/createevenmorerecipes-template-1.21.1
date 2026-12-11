package com.more_recipes.even_more_recipes.compat.jei;

import com.more_recipes.even_more_recipes.fluids.ExpansionFluid;
import com.more_recipes.even_more_recipes.fluids.ExpansionFluids;
import com.more_recipes.even_more_recipes.fluids.crude.CrudeWorks;

import java.util.List;

import com.more_recipes.even_more_recipes.compat.jei.fluids.SteelAJEI;
import com.simibubi.create.compat.jei.category.CreateRecipeCategory;

import mezz.jei.api.neoforge.NeoForgeTypes;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;
import com.more_recipes.even_more_recipes.compat.jei.fluids.CastIronBJEI;
import com.more_recipes.even_more_recipes.compat.jei.fluids.SteelBJEI;
import com.more_recipes.even_more_recipes.compat.jei.fluids.BronzeBJEI;

/** JEI info pages of the Fluid Expansion: one per fluid, on its bucket (gases: on the fluid itself). */
final class FluidExpansionJEI {
    private static final String KEY = "createevenmorerecipes.info.fluids.";

    private FluidExpansionJEI() {}

    /** Categories of the stage classes under {@code compat/jei/fluids/}. */
    static void addCategories(List<CreateRecipeCategory<?>> categories) {
        com.more_recipes.even_more_recipes.compat.jei.fluids.CastIronAJEI.addCategories(categories);
        SteelAJEI.addCategories(categories);
        CastIronBJEI.addCategories(categories);
        com.more_recipes.even_more_recipes.compat.jei.fluids.BronzeCJEI.addCategories(categories);
        com.more_recipes.even_more_recipes.compat.jei.fluids.BronzeAJEI.addCategories(categories);
        SteelBJEI.addCategories(categories);
        BronzeBJEI.addCategories(categories); // F3b
        com.more_recipes.even_more_recipes.compat.jei.fluids.GasJEI.addCategories(categories);
        com.more_recipes.even_more_recipes.compat.jei.fluids.FluidUsesJEI.addCategories(categories);
        com.more_recipes.even_more_recipes.compat.jei.oilworks.OilWorksJEI.addCategories(categories);
        com.more_recipes.even_more_recipes.compat.jei.fluids2.FluidExpansion2JEI.addCategories(categories);
    }

    static void register(IRecipeRegistration registration) {
        for (ExpansionFluid fluid : ExpansionFluids.all()) {
            Component text = Component.translatable(KEY + fluid.id());
            if (fluid.bucket() != null)
                registration.addItemStackInfo(fluid.bucket().toStack(), text);
            else
                registration.addIngredientInfo(new FluidStack(fluid.source().get(), 1000), NeoForgeTypes.FLUID_STACK, text);
        }
        // F2 Oil deposits
        info(registration, CrudeWorks.PUMPJACK_MACHINE.stack(), "pumpjack");
        info(registration, CrudeWorks.STEEL_PUMPJACK_MACHINE.stack(), "steel_pumpjack");
        info(registration, CrudeWorks.SURVEYOR.stack(), "seismic_surveyor");
        info(registration, CrudeWorks.WELLHEAD_MACHINE.stack(), "wellhead");
        info(registration, CrudeWorks.MUD_PUMP.stack(), "mud_pump");
        info(registration, new ItemStack(CrudeWorks.SEISMIC_CHARGE.get()), "seismic_charge");
        com.more_recipes.even_more_recipes.compat.jei.fluids.SteelCJEI.register(registration);
        com.more_recipes.even_more_recipes.compat.jei.fluids.CastIronAJEI.register(registration);
        SteelAJEI.register(registration);
        CastIronBJEI.register(registration);
        com.more_recipes.even_more_recipes.compat.jei.fluids.BronzeCJEI.register(registration);
        com.more_recipes.even_more_recipes.compat.jei.fluids.BronzeAJEI.registerRecipes(registration);
        BronzeBJEI.registerRecipes(registration);
        SteelBJEI.register(registration);
        com.more_recipes.even_more_recipes.compat.jei.fluids.OxyBurnerJEI.register(registration);
        com.more_recipes.even_more_recipes.compat.jei.fluids.StorageGasJEI.register(registration);
        com.more_recipes.even_more_recipes.compat.jei.fluids.GasJEI.register(registration);
        com.more_recipes.even_more_recipes.compat.jei.fluids.FluidUsesJEI.register(registration);
        com.more_recipes.even_more_recipes.compat.jei.oilworks.OilWorksJEI.register(registration);
        com.more_recipes.even_more_recipes.compat.jei.fluids2.FluidExpansion2JEI.register(registration);
    }

    private static void info(IRecipeRegistration registration, ItemStack stack, String id) {
        registration.addItemStackInfo(stack, Component.translatable(KEY + id));
    }

    static void registerCatalysts(mezz.jei.api.registration.IRecipeCatalystRegistration registration) {
        com.more_recipes.even_more_recipes.compat.jei.fluids.BronzeCJEI.registerCatalysts(registration);
        com.more_recipes.even_more_recipes.compat.jei.fluids.RowTiersJEI.registerCatalysts(registration);
        com.more_recipes.even_more_recipes.compat.jei.fluids.ChemTiersJEI.registerCatalysts(registration);
        com.more_recipes.even_more_recipes.compat.jei.fluids.FluidUsesJEI.registerCatalysts(registration);
        com.more_recipes.even_more_recipes.compat.jei.oilworks.OilWorksJEI.registerCatalysts(registration);
        com.more_recipes.even_more_recipes.compat.jei.fluids2.FluidExpansion2JEI.registerCatalysts(registration);
    }
}
