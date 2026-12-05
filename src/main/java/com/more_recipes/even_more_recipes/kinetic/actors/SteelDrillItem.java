package com.more_recipes.even_more_recipes.kinetic.actors;

import java.util.List;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.block.Block;

/** The Steel Drill's item: glints and lists its Fortune or Silk Touch. */
public class SteelDrillItem extends BlockItem {

    public SteelDrillItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return stack.has(SteelActors.DRILL_ENCHANTMENT) || super.isFoil(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        DrillEnchantment enchantment = stack.get(SteelActors.DRILL_ENCHANTMENT);
        if (enchantment != null)
            tooltip.add(enchantment.displayName().copy().withStyle(ChatFormatting.GRAY));
    }
}
