package com.more_recipes.even_more_recipes.frontier2.wood;

import java.util.List;

import com.more_recipes.even_more_recipes.canister.Canisters;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.fluids.SimpleFluidContent;

/** The barrel item: shows the fluid kept in its data component, in the Steel Drum's tooltip style. */
public class WoodenBarrelItem extends BlockItem {

    private static final int BAR_COLOR = 0x4FA3E0;

    public WoodenBarrelItem(Block block, Properties properties) {
        super(block, properties);
    }

    private static SimpleFluidContent contents(ItemStack stack) {
        return stack.getOrDefault(Canisters.FLUID_CONTENT.get(), SimpleFluidContent.EMPTY);
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return !contents(stack).isEmpty();
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return Math.min(13, Math.round(13f * contents(stack).getAmount() / WoodenBarrelBlockEntity.CAPACITY));
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return BAR_COLOR;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        SimpleFluidContent content = contents(stack);
        String key = "tooltip.createevenmorerecipes.wooden_barrel.";
        tooltip.add((content.isEmpty()
            ? Component.translatable(key + "empty", String.format("%,d", WoodenBarrelBlockEntity.CAPACITY))
            : Component.translatable(key + "contents", content.copy().getHoverName(),
                String.format("%,d", content.getAmount()), String.format("%,d", WoodenBarrelBlockEntity.CAPACITY)))
            .withStyle(ChatFormatting.GRAY));
    }
}
