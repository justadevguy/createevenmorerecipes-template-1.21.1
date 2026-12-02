package com.more_recipes.even_more_recipes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.more_recipes.even_more_recipes.compressed_tank.CompressedFluidTankBlockEntity;
import com.simibubi.create.content.fluids.tank.FluidTankBlockEntity;

/**
 * Create works out tank capacity from one static setting, getCapacityMultiplier() (buckets per block).
 * Every place a tank uses it, we multiply it by 10 when the tank is a Compressed Fluid Tank.
 */
@Mixin(FluidTankBlockEntity.class)
public abstract class FluidTankBlockEntityMixin {

    @WrapOperation(
        method = {"createInventory", "applyFluidTankSize", "read", "getTankSize"},
        at = @At(value = "INVOKE",
            target = "Lcom/simibubi/create/content/fluids/tank/FluidTankBlockEntity;getCapacityMultiplier()I"),
        remap = false)
    private int createevenmorerecipes$compressedCapacity(Operation<Integer> original) {
        int capacity = original.call();
        if ((Object) this instanceof CompressedFluidTankBlockEntity)
            return CompressedFluidTankBlockEntity.scaleCapacity(capacity);
        return capacity;
    }
}
