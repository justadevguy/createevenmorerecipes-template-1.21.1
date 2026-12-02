package com.more_recipes.even_more_recipes.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.more_recipes.even_more_recipes.compressed_packager.CompressedPackager;
import com.simibubi.create.content.logistics.packager.PackagerRenderer;
import com.tterrag.registrate.util.entry.BlockEntry;

import net.minecraft.world.level.block.state.BlockState;

/** The Compressed Packager uses the packager's tray, not the re-packager's (Create picks by block). */
@Mixin(PackagerRenderer.class)
public abstract class PackagerRendererMixin {

    @WrapOperation(method = "getTrayModel", at = @At(value = "INVOKE",
        target = "Lcom/tterrag/registrate/util/entry/BlockEntry;has(Lnet/minecraft/world/level/block/state/BlockState;)Z"), remap = false)
    private static boolean createevenmorerecipes$compressedPackager(BlockEntry<?> entry, BlockState state, Operation<Boolean> original) {
        return CompressedPackager.isPackager(entry, state, original.call(entry, state));
    }
}
