package com.more_recipes.even_more_recipes.fluids.railtank;

import java.util.List;

import com.more_recipes.even_more_recipes.canister.Canisters;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.neoforged.neoforge.fluids.SimpleFluidContent;

/** The Rail Tank item: shows the fluid kept in its data component, in the Steel Drum's tooltip style. */
public class RailTankItem extends BlockItem {

    private static final int BAR_COLOR = 0x4FA3E0;

    private final int capacity;

    public RailTankItem(RailTankBlock block, Properties properties) {
        super(block, properties);
        this.capacity = block.capacity();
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
        return Math.min(13, Math.round(13f * contents(stack).getAmount() / capacity));
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return BAR_COLOR;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        SimpleFluidContent content = contents(stack);
        String key = "tooltip.createevenmorerecipes.steel_drum.";
        tooltip.add((content.isEmpty()
            ? Component.translatable(key + "empty", String.format("%,d", capacity))
            : Component.translatable(key + "contents", content.copy().getHoverName(),
                String.format("%,d", content.getAmount()), String.format("%,d", capacity)))
            .withStyle(ChatFormatting.GRAY));
    }
}
