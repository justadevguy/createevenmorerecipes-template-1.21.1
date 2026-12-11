package com.more_recipes.even_more_recipes.traps.tools;

import java.util.List;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/**
 * Upgrade module installed on lower-tier traps to grant player-kill loot and XP drops.
 */
public class ExecutionerModuleItem extends Item {

    public ExecutionerModuleItem(Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.createevenmorerecipes.executioner_module.desc")
                .withStyle(ChatFormatting.GRAY));
    }
}
