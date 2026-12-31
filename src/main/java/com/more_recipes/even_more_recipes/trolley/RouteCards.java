package com.more_recipes.even_more_recipes.trolley;

import java.util.List;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.ItemStack;

/** Text for routes (tooltips, messages, Display Links). */
public final class RouteCards {

    private RouteCards() {}

    /** The route of a Route Card (an empty one when it has none). */
    public static RouteData dataOf(ItemStack card) {
        RouteData data = Routes.of(card);
        return data == null ? RouteData.empty() : data;
    }

    /** "Loading Station "bob" (1, 2, 3)": the stop's block, its address if any and its position. */
    public static MutableComponent describe(RouteData.Stop stop) {
        MutableComponent text = stop.kind().isEmpty() ? Component.literal("?") : Component.translatable(stop.kind());
        if (!stop.label().isEmpty())
            text.append(" \"" + stop.label() + "\"");
        text.append(" (" + stop.pos().getX() + ", " + stop.pos().getY() + ", " + stop.pos().getZ() + ")");
        Component condition = StopConditions.describe(stop);
        return condition == null ? text : text.append(" - ").append(condition);
    }

    /**
     * Adds the lines of a route: its mode and the stops (at most 8, the next one marked when {@code progress}, which a
     * trolley shows and a card does not).
     */
    public static void appendRoute(List<Component> tooltip, RouteData data, boolean progress) {
        tooltip.add(Component.translatable(data.loop() ? "createevenmorerecipes.trolley.route.mode.loop"
            : "createevenmorerecipes.trolley.route.mode.oneway", data.stops().size()).withStyle(ChatFormatting.AQUA));
        int shown = Math.min(8, data.stops().size());
        for (int i = 0; i < shown; i++) {
            boolean next = progress && i == data.index();
            tooltip.add(Component.literal((next ? "> " : "  ") + (i + 1) + ". ").append(describe(data.stops().get(i)))
                .withStyle(next ? ChatFormatting.GREEN : ChatFormatting.DARK_GRAY));
        }
        if (data.stops().size() > shown)
            tooltip.add(Component.translatable("createevenmorerecipes.trolley.route.more", data.stops().size() - shown)
                .withStyle(ChatFormatting.DARK_GRAY));
    }
}
