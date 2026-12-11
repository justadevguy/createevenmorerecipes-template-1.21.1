package com.more_recipes.even_more_recipes.compat.jei.fluids2;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

import com.more_recipes.even_more_recipes.fluids2.dewar.Dewars;
import com.more_recipes.even_more_recipes.fluids2.floodlight.Floodlights;
import com.more_recipes.even_more_recipes.fluids2.neon.NeonTubes;

import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/**
 * JEI of Fluid Expansion II stage X3, Line 9 Noble Gases: info pages of the Cryo Dewars, the Xenon Floodlight, the Neon Tubes,
 * the Glass Tube and Krypton Glass. Their recipes use existing recipe types (stage X7). Hooked from {@code FluidExpansion2JEI}.
 */
@ParametersAreNonnullByDefault
public final class GasesJEI {

    private static final String KEY = "createevenmorerecipes.info.fluids2.";

    private GasesJEI() {}

    public static void register(IRecipeRegistration registration) {
        registration.addItemStackInfo(List.of(new ItemStack(Dewars.DEWAR_ITEM.get()), new ItemStack(Dewars.COMPRESSED_DEWAR_ITEM.get())),
            Component.translatable(KEY + "cryo_dewar"));
        registration.addItemStackInfo(new ItemStack(Floodlights.FLOODLIGHT_ITEM.get()), Component.translatable(KEY + "xenon_floodlight"));
        List<ItemStack> tubes = new ArrayList<>();
        for (var block : NeonTubes.TUBES.values())
            tubes.add(new ItemStack(block.get().asItem()));
        registration.addItemStackInfo(tubes, Component.translatable(KEY + "neon_tubes"));
        registration.addItemStackInfo(List.of(new ItemStack(NeonTubes.GLASS_TUBE.get()), new ItemStack(NeonTubes.KRYPTON_GLASS_ITEM.get()),
            new ItemStack(NeonTubes.KRYPTON_GLASS_PANE_ITEM.get())), Component.translatable(KEY + "krypton_glass"));
    }
}
