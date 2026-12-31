package com.more_recipes.even_more_recipes.trolley;

import java.util.List;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/**
 * The Upgrade Template: use it with a trolley in the other hand to remember that trolley's upgrades ({@link UpgradeSetup});
 * sneak + use clears it. An Upgrade Bench that holds one gives every trolley that setup. It holds no upgrades itself.
 */
public class UpgradeTemplateItem extends Item {

    public UpgradeTemplateItem(Properties properties) {
        super(properties.stacksTo(1));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        ItemStack other = player.getItemInHand(hand == InteractionHand.MAIN_HAND ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND);
        if (player.isShiftKeyDown()) {
            if (stack.remove(Trolleys.SETUP) == null)
                return InteractionResultHolder.pass(stack);
            player.displayClientMessage(Component.translatable("createevenmorerecipes.trolley.template.cleared"), true);
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        }
        if (!(other.getItem() instanceof TrolleyItem)) {
            player.displayClientMessage(Component.translatable("createevenmorerecipes.trolley.template.help"), true);
            return InteractionResultHolder.pass(stack);
        }
        UpgradeSetup setup = UpgradeSetup.of(other);
        stack.set(Trolleys.SETUP, setup);
        player.displayClientMessage(Component.translatable("createevenmorerecipes.trolley.template.set", Integer.bitCount(setup.mask())), true);
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        UpgradeSetup setup = stack.get(Trolleys.SETUP);
        if (setup == null)
            tooltip.add(Component.translatable("createevenmorerecipes.trolley.template.blank").withStyle(ChatFormatting.DARK_GRAY));
        else if (setup.mask() == 0)
            tooltip.add(Component.translatable("createevenmorerecipes.trolley.template.bare").withStyle(ChatFormatting.GRAY));
        else
            setup.appendTo(tooltip);
    }
}
