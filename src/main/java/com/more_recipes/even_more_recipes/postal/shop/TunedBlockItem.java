package com.more_recipes.even_more_recipes.postal.shop;

import java.util.List;

import com.more_recipes.even_more_recipes.advanced_logistics.TooltipBlockItem;
import com.simibubi.create.content.logistics.packagerLink.LogisticallyLinkedBlockItem;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.block.Block;

/** Create's tuned block item (use it on a Stock Link to tune it) with the usual one-line grey tooltip. */
public class TunedBlockItem extends LogisticallyLinkedBlockItem {

    public TunedBlockItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        TooltipBlockItem.addTooltip(this, tooltip);
    }
}
