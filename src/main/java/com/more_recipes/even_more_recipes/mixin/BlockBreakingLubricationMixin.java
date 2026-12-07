package com.more_recipes.even_more_recipes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.more_recipes.even_more_recipes.lubrication.Lubrications;
import com.simibubi.create.content.kinetics.base.BlockBreakingKineticBlockEntity;

/** Lubrication: a placed Drill's or Saw's block-breaking speed is x the lubricant speed (Steel Drill / Saw included). */
@Mixin(BlockBreakingKineticBlockEntity.class)
public abstract class BlockBreakingLubricationMixin {

    @ModifyReturnValue(method = "getBreakSpeed", at = @At("RETURN"), remap = false)
    private float createevenmorerecipes$lubricate(float speed) {
        return speed * Lubrications.speedFactor((BlockBreakingKineticBlockEntity) (Object) this);
    }
}
