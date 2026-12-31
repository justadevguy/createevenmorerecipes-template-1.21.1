package com.more_recipes.even_more_recipes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.more_recipes.even_more_recipes.supply.tracking.Tracking;
import com.simibubi.create.content.logistics.packager.PackagerBlockEntity;
import com.simibubi.create.content.logistics.packager.repackager.RepackagerBlockEntity;

import net.minecraft.world.item.ItemStack;

/**
 * Tracking: a tracked box a packager takes in has arrived. The Repackager overrides {@code unwrapBox} without calling
 * super, so it is a second target. Our Fluid Packager calls Tracking itself.
 */
@Mixin({PackagerBlockEntity.class, RepackagerBlockEntity.class})
public abstract class PackagerUnwrapTrackingMixin {

    @Inject(method = "unwrapBox", at = @At("RETURN"), remap = false)
    private void createevenmorerecipes$trackArrival(ItemStack box, boolean simulate, CallbackInfoReturnable<Boolean> cir) {
        PackagerBlockEntity self = (PackagerBlockEntity) (Object) this;
        if (!simulate && cir.getReturnValueZ())
            Tracking.delivered(self.getLevel(), self.getBlockPos(), box);
    }
}
