package com.more_recipes.even_more_recipes.util;

import java.util.Arrays;
import java.util.List;

import com.simibubi.create.foundation.gui.ModularGuiLineBuilder;

import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

/** The "Mode" scroll input every Display Source with a mode setting adds to its second and later lines. */
public final class DisplayModes {

    /**
     * Adds the Mode input (stored as {@code "Mode"}, index 0..n-1). Option {@code m} is the lang key
     * {@code key + "mode." + m}, the title {@code key + "mode"}. Does nothing on the first line.
     */
    @OnlyIn(Dist.CLIENT)
    public static void addModeInput(ModularGuiLineBuilder builder, boolean isFirstLine, String key, String... modes) {
        if (isFirstLine)
            return;
        List<Component> options = Arrays.stream(modes).<Component>map(m -> Component.translatable(key + "mode." + m)).toList();
        builder.addSelectionScrollInput(0, 120, (si, label) -> si
            .forOptions(options)
            .titled(Component.translatable(key + "mode")), "Mode");
    }

    private DisplayModes() {
    }
}
