package com.more_recipes.even_more_recipes.logistics_node;

import java.util.List;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/**
 * Placed on a chain conveyor link by clicking the chain (client: LogisticsNodeClient, server: LogisticsNodePackets).
 * A node taken back off a chain keeps its settings in its {@link AddressFilter} component, shown in the tooltip.
 */
public class LogisticsNodeItem extends Item {

    public LogisticsNodeItem(Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable(getDescriptionId() + ".tooltip").withStyle(ChatFormatting.GRAY));
        tooltip.addAll(summary(AddressFilter.of(stack)));
    }

    /** The mode and entries, or nothing for an empty filter. */
    public static List<Component> summary(AddressFilter filter) {
        if (filter.isEmpty())
            return List.of();
        List<Component> lines = new java.util.ArrayList<>();
        lines.add(Component.translatable(filter.deny()
                ? "gui.createevenmorerecipes.logistics_node.mode.deny"
                : "gui.createevenmorerecipes.logistics_node.mode.allow")
            .withStyle(ChatFormatting.GOLD));
        for (String entry : filter.entries())
            lines.add(Component.literal(" #" + entry).withStyle(ChatFormatting.YELLOW));
        if (!filter.contents().isEmpty())
            lines.add(Component.translatable("gui.createevenmorerecipes.logistics_node.contents").append(": ")
                .append(filter.contents().getHoverName()).withStyle(ChatFormatting.AQUA));
        if (filter.cost() > 0)
            lines.add(Component.translatable("gui.createevenmorerecipes.logistics_node.cost", filter.cost()).withStyle(ChatFormatting.AQUA));
        return lines;
    }
}
