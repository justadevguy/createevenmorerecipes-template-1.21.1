package com.more_recipes.even_more_recipes.trolley;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.ChatFormatting;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;

import java.util.List;

/**
 * A Hopper Trolley: a trolley that drops its cargo into whatever takes items under the rail parts it passes, up to
 * {@link Trolleys#HOPPER_STACKS} stacks per part. A Trolley Lock keeps it shut.
 */
public class HopperTrolleyItem extends TrolleyItem {

    public HopperTrolleyItem(Properties properties) {
        super(properties, Trolleys.HOPPER_SLOTS, RailTier.STEEL, 1.0f, Kind.GENERAL);
    }

    /** Moves up to {@link Trolleys#HOPPER_STACKS} stacks of {@code trolley}'s cargo into the inventory at {@code pos}. */
    static void drop(Level level, BlockPos pos, ItemStack trolley) {
        if (isEmpty(trolley) || isLocked(trolley))
            return;
        IItemHandler inventory = level.getCapability(Capabilities.ItemHandler.BLOCK, pos, Direction.UP);
        if (inventory == null)
            return;
        NonNullList<ItemStack> cargo = cargo(trolley);
        int stacks = 0;
        for (int i = 0; i < cargo.size() && stacks < Trolleys.HOPPER_STACKS; i++) {
            ItemStack stack = cargo.get(i);
            if (stack.isEmpty())
                continue;
            ItemStack left = ItemHandlerHelper.insertItem(inventory, stack, false);
            if (left.getCount() == stack.getCount())
                continue;
            cargo.set(i, left);
            stacks++;
        }
        if (stacks > 0)
            setCargo(trolley, cargo);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        tooltip.add(Component.translatable("createevenmorerecipes.trolley.hopper").withStyle(ChatFormatting.GRAY));
    }
}
