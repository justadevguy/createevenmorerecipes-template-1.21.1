package com.more_recipes.even_more_recipes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.simibubi.create.content.kinetics.KineticNetwork;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;

/**
 * Seal Kit (Bits & Bobs): a Workshop machine with a Seal Kit fitted and nothing to do counts as no stress on the network.
 * Applied here, like {@link KineticNetworkBuffMixin}, so every {@code calculateStressApplied} override is covered;
 * {@code WorkshopMachineBlockEntity.sealTick} calls {@code updateStress} when the machine goes idle or starts working.
 */
@Mixin(value = KineticNetwork.class, remap = false)
public abstract class KineticNetworkSealMixin {

    @ModifyReturnValue(method = "getActualStressOf", at = @At("RETURN"))
    private float createevenmorerecipes$sealIdle(float stress, KineticBlockEntity be) {
        return stress > 0 && be instanceof WorkshopMachineBlockEntity<?> machine && machine.isSealedIdle() ? 0 : stress;
    }
}
