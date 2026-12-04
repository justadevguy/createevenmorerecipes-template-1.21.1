package com.more_recipes.even_more_recipes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.more_recipes.even_more_recipes.compressed_frogport.CompressedFrogport;
import com.simibubi.create.content.logistics.packagePort.PackagePortBlockEntity;
import com.simibubi.create.content.logistics.packagePort.PackagePortPlacementPacket;

/** Server check of a newly placed frogport's target: our frogports reach further (Compressed 16, Cargo 24). */
@Mixin(PackagePortPlacementPacket.class)
public abstract class PackagePortPlacementPacketMixin {

    @ModifyExpressionValue(method = "handle", at = @At(value = "INVOKE",
        target = "Lnet/createmod/catnip/config/ConfigBase$ConfigInt;get()Ljava/lang/Object;"), remap = false)
    private Object createevenmorerecipes$longerRange(Object range, @Local PackagePortBlockEntity port) {
        return CompressedFrogport.range(range, CompressedFrogport.block(port));
    }
}
