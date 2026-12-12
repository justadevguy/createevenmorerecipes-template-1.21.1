package com.more_recipes.even_more_recipes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.more_recipes.even_more_recipes.transport.funnel.TierFunnelBlockEntity;
import com.simibubi.create.content.logistics.funnel.FunnelBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.filtering.FilteringBehaviour;

/** Applies the metal funnels' tier numbers: the Brass Funnel's filter slot, a tier cooldown, and a tier stack when no count is set. */
@Mixin(FunnelBlockEntity.class)
public abstract class FunnelBlockEntityMixin {

    @Shadow
    private FilteringBehaviour filtering;

    @ModifyReturnValue(method = "supportsFiltering", at = @At("RETURN"), remap = false)
    private boolean createevenmorerecipes$tierFilter(boolean original) {
        return original || (Object) this instanceof TierFunnelBlockEntity;
    }

    @ModifyExpressionValue(method = "startCooldown", at = @At(value = "INVOKE",
        target = "Lnet/createmod/catnip/config/ConfigBase$ConfigInt;get()Ljava/lang/Object;"), remap = false)
    private Object createevenmorerecipes$tierCooldown(Object original) {
        return (Object) this instanceof TierFunnelBlockEntity tier ? (Object) tier.tier.funnelCooldown : original;
    }

    /** Create takes 1 item when no filter count is set (the Brass Funnel's behaviour); a metal funnel takes its tier stack. */
    @ModifyReturnValue(method = "getAmountToExtract", at = @At("RETURN"), remap = false)
    private int createevenmorerecipes$tierAmount(int original) {
        if ((Object) this instanceof TierFunnelBlockEntity tier && original == 1 && !filtering.isActive())
            return tier.tier.funnelAmount;
        return original;
    }
}
