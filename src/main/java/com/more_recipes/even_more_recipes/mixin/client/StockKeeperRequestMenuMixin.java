package com.more_recipes.even_more_recipes.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.more_recipes.even_more_recipes.advanced_logistics.client.PortableTickerClient;
import com.more_recipes.even_more_recipes.advanced_logistics.portable.PortableStockTicker;
import com.simibubi.create.content.logistics.stockTicker.StockKeeperRequestMenu;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.level.block.entity.BlockEntity;

/**
 * Create's request menu looks its ticker up in the client world; a Portable Stock Ticker's virtual ticker isn't
 * there, so build its client copy from the data the server appended to the menu data.
 */
@Mixin(StockKeeperRequestMenu.class)
public abstract class StockKeeperRequestMenuMixin {

    // Full descriptor: a bridge method returning Object has the same name.
    @WrapOperation(method = "createOnClient(Lnet/minecraft/network/RegistryFriendlyByteBuf;)Lcom/simibubi/create/content/logistics/stockTicker/StockTickerBlockEntity;",
        at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/multiplayer/ClientLevel;getBlockEntity(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/entity/BlockEntity;"),
        remap = false)
    private BlockEntity createevenmorerecipes$virtualTicker(ClientLevel level, BlockPos pos, Operation<BlockEntity> original,
                                                           @Local(argsOnly = true) RegistryFriendlyByteBuf buf) {
        if (PortableStockTicker.VIRTUAL_POS.equals(pos))
            return PortableTickerClient.ticker(buf);
        return original.call(level, pos);
    }
}
