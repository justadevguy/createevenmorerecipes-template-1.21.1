package com.more_recipes.even_more_recipes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.more_recipes.even_more_recipes.postal.bell.DeliveryBellBlock;
import com.simibubi.create.content.logistics.packager.PackagerBlockEntity;

import net.minecraft.world.item.ItemStack;

/** A Packager that unpacks a package (not a simulation) rings the Delivery Bells next to it. */
@Mixin(PackagerBlockEntity.class)
public abstract class PackagerBlockEntityBellMixin {

    @Inject(method = "unwrapBox", at = @At("RETURN"), remap = false)
    private void createevenmorerecipes$bell(ItemStack box, boolean simulate, CallbackInfoReturnable<Boolean> cir) {
        PackagerBlockEntity self = (PackagerBlockEntity) (Object) this;
        if (!simulate && cir.getReturnValueZ() && self.getLevel() != null && !self.getLevel().isClientSide())
            DeliveryBellBlock.ringAround(self.getLevel(), self.getBlockPos());
    }
}
