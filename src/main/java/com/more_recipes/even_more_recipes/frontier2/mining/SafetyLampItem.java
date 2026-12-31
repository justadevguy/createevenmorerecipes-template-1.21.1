package com.more_recipes.even_more_recipes.frontier2.mining;

import java.util.List;

import com.more_recipes.even_more_recipes.canister.Canisters;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.fluids.SimpleFluidContent;

/** The Safety Lamp item: keeps the oil it was picked up with (its data component) and shows it as a bar. */
public class SafetyLampItem extends BlockItem {

    private static final int BAR_COLOR = 0xF0C040;

    public SafetyLampItem(Block block, Properties properties) {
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
        return Math.min(13, Math.round(13f * contents(stack).getAmount() / SafetyLampBlockEntity.CAPACITY));
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return BAR_COLOR;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        SimpleFluidContent content = contents(stack);
        String key = "tooltip.createevenmorerecipes.safety_lamp.";
        tooltip.add((content.isEmpty()
            ? Component.translatable(key + "empty", String.format("%,d", SafetyLampBlockEntity.CAPACITY))
            : Component.translatable(key + "contents", String.format("%,d", content.getAmount()),
                String.format("%,d", SafetyLampBlockEntity.CAPACITY)))
            .withStyle(ChatFormatting.GRAY));
    }
}
