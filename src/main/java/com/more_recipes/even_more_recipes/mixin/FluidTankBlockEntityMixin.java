package com.more_recipes.even_more_recipes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.more_recipes.even_more_recipes.tiered_fluids.TieredBoiler;
import com.more_recipes.even_more_recipes.tiered_fluids.TieredFluidTankBlockEntity;
import com.simibubi.create.content.fluids.tank.FluidTankBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Create works out tank capacity from one static setting, getCapacityMultiplier() (buckets per block).
 * Every place a tank uses it, we scale it by the tank's tier (10x for the compressed tiers).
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
        if ((Object) this instanceof TieredFluidTankBlockEntity tank)
            return tank.tier().scaleTankCapacity(capacity);
        return capacity;
    }

    /** Marks a tiered tank's boiler with its tier: it runs only engines of that tier (and compressed ones need 10x water). */
    @Inject(method = "<init>", at = @At("TAIL"), remap = false)
    private void createevenmorerecipes$markTieredBoiler(BlockEntityType<?> type, BlockPos pos, BlockState state,
                                                           CallbackInfo ci) {
        if ((Object) this instanceof TieredFluidTankBlockEntity tank)
            ((TieredBoiler) tank.boiler).createevenmorerecipes$setTier(tank.tier());
    }
}
