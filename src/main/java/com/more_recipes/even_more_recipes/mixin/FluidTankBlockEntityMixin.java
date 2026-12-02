package com.more_recipes.even_more_recipes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.more_recipes.even_more_recipes.compressed_tank.CompressedFluidTankBlockEntity;
import com.more_recipes.even_more_recipes.compressed_tank.CompressedBoiler;
import com.simibubi.create.content.fluids.tank.FluidTankBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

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

    /** Marks a compressed tank's boiler so it needs 10x water and runs Compressed Steam Engines. */
    @Inject(method = "<init>", at = @At("TAIL"), remap = false)
    private void createevenmorerecipes$markCompressedBoiler(BlockEntityType<?> type, BlockPos pos, BlockState state,
                                                           CallbackInfo ci) {
        if ((Object) this instanceof CompressedFluidTankBlockEntity tank)
            ((CompressedBoiler) tank.boiler).createevenmorerecipes$setCompressed(true);
    }
}
