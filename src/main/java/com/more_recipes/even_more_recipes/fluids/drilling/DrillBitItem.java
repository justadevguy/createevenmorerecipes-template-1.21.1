package com.more_recipes.even_more_recipes.fluids.drilling;

import java.util.List;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/** A drill bit: reaches {@code reach} metres; its durability is the metres it can drill (one damage per metre). */
public class DrillBitItem extends Item {

    private final int reach;

    public DrillBitItem(Properties properties, int reach, int metres) {
        super(properties.durability(metres));
        this.reach = reach;
    }

    public int reach() {
        return reach;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("createevenmorerecipes.fluids.drilling.bit", reach,
            stack.getMaxDamage() - stack.getDamageValue()).withStyle(ChatFormatting.GRAY));
    }
}
