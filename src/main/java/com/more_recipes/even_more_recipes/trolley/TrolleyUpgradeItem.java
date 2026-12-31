package com.more_recipes.even_more_recipes.trolley;

import java.util.List;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/** A Trolley Bearing, Rack or Lock: applied to a trolley at an anvil ({@link TrolleyUpgradeEvents}). */
public class TrolleyUpgradeItem extends Item {

    private final TrolleyUpgrade upgrade;

    public TrolleyUpgradeItem(Properties properties, TrolleyUpgrade upgrade) {
        super(properties);
        this.upgrade = upgrade;
    }

    public TrolleyUpgrade upgrade() {
        return upgrade;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        tooltip.add(Component.translatable("createevenmorerecipes.trolley.upgrade_anvil").withStyle(ChatFormatting.GRAY));
    }
}
