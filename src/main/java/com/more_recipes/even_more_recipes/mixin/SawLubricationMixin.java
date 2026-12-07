package com.more_recipes.even_more_recipes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.more_recipes.even_more_recipes.lubrication.Lubrications;
import com.simibubi.create.content.kinetics.saw.SawBlockEntity;

/** Lubrication: the Saw's item-processing step ({@code Mth.clamp(|speed| / 24, 1, 128)} in {@code tick}) is x the lubricant speed. */
@Mixin(SawBlockEntity.class)
public abstract class SawLubricationMixin {

    @ModifyExpressionValue(method = "tick", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/util/Mth;clamp(FFF)F"), remap = false)
    private float createevenmorerecipes$lubricate(float step) {
        return step * Lubrications.speedFactor((SawBlockEntity) (Object) this);
    }
}
