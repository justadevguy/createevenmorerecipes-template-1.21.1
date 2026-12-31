package com.more_recipes.even_more_recipes.compat.jei;

import com.more_recipes.even_more_recipes.extension.ExtensionKind;
import com.more_recipes.even_more_recipes.extension.Extensions;

import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;

/**
 * JEI info pages of the Extensions update ({@code createevenmorerecipes.info.extension.*}): one general page on every
 * single-host extension (the Bellows and Crushing Wheel ones add a paragraph), pages for the Compressed Extension, the
 * Extension Clutch and the Extension Gauge. The numbers in that text are copied by hand from
 * {@code ExtensionBlockEntity}, {@code CompressedExtensionBlockEntity}, {@code ExtensionClutchBlock}, the gauge and
 * {@code MachineBuffs}: change them together.
 */
final class ExtensionInfo {

    private static final String KEY = "createevenmorerecipes.info.extension.";

    static void register(IRecipeRegistration registration) {
        Component general1 = Component.translatable(KEY + "general1");
        Component general2 = Component.translatable(KEY + "general2");
        Component general3 = Component.translatable(KEY + "general3");
        for (Extensions.Entry entry : Extensions.added()) {
            ExtensionKind kind = entry.kind();
            if (kind == ExtensionKind.COMPRESSED)
                registration.addItemStackInfo(entry.item().toStack(), Component.translatable(KEY + "compressed"));
            else if (kind == ExtensionKind.BELLOWS)
                registration.addItemStackInfo(entry.item().toStack(), general1, general2, general3,
                    Component.translatable(KEY + "bellows"));
            else if (kind == ExtensionKind.CRUSHER)
                registration.addItemStackInfo(entry.item().toStack(), general1, general2, general3,
                    Component.translatable(KEY + "crusher"));
            else if (kind == ExtensionKind.CUTTER)
                registration.addItemStackInfo(entry.item().toStack(), general1, general2, general3,
                    Component.translatable(KEY + "cutter"));
            else
                registration.addItemStackInfo(entry.item().toStack(), general1, general2, general3);
        }
        registration.addItemStackInfo(Extensions.CLUTCH_ITEM.toStack(), Component.translatable(KEY + "clutch"));
        registration.addItemStackInfo(Extensions.GAUGE_ITEM.toStack(), Component.translatable(KEY + "gauge"));
    }

    private ExtensionInfo() {}
}
