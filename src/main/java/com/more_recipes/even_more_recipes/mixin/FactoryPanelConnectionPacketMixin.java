package com.more_recipes.even_more_recipes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.more_recipes.even_more_recipes.advanced_gauge.GaugeTier;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelConnectionPacket;

/**
 * The server only accepts a gauge connection from a player within this distance of the receiving gauge (Create:
 * 40). Our gauge tiers connect further apart (up to GaugeTier.maxRange()), and the player stands at the other end.
 */
@Mixin(FactoryPanelConnectionPacket.class)
public abstract class FactoryPanelConnectionPacketMixin {

    @ModifyReturnValue(method = "maxRange", at = @At("RETURN"), remap = false)
    private int createevenmorerecipes$advancedRange(int range) {
        return Math.max(range, GaugeTier.maxRange() + 8);
    }
}
