package com.more_recipes.even_more_recipes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.more_recipes.even_more_recipes.compressed_packager.CompressedPackager;
import com.tterrag.registrate.util.entry.BlockEntry;

import net.minecraft.world.level.block.state.BlockState;

/** Mechanical Arms can take from and insert into a Compressed Packager, as with Create's packager. */
@Mixin(targets = "com.simibubi.create.content.kinetics.mechanicalArm.AllArmInteractionPointTypes$PackagerType")
public abstract class ArmPackagerPointTypeMixin {

    @WrapOperation(method = "canCreatePoint", at = @At(value = "INVOKE",
        target = "Lcom/tterrag/registrate/util/entry/BlockEntry;has(Lnet/minecraft/world/level/block/state/BlockState;)Z"), remap = false)
    private boolean createevenmorerecipes$compressedPackager(BlockEntry<?> entry, BlockState state, Operation<Boolean> original) {
        return CompressedPackager.isPackager(entry, state, original.call(entry, state));
    }
}
