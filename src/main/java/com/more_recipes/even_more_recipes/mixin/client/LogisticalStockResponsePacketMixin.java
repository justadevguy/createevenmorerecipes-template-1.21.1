package com.more_recipes.even_more_recipes.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.more_recipes.even_more_recipes.advanced_logistics.client.PortableTickerClient;
import com.more_recipes.even_more_recipes.advanced_logistics.portable.PortableStockTicker;
import com.simibubi.create.content.logistics.stockTicker.LogisticalStockResponsePacket;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;

/** Stock sent to a Portable Stock Ticker's virtual position goes to the open screen's virtual ticker. */
@Mixin(LogisticalStockResponsePacket.class)
public abstract class LogisticalStockResponsePacketMixin {

    @WrapOperation(method = "handle(Lnet/minecraft/client/player/LocalPlayer;)V",
        at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/multiplayer/ClientLevel;getBlockEntity(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/entity/BlockEntity;"),
        remap = false)
    private BlockEntity createevenmorerecipes$virtualTicker(ClientLevel level, BlockPos pos, Operation<BlockEntity> original) {
        if (PortableStockTicker.VIRTUAL_POS.equals(pos))
            return PortableTickerClient.openTicker();
        return original.call(level, pos);
    }
}
