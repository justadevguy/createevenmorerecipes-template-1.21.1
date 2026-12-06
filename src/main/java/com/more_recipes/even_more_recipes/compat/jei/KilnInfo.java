package com.more_recipes.even_more_recipes.compat.jei;

import com.more_recipes.even_more_recipes.frontier.kiln.PotteryKilns;

import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * JEI info pages of the Pottery Kiln ({@code createevenmorerecipes.info.frontier.pottery_kiln} and the glazes). The
 * numbers in that text are copied by hand from {@code PotteryKilnBlockEntity} and the recipes in {@code recipe/kiln_firing/}.
 */
final class KilnInfo {

    private static final String KEY = "createevenmorerecipes.info.frontier.";

    static void register(IRecipeRegistration registration) {
        registration.addItemStackInfo(PotteryKilns.KILN.stack(), Component.translatable(KEY + "pottery_kiln"));
        registration.addItemStackInfo(PotteryKilns.COMPRESSED_KILN.stack(), Component.translatable(KEY + "compressed_pottery_kiln"));
        Component glaze = Component.translatable(KEY + "glaze");
        for (DeferredItem<Item> item : PotteryKilns.GLAZES.values())
            registration.addItemStackInfo(item.toStack(), glaze);
    }

    private KilnInfo() {}
}
