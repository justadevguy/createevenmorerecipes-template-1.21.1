package com.more_recipes.even_more_recipes.compat.jei;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.blazesteel.Blazesteel;
import com.more_recipes.even_more_recipes.workshop.fisher.FisherLoot.Bait;
import com.more_recipes.even_more_recipes.workshop.fisher.Fishers;

import mezz.jei.api.neoforge.NeoForgeTypes;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * JEI info pages of the Mechanical Fishers ({@code createevenmorerecipes.info.workshop.fisher*}): the machines, one page
 * on every bait item of each kind (its odds and speed), and Molten Blaze's use in lava fishing. The numbers in that text
 * are copied by hand from {@code FisherLoot} and {@code FisherBlockEntity}.
 */
final class FisherInfo {

    private static final String KEY = "createevenmorerecipes.info.workshop.";

    static void register(IRecipeRegistration registration) {
        registration.addItemStackInfo(Fishers.FISHER.stack(), Component.translatable(KEY + "fisher"));
        registration.addItemStackInfo(Fishers.COMPRESSED_FISHER.stack(), Component.translatable(KEY + "compressed_fisher"));
        registration.addIngredientInfo(new FluidStack(Blazesteel.MOLTEN_BLAZE.source().get(), 1000), NeoForgeTypes.FLUID_STACK,
            Component.translatable(KEY + "fisher_molten_blaze"));
        // One page per bait kind, on every item of its tag (data packs can add to the tags).
        for (Bait bait : Bait.values()) {
            List<ItemStack> items = new ArrayList<>();
            BuiltInRegistries.ITEM.getTagOrEmpty(bait.tag).forEach(holder -> items.add(new ItemStack(holder.value())));
            if (!items.isEmpty())
                registration.addItemStackInfo(items, Component.translatable(KEY + "fisher_bait." + bait.id,
                    bait.odds.fish(), bait.odds.junk(), bait.odds.treasure(), Math.round((bait.speed - 1) * 100)));
        }
    }

    private FisherInfo() {}
}
