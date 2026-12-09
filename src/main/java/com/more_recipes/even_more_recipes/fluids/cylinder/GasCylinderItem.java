package com.more_recipes.even_more_recipes.fluids.cylinder;

import java.util.List;

import com.more_recipes.even_more_recipes.canister.Canisters;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.neoforged.neoforge.fluids.SimpleFluidContent;

/**
 * A Gas Cylinder: a fluid container item (the Canisters' {@code fluid_content} component, holding only gases) that is
 * also the block item of the placeable cylinder: sneak-use on a block face places it.
 */
public class GasCylinderItem extends BlockItem {

    private static final int BAR_COLOR = 0xB8C4D0;

    public final int capacity;

    public GasCylinderItem(GasCylinderBlock block, Properties properties) {
        super(block, properties);
        this.capacity = block.capacity();
    }

    public static SimpleFluidContent contents(ItemStack stack) {
        return stack.getOrDefault(Canisters.FLUID_CONTENT.get(), SimpleFluidContent.EMPTY);
    }

    /** Only a sneaking player places it; a plain click is left to the block (tanks, pipes) clicked. */
    @Override
    public InteractionResult useOn(UseOnContext context) {
        if (context.getPlayer() != null && !context.getPlayer().isSecondaryUseActive())
            return InteractionResult.PASS;
        return super.useOn(context);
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
        String key = "tooltip.createevenmorerecipes.gas_cylinder.";
        tooltip.add((content.isEmpty()
            ? Component.translatable(key + "empty", String.format("%,d", capacity))
            : Component.translatable(key + "contents", content.copy().getHoverName(),
                String.format("%,d", content.getAmount()), String.format("%,d", capacity)))
            .withStyle(ChatFormatting.GRAY));
    }
}
