package com.more_recipes.even_more_recipes.mixin;

import java.util.List;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.more_recipes.even_more_recipes.supply.tracking.Tracking;
import com.simibubi.create.content.logistics.packager.PackagingRequest;
import com.simibubi.create.content.logistics.packager.repackager.RepackagerBlockEntity;

/**
 * Tracking: a numbered box a Repackager passes on whole is on its way again (taking it in marked it delivered). Create's
 * {@code attemptToSend} reaches its last return only with such a box on the tray, after the sign's address is on it.
 */
@Mixin(RepackagerBlockEntity.class)
public abstract class RepackagerTrackingMixin {

    @Inject(method = "attemptToSend", at = @At("TAIL"), remap = false)
    private void createevenmorerecipes$passedOn(List<PackagingRequest> requests, CallbackInfo ci) {
        RepackagerBlockEntity self = (RepackagerBlockEntity) (Object) this;
        if (Tracking.numberOf(self.heldBox) != 0)
            Tracking.packed(self.getLevel(), self.getBlockPos(), self.heldBox);
    }
}
