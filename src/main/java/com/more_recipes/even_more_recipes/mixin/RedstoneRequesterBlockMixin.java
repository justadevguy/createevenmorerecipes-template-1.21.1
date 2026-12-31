package com.more_recipes.even_more_recipes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.more_recipes.even_more_recipes.advanced_logistics.requester.AdvancedRequester;
import com.more_recipes.even_more_recipes.logistics2.orders.OrderSlips;
import com.simibubi.create.content.logistics.redstoneRequester.RedstoneRequesterBlock;
import com.simibubi.create.content.logistics.stockTicker.PackageOrderWithCrafts;
import com.simibubi.create.content.logistics.stockTicker.StockTickerBlockEntity;

import net.minecraft.server.level.ServerPlayer;

/** A Stock Ticker encoding an order onto an Advanced Redstone Requester appends it to the item's order list. */
@Mixin(RedstoneRequesterBlock.class)
public abstract class RedstoneRequesterBlockMixin {

    @Inject(method = "programRequester", at = @At("HEAD"), cancellable = true, remap = false)
    private static void createevenmorerecipes$advancedRequester(ServerPlayer player, StockTickerBlockEntity ticker,
                                                                PackageOrderWithCrafts order, String address, CallbackInfo ci) {
        if (OrderSlips.program(player, ticker, order, address) || AdvancedRequester.program(player, ticker, order, address))
            ci.cancel();
    }
}
