package com.more_recipes.even_more_recipes.mixin;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.more_recipes.even_more_recipes.advanced_logistics.portable.PortableStockTicker;
import com.more_recipes.even_more_recipes.advanced_logistics.portable.VirtualStockTicker;
import com.simibubi.create.foundation.blockEntity.SyncedBlockEntity;
import com.simibubi.create.foundation.networking.BlockEntityConfigurationPacket;
import com.simibubi.create.foundation.utility.AdventureUtil;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;

/**
 * Packets from a Portable Stock Ticker's request screen name the virtual ticker's position (below the world), which
 * Create would ignore: hand the stock-screen ones to the player's session ticker instead (see PortableStockTicker).
 */
@Mixin(BlockEntityConfigurationPacket.class)
public abstract class BlockEntityConfigurationPacketMixin {

    @Shadow(remap = false)
    @Final
    protected BlockPos pos;

    @Shadow(remap = false)
    protected abstract void applySettings(ServerPlayer player, SyncedBlockEntity be);

    @Inject(method = "handle(Lnet/minecraft/server/level/ServerPlayer;)V", at = @At("HEAD"), cancellable = true, remap = false)
    private void createevenmorerecipes$portableTicker(ServerPlayer player, CallbackInfo ci) {
        if (!PortableStockTicker.VIRTUAL_POS.equals(pos))
            return;
        ci.cancel();
        if (player == null || player.isSpectator() || AdventureUtil.isAdventure(player))
            return;
        if (!PortableStockTicker.isSessionPacket(this))
            return;
        VirtualStockTicker ticker = PortableStockTicker.session(player);
        if (ticker == null)
            return;
        applySettings(player, ticker);
        PortableStockTicker.persist(player, ticker);
    }
}
