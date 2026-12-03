package com.more_recipes.even_more_recipes.advanced_logistics.requester;

import java.util.List;

import com.more_recipes.even_more_recipes.advanced_logistics.AdvancedLogistics;
import com.more_recipes.even_more_recipes.advanced_logistics.TooltipBlockItem;
import com.simibubi.create.content.logistics.BigItemStack;
import com.simibubi.create.content.logistics.redstoneRequester.AutoRequestData;
import com.simibubi.create.content.logistics.redstoneRequester.RedstoneRequesterBlockItem;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

/** Create's requester item (network tuning through Create), plus the list of encoded orders. */
public class AdvancedRequesterItem extends RedstoneRequesterBlockItem {

    public AdvancedRequesterItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        TooltipBlockItem.addTooltip(this, tooltip);
        List<AutoRequestData> orders = stack.getOrDefault(AdvancedLogistics.REQUEST_ORDERS.get(), List.of());
        for (int i = 0; i < orders.size(); i++) {
            List<BigItemStack> stacks = orders.get(i).encodedRequest().stacks();
            Component first = stacks.isEmpty() ? Component.literal("-")
                : stacks.get(0).stack.getHoverName().copy().append(" x" + stacks.get(0).count);
            tooltip.add(Component.translatable("tooltip.createevenmorerecipes.advanced_requester.order", i + 1, first,
                stacks.size() - 1, orders.get(i).encodedTargetAddress()).withStyle(ChatFormatting.GOLD));
        }
    }

    /** Create clears the item's network on sneak-use in the air; clear our orders with it. */
    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        InteractionResultHolder<ItemStack> result = super.use(level, player, hand);
        if (player.isShiftKeyDown())
            result.getObject().remove(AdvancedLogistics.REQUEST_ORDERS.get());
        return result;
    }
}
