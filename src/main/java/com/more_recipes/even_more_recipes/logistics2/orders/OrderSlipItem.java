package com.more_recipes.even_more_recipes.logistics2.orders;

import java.util.List;

import com.more_recipes.even_more_recipes.logistics2.Logistics2;

import net.minecraft.network.chat.Component;
import net.minecraft.ChatFormatting;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/**
 * A saved order on a card. Hold it in a Stock Ticker's request screen and "Configure" writes the screen's order onto
 * it (like a Redstone Requester); an Order Reader sends it, an Order Remote carries a bank of them. Sneak-use in the
 * air wipes it for reuse.
 */
public class OrderSlipItem extends Item {

    public OrderSlipItem(Properties properties) {
        super(properties);
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return OrderSlips.data(stack) != null;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.isShiftKeyDown() && OrderSlips.data(stack) != null) {
            if (!level.isClientSide) {
                stack.remove(Logistics2.ORDER_SLIP_DATA.get());
                player.displayClientMessage(Component.translatable("message.createevenmorerecipes.order_slip.cleared"), true);
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        }
        return super.use(level, player, hand);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        OrderSlipData data = OrderSlips.data(stack);
        if (data == null) {
            tooltip.add(Component.translatable("tooltip.createevenmorerecipes.order_slip.blank").withStyle(ChatFormatting.GRAY));
            return;
        }
        OrderSlips.addTooltip(data, tooltip);
        tooltip.add(Component.translatable("tooltip.createevenmorerecipes.order_slip.clear").withStyle(ChatFormatting.DARK_GRAY));
    }
}
