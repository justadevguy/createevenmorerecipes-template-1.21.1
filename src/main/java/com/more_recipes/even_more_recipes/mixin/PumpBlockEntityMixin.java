package com.more_recipes.even_more_recipes.mixin;

import com.more_recipes.even_more_recipes.maintenance.MachineBuffs;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.more_recipes.even_more_recipes.smart_pump.SmartPumpControl;
import com.more_recipes.even_more_recipes.tiered_fluids.FluidTier;
import com.simibubi.create.content.fluids.pump.PumpBlockEntity;

/**
 * Create's pump pressure equals its RPM, and the flow rate is pressure / 2 mB per tick.
 * A compressed-tier pump creates 10x the pressure, so it moves 10x the fluid.
 * (PumpFluidTransferBehaviourMixin does the same for the pressure on the pump's own sides.)
 */
@Mixin(PumpBlockEntity.class)
public abstract class PumpBlockEntityMixin {

    /** The pressure the pump spreads through its pipes. */
    @WrapOperation(method = "distributePressureTo",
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
