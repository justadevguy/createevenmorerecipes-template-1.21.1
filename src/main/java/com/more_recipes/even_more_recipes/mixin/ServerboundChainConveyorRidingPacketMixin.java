package com.more_recipes.even_more_recipes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.more_recipes.even_more_recipes.network.chain.ReinforcedChains;
import com.simibubi.create.content.kinetics.chainConveyor.ServerboundChainConveyorRidingPacket;

/** A player riding a Reinforced Chain link can be twice as far from the conveyor it started from. */
@Mixin(ServerboundChainConveyorRidingPacket.class)
public abstract class ServerboundChainConveyorRidingPacketMixin {

    @ModifyReturnValue(method = "maxRange", at = @At("RETURN"), remap = false)
    private int createevenmorerecipes$reinforcedRange(int range) {
        return range * ReinforcedChains.LENGTH_MULTIPLIER;
    }
}
