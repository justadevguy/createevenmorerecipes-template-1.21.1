package com.more_recipes.even_more_recipes.components;

import java.util.List;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/** A small component (resistor, diode, ...): a plain item whose tooltip names the machine that makes it. */
public class ComponentPartItem extends Item {

    private final String machineId;

    public ComponentPartItem(Properties properties, String machineId) {
        super(properties);
        this.machineId = machineId;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        tooltip.add(Component.translatable("createevenmorerecipes.components.made_in",
            Component.translatable("block.createevenmorerecipes." + machineId)).withStyle(ChatFormatting.GRAY));
    }
}
