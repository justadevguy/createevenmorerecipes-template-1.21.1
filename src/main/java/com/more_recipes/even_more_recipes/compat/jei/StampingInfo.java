package com.more_recipes.even_more_recipes.compat.jei;

import java.util.List;

import com.more_recipes.even_more_recipes.fabrication.stamping.StampingPresses;
import com.more_recipes.even_more_recipes.fabrication.stamping.StampingTiers;

import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;

/**
 * JEI info pages of the Stamping Press, its Dies and the Offcuts ({@code createevenmorerecipes.info.fabrication.*}).
 * The numbers in that text are copied by hand from {@code StampingPresses} and {@code StampingPressBlockEntity}
 * (256 die uses, 8 SU per RPM (24 / 36 for the Parallel / Routed tiers), 10% Offcut, 12 Offcuts per ingot, 5 mB per remelted Offcut): update both together.
 */
final class StampingInfo {

    private static final String KEY = "createevenmorerecipes.info.fabrication.";

    static void register(IRecipeRegistration registration) {
        registration.addItemStackInfo(StampingPresses.STAMPING_PRESS_ITEM.toStack(),
            Component.translatable(KEY + "stamping_press"), Component.translatable(KEY + "stamping_press_supply"));
        registration.addItemStackInfo(StampingTiers.PARALLEL_STAMPING_PRESS_ITEM.toStack(),
            Component.translatable(KEY + "parallel_stamping_press"));
        registration.addItemStackInfo(StampingTiers.ROUTED_STAMPING_PRESS_ITEM.toStack(),
            Component.translatable(KEY + "routed_stamping_press"));
        registration.addItemStackInfo(List.of(StampingPresses.PLATE_DIE.toStack(), StampingPresses.FRAME_DIE.toStack(),
                StampingPresses.SHELL_DIE.toStack(), StampingPresses.RAIL_DIE.toStack()),
            Component.translatable(KEY + "dies"));
        registration.addItemStackInfo(List.of(StampingPresses.IRON_OFFCUTS.toStack(), StampingPresses.COPPER_OFFCUTS.toStack(),
                StampingPresses.GOLD_OFFCUTS.toStack(), StampingPresses.BRASS_OFFCUTS.toStack()),
            Component.translatable(KEY + "offcuts"));
    }

    private StampingInfo() {}
}
