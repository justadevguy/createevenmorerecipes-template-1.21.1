package com.more_recipes.even_more_recipes.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.more_recipes.even_more_recipes.advanced_logistics.portable.VirtualStockTicker;
import com.more_recipes.even_more_recipes.advanced_logistics.requester.AdvancedRequester;
import com.simibubi.create.content.logistics.stockTicker.StockKeeperRequestScreen;
import com.simibubi.create.content.logistics.stockTicker.StockTickerBlockEntity;
import com.tterrag.registrate.util.entry.BlockEntry;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * Create's stock request screen:
 * <ul>
 *   <li>Advanced Redstone Requester: encodes orders (instead of sending them) while one is held.</li>
 *   <li>Portable Stock Ticker: its virtual ticker is never ticked by the world, so tick it here (the screen refreshes
 *   its stock off that counter), and don't close the screen for lack of a seated stock keeper.</li>
 * </ul>
 */
@Mixin(StockKeeperRequestScreen.class)
public abstract class StockKeeperRequestScreenMixin {

    @Shadow(remap = false)
    StockTickerBlockEntity blockEntity;

    // The constructor also tests for a Clipboard; isRequesterItem compares the entry.
    @WrapOperation(method = "<init>", at = @At(value = "INVOKE",
        target = "Lcom/tterrag/registrate/util/entry/BlockEntry;isIn(Lnet/minecraft/world/item/ItemStack;)Z"), remap = false)
    private boolean createevenmorerecipes$advancedRequester(BlockEntry<?> entry, ItemStack stack, Operation<Boolean> original) {
        return AdvancedRequester.isRequesterItem(entry, stack, original.call(entry, stack));
    }

    @Inject(method = "containerTick()V", at = @At("HEAD"), remap = false)
    private void createevenmorerecipes$tickVirtual(CallbackInfo ci) {
        if (blockEntity instanceof VirtualStockTicker ticker)
            ticker.clientTick();
    }

    // The only closeContainer call in containerTick: Create closes the screen when no stock keeper is seated.
    @WrapOperation(method = "containerTick()V", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/entity/player/Player;closeContainer()V"), remap = false)
    private void createevenmorerecipes$keepVirtualOpen(Player player, Operation<Void> original) {
        if (!(blockEntity instanceof VirtualStockTicker))
            original.call(player);
    }
}
