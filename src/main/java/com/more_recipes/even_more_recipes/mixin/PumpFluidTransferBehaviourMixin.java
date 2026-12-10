package com.more_recipes.even_more_recipes.mixin;

import com.more_recipes.even_more_recipes.maintenance.MachineBuffs;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.more_recipes.even_more_recipes.smart_pump.SmartPumpControl;
import com.more_recipes.even_more_recipes.tiered_fluids.FluidTier;
import com.simibubi.create.content.fluids.pump.PumpBlockEntity;

/** The pressure on the pump's own two sides: also 10x for a compressed-tier pump. */
@Mixin(targets = "com.simibubi.create.content.fluids.pump.PumpBlockEntity$PumpFluidTransferBehaviour")
public abstract class PumpFluidTransferBehaviourMixin {

    @WrapOperation(method = "tick",
        at = @At(value = "INVOKE",
            target = "Lcom/simibubi/create/content/fluids/pump/PumpBlockEntity;getSpeed()F"),
        remap = false)
    private float createevenmorerecipes$compressedPressure(PumpBlockEntity pump, Operation<Float> original) {
        if (pump instanceof SmartPumpControl smart && !smart.isPumping())
            return 0; // a Smart Mechanical Pump held still makes no pressure
        // Maintenance: speed buffs raise the pressure (and so the flow) like RPM does.
        float speed = original.call(pump) * MachineBuffs.speedFactor(pump);
        FluidTier tier = FluidTier.of(pump.getBlockState());
        return tier != null ? speed * tier.pumpPressureMultiplier() : speed;
    }
}
