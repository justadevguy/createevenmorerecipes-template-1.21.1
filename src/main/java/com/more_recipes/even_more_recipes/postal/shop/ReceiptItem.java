package com.more_recipes.even_more_recipes.postal.shop;

import java.util.List;

import com.more_recipes.even_more_recipes.postal.PostalShops;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/** A paper receipt a Till prints for a sale (see {@link ReceiptData}). Only a record: it has no use. */
public class ReceiptItem extends Item {

    public ReceiptItem(Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        ReceiptData data = stack.get(PostalShops.RECEIPT_DATA.get());
        if (data == null) {
            tooltip.add(Component.translatable("tooltip.createevenmorerecipes.receipt").withStyle(ChatFormatting.GRAY));
            return;
        }
        tooltip.add(Component.translatable("tooltip.createevenmorerecipes.receipt.shop", data.shop()).withStyle(ChatFormatting.GOLD));
        tooltip.add(Component.translatable("tooltip.createevenmorerecipes.receipt.bought", describe(data.goods())).withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.createevenmorerecipes.receipt.paid", describe(data.price())).withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.createevenmorerecipes.receipt.buyer", data.buyer(), data.day()).withStyle(ChatFormatting.DARK_GRAY));
    }

    /** "3x Bread". */
    public static Component describe(ItemStack stack) {
        return Component.literal(stack.getCount() + "x ").append(stack.getHoverName());
    }
}
