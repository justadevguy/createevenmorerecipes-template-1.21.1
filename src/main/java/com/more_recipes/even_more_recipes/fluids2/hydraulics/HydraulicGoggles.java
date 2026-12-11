package com.more_recipes.even_more_recipes.fluids2.hydraulics;

import java.util.List;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.state.BlockState;

/** Goggle tooltip helpers shared by the Hydraulics machines (lang keys {@code createevenmorerecipes.hydraulics.*}). */
public final class HydraulicGoggles {
    private HydraulicGoggles() {}

    public static void title(List<Component> tooltip, BlockState state) {
        tooltip.add(Component.literal("    ").append(state.getBlock().getName()));
    }

    public static void line(List<Component> tooltip, String key, ChatFormatting colour, Object... args) {
        tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.hydraulics." + key, args).withStyle(colour)));
    }

    public static String rpm(float value) {
        return String.valueOf(Math.round(value));
    }
}
