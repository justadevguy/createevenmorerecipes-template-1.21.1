package com.more_recipes.even_more_recipes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.more_recipes.even_more_recipes.compressed_pipes.CompressedPumpBlock;
import com.more_recipes.even_more_recipes.compressed_pipes.CompressedPumpBlockEntity;
import com.simibubi.create.content.fluids.pump.PumpBlockEntity;

/** The pressure on the pump's own two sides: also 10x for a Compressed Mechanical Pump. */
@Mixin(targets = "com.simibubi.create.content.fluids.pump.PumpBlockEntity$PumpFluidTransferBehaviour")
public abstract class PumpFluidTransferBehaviourMixin {

    @WrapOperation(method = "tick",
        at = @At(value = "INVOKE",
            target = "Lcom/simibubi/create/content/fluids/pump/PumpBlockEntity;getSpeed()F"),
        remap = false)
    private float createevenmorerecipes$compressedPressure(PumpBlockEntity pump, Operation<Float> original) {
        float speed = original.call(pump);
        return pump instanceof CompressedPumpBlockEntity ? speed * CompressedPumpBlock.PRESSURE_MULTIPLIER : speed;
    }
}
