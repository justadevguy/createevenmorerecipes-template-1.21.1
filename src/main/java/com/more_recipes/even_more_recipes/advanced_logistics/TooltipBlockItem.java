package com.more_recipes.even_more_recipes.advanced_logistics;

import java.util.List;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.block.Block;

/** A block item with a one-line grey tooltip from the lang key {@code tooltip.<item id with dots>}. */
public class TooltipBlockItem extends BlockItem {

    public TooltipBlockItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        addTooltip(this, tooltip);
    }

    /** Adds the item's {@code tooltip.<namespace>.<path>} line; shared with items that can't extend this class. */
    public static void addTooltip(BlockItem item, List<Component> tooltip) {
        String key = item.getDescriptionId().replaceFirst("^block\\.", "tooltip.");
        tooltip.add(Component.translatable(key).withStyle(ChatFormatting.GRAY));
    }
}
