package com.more_recipes.even_more_recipes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.more_recipes.even_more_recipes.compressed_pipes.CompressedPumpBlock;
import com.more_recipes.even_more_recipes.compressed_pipes.CompressedPumpBlockEntity;
import com.simibubi.create.content.fluids.pump.PumpBlockEntity;

/**
 * Create's pump pressure equals its RPM, and the flow rate is pressure / 2 mB per tick.
 * A Compressed Mechanical Pump creates 10x the pressure, so it moves 10x the fluid.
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
        float speed = original.call(pump);
        return pump instanceof CompressedPumpBlockEntity ? speed * CompressedPumpBlock.PRESSURE_MULTIPLIER : speed;
    }
}
