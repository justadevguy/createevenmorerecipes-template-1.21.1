package com.more_recipes.even_more_recipes.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.more_recipes.even_more_recipes.compressed_frogport.CompressedFrogport;
import com.more_recipes.even_more_recipes.logistics_node.client.LogisticsNodeClient;
import com.simibubi.create.content.kinetics.chainConveyor.ChainConveyorInteractionHandler;
import com.tterrag.registrate.util.entry.BlockEntry;

import net.minecraft.world.item.ItemStack;

/**
 * Holding a Compressed Frogport highlights chain conveyor spots, and clicking one picks it as the target.
 * Holding a Logistics Node highlights chains too, and clicking one places, opens or (sneaking) removes its node.
 */
@Mixin(ChainConveyorInteractionHandler.class)
public abstract class ChainConveyorInteractionHandlerMixin {

    @WrapOperation(method = {"isActive", "onUse"}, at = @At(value = "INVOKE",
        target = "Lcom/tterrag/registrate/util/entry/BlockEntry;isIn(Lnet/minecraft/world/item/ItemStack;)Z"), remap = false)
    private static boolean createevenmorerecipes$compressedFrogport(BlockEntry<?> entry, ItemStack stack, Operation<Boolean> original) {
        return CompressedFrogport.isFrogportItem(entry, stack, original.call(entry, stack));
    }

    @ModifyReturnValue(method = "isActive", at = @At("RETURN"), remap = false)
    private static boolean createevenmorerecipes$logisticsNodeActive(boolean active) {
        return active || LogisticsNodeClient.holdingNode();
    }

    @Inject(method = "onUse", at = @At("HEAD"), cancellable = true, remap = false)
    private static void createevenmorerecipes$logisticsNodeUse(CallbackInfoReturnable<Boolean> cir) {
        if (LogisticsNodeClient.onChainUse())
            cir.setReturnValue(true);
    }
}
