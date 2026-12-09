package com.more_recipes.even_more_recipes.compat.jei.fluids;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.fluids.concrete.ConcreteWorks;
import com.more_recipes.even_more_recipes.fluids.thermal_store.ThermalStores;
import com.simibubi.create.compat.jei.category.CreateRecipeCategory;

import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

/**
 * JEI pages of Fluid Expansion stage F4b (Glass Tank Furnace, Concrete Mixer, Formwork, Molten Salt Thermal Store):
 * the Glass Melting and Concrete Mixing categories and the info pages of the Formwork and the Thermal Store. The numbers
 * in the lang text are copied by hand from {@code FormworkBlockEntity}, {@code ThermalStoreBlockEntity} and the recipe JSON.
 */
public final class CastIronBJEI {

    private static final String KEY = "createevenmorerecipes.info.fluids.";

    private CastIronBJEI() {}

    static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, path);
    }

    /** Called from {@code FluidExpansionJEI.addCategories}. */
    public static void addCategories(List<CreateRecipeCategory<?>> categories) {
        categories.add(GlassMeltingCategory.create());
        categories.add(ConcreteMixingCategory.create());
    }

    /** Called from {@code FluidExpansionJEI.register}. */
    public static void register(IRecipeRegistration registration) {
        registration.addItemStackInfo(ConcreteWorks.FORMWORK_ITEM.toStack(), Component.translatable(KEY + "formwork"));
        registration.addItemStackInfo(ThermalStores.STORE_ITEM.toStack(), Component.translatable(KEY + "thermal_store"));
    }
}
