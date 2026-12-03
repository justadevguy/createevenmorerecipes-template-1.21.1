package com.more_recipes.even_more_recipes.advanced_logistics.portable;

import java.util.List;
import java.util.UUID;

import com.more_recipes.even_more_recipes.advanced_logistics.AdvancedLogistics;
import com.simibubi.create.content.logistics.packagerLink.LogisticallyLinkedBehaviour;
import com.simibubi.create.content.logistics.stockTicker.StockTickerBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

/**
 * Sneak-use on a Stock Ticker, Stock Link or other logistics block tunes it to that network (copying a ticker's
 * categories); use anywhere opens the network's request screen; sneak-use in the air clears it.
 */
public class PortableStockTickerItem extends Item {

    public PortableStockTickerItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        if (player == null || !player.isShiftKeyDown())
            return InteractionResult.PASS;
        Level level = context.getLevel();
        LogisticallyLinkedBehaviour link = BlockEntityBehaviour.get(level, context.getClickedPos(), LogisticallyLinkedBehaviour.TYPE);
        if (link == null || link.freqId == null)
            return InteractionResult.PASS;
        if (level.isClientSide)
            return InteractionResult.SUCCESS;
        if (!link.mayInteractMessage(player))
            return InteractionResult.SUCCESS;

        ItemStack stack = context.getItemInHand();
        CompoundTag data = PortableStockTicker.data(stack);
        UUID previous = PortableStockTicker.network(stack);
        if (!link.freqId.equals(previous))
            data.putString("PreviousAddress", "");
        data.putUUID("Network", link.freqId);
        if (level.getBlockEntity(context.getClickedPos()) instanceof StockTickerBlockEntity ticker)
            data.put("Categories", VirtualStockTicker.categoriesOf(ticker, level.registryAccess()));
        stack.set(AdvancedLogistics.PORTABLE_TICKER_DATA.get(), CustomData.of(data));
        player.displayClientMessage(Component.translatable("message.createevenmorerecipes.portable_stock_ticker.linked"), true);
        return InteractionResult.SUCCESS;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.isShiftKeyDown()) {
            if (PortableStockTicker.network(stack) == null)
                return InteractionResultHolder.pass(stack);
            if (!level.isClientSide) {
                stack.remove(AdvancedLogistics.PORTABLE_TICKER_DATA.get());
                player.displayClientMessage(Component.translatable("message.createevenmorerecipes.portable_stock_ticker.cleared"), true);
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        }
        if (player instanceof ServerPlayer serverPlayer)
            PortableStockTicker.open(serverPlayer, stack);
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return PortableStockTicker.network(stack) != null;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        boolean linked = PortableStockTicker.network(stack) != null;
        tooltip.add(Component.translatable(linked ? "tooltip.createevenmorerecipes.portable_stock_ticker.linked"
            : "tooltip.createevenmorerecipes.portable_stock_ticker.not_linked").withStyle(linked ? ChatFormatting.GOLD : ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.createevenmorerecipes.portable_stock_ticker").withStyle(ChatFormatting.GRAY));
    }
}
