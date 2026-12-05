package com.more_recipes.even_more_recipes.compat.jei;

import java.util.List;

import com.more_recipes.even_more_recipes.ore_processing.Alloy;
import com.more_recipes.even_more_recipes.ore_processing.Alloys;
import com.more_recipes.even_more_recipes.ore_processing.Gem;
import com.more_recipes.even_more_recipes.ore_processing.Gems;
import com.more_recipes.even_more_recipes.ore_processing.OreMetal;
import com.more_recipes.even_more_recipes.ore_processing.OreProcessing;
import com.more_recipes.even_more_recipes.ore_processing.Refinery;

import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.neoforge.NeoForgeTypes;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * JEI "info" pages for the ore refining line: for each visible metal its Ore Dust, Concentrate, Crystal, Pure Crystal and
 * Flawless Crystal (what the item is, and the whole ladder with yields per crushed ore), one page per gem and alloy, and one
 * for Tailings and Metallic Sludge. Text is in the lang file under {@code createevenmorerecipes.info.*}; hidden
 * modded metals (no mod provides the ore) get no pages.
 */
final class RefineryInfo {

    private static final String KEY = "createevenmorerecipes.info.";

    static void register(IRecipeRegistration registration) {
        for (OreMetal m : OreMetal.values()) {
            if (m.hidden())
                continue;
            String set = m == OreMetal.NETHERITE ? "netherite." : "metal.";
            Component name = Component.translatable(KEY + "metal." + m.id);
            page(registration, OreProcessing.dust(m).toStack(), set, "dust", name);
            page(registration, OreProcessing.concentrate(m).toStack(), set, "concentrate", name);
            page(registration, OreProcessing.crystal(m).toStack(), set, "crystal", name);
            page(registration, OreProcessing.pureCrystal(m).toStack(), set, "pure", name);
            page(registration, OreProcessing.flawlessCrystal(m).toStack(), set, "flawless", name);
        }

        for (Gem g : Gem.values()) {
            Component name = g.gemItem().getDescription();
            registration.addItemStackInfo(
                List.of(Gems.chunk(g).toStack(), Gems.grit(g).toStack(), Gems.concentrate(g).toStack(), Gems.rough(g).toStack(),
                    Gems.flawless(g).toStack()),
                Component.translatable(KEY + "gem", name, g.polish, g.polish * 3));
        }

        for (Alloy a : Alloy.values())
            if (!a.hidden())
                registration.addItemStackInfo(Alloys.crystal(a).toStack(), Component.translatable(KEY + "alloy." + a.id));

        registration.addItemStackInfo(Refinery.METALLIC_SLUDGE.toStack(), Component.translatable(KEY + "tailings"));
        registration.addIngredientInfo(new FluidStack(Refinery.TAILINGS.source().get(), 1000), NeoForgeTypes.FLUID_STACK,
            Component.translatable(KEY + "tailings"));
    }

    /** What the item is, then the whole ladder ({@code set} is "metal." or the flatter "netherite."). */
    private static void page(IRecipeRegistration registration, ItemStack stack, String set, String item, Component metal) {
        registration.addIngredientInfo(stack, VanillaTypes.ITEM_STACK,
            Component.translatable(KEY + set + item, metal), Component.translatable(KEY + set + "ladder", metal));
    }

    private RefineryInfo() {}
}
