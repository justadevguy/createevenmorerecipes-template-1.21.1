package com.more_recipes.even_more_recipes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.more_recipes.even_more_recipes.network.postbox.CargoPostboxBlockEntity;
import com.tterrag.registrate.util.entry.BlockEntityEntry;

import net.minecraft.world.level.block.entity.BlockEntity;

/** Train stations accept the Cargo Postbox as a postbox (Create tests for its own block entity type). */
@Mixin(targets = "com.simibubi.create.content.logistics.packagePort.PackagePortTarget$TrainStationFrogportTarget")
public abstract class TrainStationFrogportTargetMixin {

    @WrapOperation(method = "canSupport", at = @At(value = "INVOKE",
        target = "Lcom/tterrag/registrate/util/entry/BlockEntityEntry;is(Lnet/minecraft/world/level/block/entity/BlockEntity;)Z"), remap = false)
    private boolean createevenmorerecipes$cargoPostbox(BlockEntityEntry<?> entry, BlockEntity be, Operation<Boolean> original) {
        return original.call(entry, be) || be instanceof CargoPostboxBlockEntity;
    }
}
