package com.more_recipes.even_more_recipes.supply;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.neoforged.neoforge.fluids.FluidStack;

import java.util.List;

/** The stand-in: named after its fluid, so Stock Keeper search finds it. Never obtainable. */
public class FluidStockItem extends Item {

    public FluidStockItem(Properties properties) {
        super(properties);
    }

    @Override
    public Component getName(ItemStack stack) {
        FluidStack fluid = FluidStock.fluid(stack);
        return fluid.isEmpty() ? super.getName(stack) : fluid.getHoverName();
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.createevenmorerecipes.fluid_stock").withStyle(ChatFormatting.GRAY));
    }
}
