package com.more_recipes.even_more_recipes.trolley;

import java.util.List;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/** The Cargo Filter upgrade: use it with a filter (or any item) in the other hand to copy that filter; sneak + use clears it. */
public class CargoFilterItem extends TrolleyUpgradeItem {

    public CargoFilterItem(Properties properties) {
        super(properties.stacksTo(1), TrolleyUpgrade.CARGO_FILTER);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        ItemStack other = player.getItemInHand(hand == InteractionHand.MAIN_HAND ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND);
        if (player.isShiftKeyDown()) {
            if (stack.remove(Trolleys.FILTER) == null)
                return InteractionResultHolder.pass(stack);
            player.displayClientMessage(Component.translatable("createevenmorerecipes.trolley.cargo_filter.cleared"), true);
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        }
        if (other.isEmpty() || other.getItem() instanceof TrolleyItem || other.getItem() instanceof TrolleyUpgradeItem) {
            player.displayClientMessage(Component.translatable("createevenmorerecipes.trolley.cargo_filter.help"), true);
            return InteractionResultHolder.pass(stack);
        }
        CargoFilter filter = new CargoFilter(other);
        stack.set(Trolleys.FILTER, filter);
        player.displayClientMessage(Component.translatable("createevenmorerecipes.trolley.cargo_filter.set", filter.name()), true);
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        CargoFilter filter = stack.get(Trolleys.FILTER);
        tooltip.add(filter == null
            ? Component.translatable("createevenmorerecipes.trolley.cargo_filter.blank").withStyle(ChatFormatting.DARK_GRAY)
            : Component.translatable("createevenmorerecipes.trolley.cargo_filter.set", filter.name()).withStyle(ChatFormatting.AQUA));
        super.appendHoverText(stack, context, tooltip, flag);
    }
}
