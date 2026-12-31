package com.more_recipes.even_more_recipes.compat.jei;

import com.more_recipes.even_more_recipes.measuring.Measuring;
import com.more_recipes.even_more_recipes.measuring.panel.Panels;
import com.more_recipes.even_more_recipes.measuring.flow.FlowGates;

import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/** JEI information pages of the instruments ({@code tools/measuring/gen_measuring.py} writes the text). */
final class MeasuringInfo {

    private static final String KEY = "createevenmorerecipes.jei.info.measuring.";

    static void register(IRecipeRegistration registration) {
        for (var instrument : Measuring.all())
            registration.addItemStackInfo(new ItemStack(instrument.item().get()),
                Component.translatable(KEY + instrument.item().getId().getPath()));
        for (var panel : Panels.all())
            registration.addItemStackInfo(new ItemStack(panel.item().get()),
                Component.translatable(KEY + panel.item().getId().getPath()));
        for (var gate : FlowGates.all())
            registration.addItemStackInfo(new ItemStack(gate.item().get()),
                Component.translatable(KEY + gate.item().getId().getPath()));
        registration.addItemStackInfo(new ItemStack(Panels.CALIBRATION_KEY.get()),
            Component.translatable(KEY + "calibration_key"));
        registration.addItemStackInfo(new ItemStack(Panels.SURVEYOR_TABLET.get()),
            Component.translatable(KEY + "surveyor_tablet"));
    }

    private MeasuringInfo() {}
}
