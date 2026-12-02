package com.more_recipes.even_more_recipes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.more_recipes.even_more_recipes.compressed_tank.CompressedFluidTankBlock;
import com.more_recipes.even_more_recipes.compressed_tank.CompressedFluidTankBlockEntity;
import com.simibubi.create.content.fluids.tank.FluidTankItem;

import net.minecraft.world.level.block.entity.BlockEntityType;

/** Makes Create's tank item code aware of the Compressed Fluid Tank. */
@Mixin(FluidTankItem.class)
public abstract class FluidTankItemMixin {

    /**
     * Placing a tank on top of a wide tank fills out the whole layer. Create looks the tank up by its own
     * block entity type; use ours for compressed tanks so they stack onto compressed tanks (and not onto normal ones).
     */
    @ModifyArg(method = "tryMultiPlace",
        at = @At(value = "INVOKE",
            target = "Lcom/simibubi/create/api/connectivity/ConnectivityHandler;partAt(Lnet/minecraft/world/level/block/entity/BlockEntityType;Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/entity/BlockEntity;"),
        index = 0, remap = false)
    private BlockEntityType<?> createevenmorerecipes$compressedTankType(BlockEntityType<?> type) {
        if (((FluidTankItem) (Object) this).getBlock() instanceof CompressedFluidTankBlock block)
            return block.getBlockEntityType();
        return type;
    }

    /** Fluid stored on a tank item (e.g. creative pick-block with data) is capped at one block's capacity. */
    @WrapOperation(method = "updateCustomBlockEntityTag",
        at = @At(value = "INVOKE",
            target = "Lcom/simibubi/create/content/fluids/tank/FluidTankBlockEntity;getCapacityMultiplier()I"),
        remap = false)
    private int createevenmorerecipes$compressedItemCapacity(Operation<Integer> original) {
        int capacity = original.call();
        if (((FluidTankItem) (Object) this).getBlock() instanceof CompressedFluidTankBlock)
            return CompressedFluidTankBlockEntity.scaleCapacity(capacity);
        return capacity;
    }
}
