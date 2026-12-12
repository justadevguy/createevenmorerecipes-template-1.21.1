package com.more_recipes.even_more_recipes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.more_recipes.even_more_recipes.transport.chute.TieredChute;
import com.simibubi.create.content.logistics.chute.ChuteBlockEntity;

/**
 * Create links chutes by "is it a chute?", so a metal chute would hand items to, and take them from, any chute above or below.
 * A chute of one of our tiers links only to a chute of the same block entity type (Create's own chutes and Smart Chutes keep
 * linking to each other as before).
 */
@Mixin(ChuteBlockEntity.class)
public abstract class ChuteLinkMixin {

    @ModifyReturnValue(method = "getTargetChute", at = @At("RETURN"), remap = false)
    private ChuteBlockEntity createevenmorerecipes$sameTierTarget(ChuteBlockEntity linked) {
        return createevenmorerecipes$sameTierOnly(linked);
    }

    @ModifyReturnValue(method = "getInputChute", at = @At("RETURN"), remap = false)
    private ChuteBlockEntity createevenmorerecipes$sameTierInput(ChuteBlockEntity linked) {
        return createevenmorerecipes$sameTierOnly(linked);
    }

    private ChuteBlockEntity createevenmorerecipes$sameTierOnly(ChuteBlockEntity linked) {
        ChuteBlockEntity self = (ChuteBlockEntity) (Object) this;
        if (linked == null || linked.getType() == self.getType())
            return linked;
        if (linked instanceof TieredChute a && self instanceof TieredChute b)
            return a.chuteTier() == b.chuteTier() ? linked : null;
        return linked instanceof TieredChute || self instanceof TieredChute ? null : linked;
    }
}
