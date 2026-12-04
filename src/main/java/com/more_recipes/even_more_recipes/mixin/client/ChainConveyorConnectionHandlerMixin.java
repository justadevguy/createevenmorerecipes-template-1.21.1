package com.more_recipes.even_more_recipes.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.more_recipes.even_more_recipes.network.chain.ReinforcedChains;
import com.simibubi.create.content.kinetics.chainConveyor.ChainConveyorConnectionHandler;

import net.minecraft.world.item.ItemStack;

/** Client side of connecting chain conveyors: Reinforced Chain works like chain and may span twice as far. */
@Mixin(ChainConveyorConnectionHandler.class)
public abstract class ChainConveyorConnectionHandlerMixin {

    @ModifyReturnValue(method = "isChain", at = @At("RETURN"), remap = false)
    private static boolean createevenmorerecipes$reinforcedChain(boolean chain, ItemStack stack) {
        return chain || ReinforcedChains.isReinforcedChain(stack);
    }

    /** The first config read is {@code maxChainConveyorLength}. */
    @ModifyExpressionValue(method = "validateAndConnect", at = @At(value = "INVOKE",
        target = "Lnet/createmod/catnip/config/ConfigBase$ConfigInt;get()Ljava/lang/Object;", ordinal = 0), remap = false)
    private static Object createevenmorerecipes$reinforcedLength(Object length, @Local(argsOnly = true) ItemStack chain) {
        return ReinforcedChains.maxLength((Integer) length, ReinforcedChains.isReinforcedChain(chain));
    }
}
