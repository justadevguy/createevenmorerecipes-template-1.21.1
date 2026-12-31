package com.more_recipes.even_more_recipes.pyro;

import java.util.List;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

/**
 * Shared goggle lines of the Pyro machines, so every burner reads the same: a gray title, then indented value lines
 * ({@code createevenmorerecipes.goggles.pyro.*}).
 */
public final class PyroGoggles {

    private static final String INDENT = "    ";

    private PyroGoggles() {}

    public static void title(List<Component> tooltip, String key) {
        tooltip.add(Component.literal(INDENT).append(Component.translatable("createevenmorerecipes.goggles.pyro." + key))
            .withStyle(ChatFormatting.GRAY));
    }

    public static void value(List<Component> tooltip, String key, Object value, ChatFormatting colour) {
        tooltip.add(Component.literal(INDENT + " ").append(Component.translatable("createevenmorerecipes.goggles.pyro." + key, value))
            .withStyle(colour));
    }

    /** Burn time left as seconds: 20 ticks = 1 s. */
    public static String seconds(int ticks) {
        return String.format("%,d s", ticks / 20);
    }
}
