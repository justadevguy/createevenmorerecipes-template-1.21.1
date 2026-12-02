package com.more_recipes.even_more_recipes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.more_recipes.even_more_recipes.compressed_frogport.CompressedFrogportBlockEntity;
import com.tterrag.registrate.util.entry.BlockEntityEntry;

import net.minecraft.world.level.block.entity.BlockEntity;

/** Chain conveyor targets accept Compressed Frogports (Create tests for its own frogport block entity type). */
@Mixin(targets = "com.simibubi.create.content.logistics.packagePort.PackagePortTarget$ChainConveyorFrogportTarget")
public abstract class ChainConveyorFrogportTargetMixin {

    @WrapOperation(method = "canSupport", at = @At(value = "INVOKE",
        target = "Lcom/tterrag/registrate/util/entry/BlockEntityEntry;is(Lnet/minecraft/world/level/block/entity/BlockEntity;)Z"), remap = false)
    private boolean createevenmorerecipes$compressedFrogport(BlockEntityEntry<?> entry, BlockEntity be, Operation<Boolean> original) {
        return original.call(entry, be) || be instanceof CompressedFrogportBlockEntity;
    }
}
