package com.more_recipes.even_more_recipes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.more_recipes.even_more_recipes.maintenance.MachineBuffs;
import com.simibubi.create.content.kinetics.KineticNetwork;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;

/**
 * Maintenance Damping: a damped machine's stress, and a damped generator's capacity, as the network counts them.
 * Applied here (not in {@code calculateStressApplied}) so every override is covered; {@code MachineBuffs} pushes
 * {@code updateStress} / {@code updateCapacity} when a buff starts or ends.
 */
@Mixin(value = KineticNetwork.class, remap = false)
public abstract class KineticNetworkBuffMixin {

    @ModifyReturnValue(method = "getActualStressOf", at = @At("RETURN"))
    private float createevenmorerecipes$dampStress(float stress, KineticBlockEntity be) {
        return stress > 0 ? stress * MachineBuffs.stressFactor(be) : stress;
    }

    @ModifyReturnValue(method = "getActualCapacityOf", at = @At("RETURN"))
    private float createevenmorerecipes$dampCapacity(float capacity, KineticBlockEntity be) {
        return capacity > 0 ? capacity * MachineBuffs.capacityFactor(be) : capacity;
    }
}
