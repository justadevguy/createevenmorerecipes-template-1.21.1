package com.more_recipes.even_more_recipes.compat.jei.fluids;

import com.more_recipes.even_more_recipes.fluids.argonlamp.ArgonLamps;
import com.more_recipes.even_more_recipes.fluids.horton.HortonSpheres;

import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/** JEI info pages of Fluid Expansion stage F6b: Horton Sphere and Argon Lamp. */
public final class StorageGasJEI {
    private static final String KEY = "createevenmorerecipes.info.fluids.";

    private StorageGasJEI() {}

    public static void register(IRecipeRegistration registration) {
        registration.addItemStackInfo(new ItemStack(HortonSpheres.HORTON_SPHERE_ITEM.get()), Component.translatable(KEY + "horton_sphere"));
        registration.addItemStackInfo(new ItemStack(ArgonLamps.ARGON_LAMP_ITEM.get()), Component.translatable(KEY + "argon_lamp"));
    }
}
