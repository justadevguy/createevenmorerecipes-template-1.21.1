package com.more_recipes.even_more_recipes.postal.shop;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

import com.more_recipes.even_more_recipes.postal.PostalShops;
import com.simibubi.create.content.logistics.BigItemStack;
import com.simibubi.create.content.logistics.packager.InventorySummary;
import com.simibubi.create.content.logistics.packagerLink.LogisticallyLinkedBehaviour;
import com.simibubi.create.content.logistics.packagerLink.LogisticsManager;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.Filterable;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.WrittenBookItem;
import net.minecraft.world.item.component.WrittenBookContent;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

/**
 * A written book of what a logistics network holds. Use it on a Stock Link, Stock Ticker, Vending Machine or Order Lectern to
 * write down the stock at that moment (the network is remembered), sneak-use it in the air to take a fresh snapshot of the
 * same network, use it in the air to read it. The pages are the vanilla written-book component, so the vanilla book screen
 * shows them; the list is sorted by count and cut at {@link #MAX_PAGES} pages.
 */
public class StockCatalogItem extends WrittenBookItem {

    public static final int LINES_PER_PAGE = 11;
    public static final int MAX_PAGES = 50;
    private static final int NAME_LENGTH = 22;

    public StockCatalogItem(Properties properties) {
        super(properties);
    }

    @Override
    public Component getName(ItemStack stack) {
        return Component.translatable(getDescriptionId());
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.createevenmorerecipes.stock_catalog").withStyle(ChatFormatting.GRAY));
        if (stack.has(PostalShops.CATALOG_NETWORK.get()))
            tooltip.add(Component.translatable("tooltip.createevenmorerecipes.stock_catalog.tuned").withStyle(ChatFormatting.GOLD));
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        UUID network = null;
        LogisticallyLinkedBehaviour link = BlockEntityBehaviour.get(level, pos, LogisticallyLinkedBehaviour.TYPE);
        if (link != null) {
            if (!level.isClientSide && player != null && !link.mayInteractMessage(player))
                return InteractionResult.SUCCESS;
            network = link.freqId;
        } else if (level.getBlockEntity(pos) instanceof NetworkTuned tuned) {
            network = tuned.network();
        }
        if (network == null || player == null)
            return super.useOn(context);
        if (!level.isClientSide)
            snapshot((ServerPlayer) player, context.getItemInHand(), network);
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        UUID network = stack.get(PostalShops.CATALOG_NETWORK.get());
        if (network == null) {
            if (!level.isClientSide)
                player.displayClientMessage(Component.translatable("message.createevenmorerecipes.stock_catalog.blank").withStyle(ChatFormatting.RED), true);
            return InteractionResultHolder.fail(stack);
        }
        if (player.isShiftKeyDown()) {
            if (!level.isClientSide)
                snapshot((ServerPlayer) player, stack, network);
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        }
        return super.use(level, player, hand);
    }

    /** Writes the network's stock into the book, as seen right now. */
    public static void snapshot(ServerPlayer player, ItemStack stack, UUID network) {
        InventorySummary summary = LogisticsManager.getSummaryOfNetwork(network, true);
        List<BigItemStack> entries = new ArrayList<>(summary.getStacks());
        entries.removeIf(e -> com.more_recipes.even_more_recipes.supply.FluidStock.is(e.stack));
        entries.removeIf(entry -> entry.count <= 0);
        entries.sort(Comparator.comparingInt((BigItemStack entry) -> entry.count).reversed());
        List<Filterable<Component>> pages = new ArrayList<>();
        int capacity = LINES_PER_PAGE * MAX_PAGES;
        List<String> lines = new ArrayList<>();
        for (int i = 0; i < Math.min(entries.size(), capacity); i++) {
            BigItemStack entry = entries.get(i);
            String name = entry.stack.getHoverName().getString();
            if (name.length() > NAME_LENGTH)
                name = name.substring(0, NAME_LENGTH - 1) + "~";
            lines.add(entry.count + " " + name);
        }
        if (entries.size() > capacity)
            lines.add("+" + (entries.size() - capacity) + " ...");
        if (lines.isEmpty())
            lines.add(Component.translatable("message.createevenmorerecipes.stock_catalog.empty").getString());
        for (int i = 0; i < lines.size(); i += LINES_PER_PAGE)
            pages.add(Filterable.passThrough(Component.literal(String.join("\n", lines.subList(i, Math.min(lines.size(), i + LINES_PER_PAGE))))));
        stack.set(DataComponents.WRITTEN_BOOK_CONTENT, new WrittenBookContent(Filterable.passThrough("Stock Catalog"),
            player.getGameProfile().getName(), 0, pages, true));
        stack.set(PostalShops.CATALOG_NETWORK.get(), network);
        player.level().playSound(null, player.blockPosition(), SoundEvents.BOOK_PAGE_TURN, SoundSource.PLAYERS, 0.8F, 1.1F);
        player.displayClientMessage(Component.translatable("message.createevenmorerecipes.stock_catalog.written", entries.size())
            .withStyle(ChatFormatting.GOLD), true);
    }
}
