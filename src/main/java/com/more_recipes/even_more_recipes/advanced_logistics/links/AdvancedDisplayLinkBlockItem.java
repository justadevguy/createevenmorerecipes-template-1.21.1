package com.more_recipes.even_more_recipes.advanced_logistics.links;

import java.util.List;

import com.more_recipes.even_more_recipes.advanced_logistics.TooltipBlockItem;
import com.simibubi.create.content.redstone.displayLink.DisplayLinkBlockItem;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.block.Block;

/**
 * Create's click-to-link item with a longer reach. Create checks it in {@code ClickToLinkBlockItem.useOn} on both
 * sides. Never return -1 here: Create treats that as "unlimited" and also skips its same-dimension check.
 */
public class AdvancedDisplayLinkBlockItem extends DisplayLinkBlockItem {

    public AdvancedDisplayLinkBlockItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public int getMaxDistanceFromSelection() {
        return super.getMaxDistanceFromSelection() * AdvancedDisplayLink.RANGE_MULTIPLIER;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        TooltipBlockItem.addTooltip(this, tooltip);
    }
}
