package com.more_recipes.even_more_recipes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.more_recipes.even_more_recipes.lubrication.Lubrications;
import com.simibubi.create.content.kinetics.mixer.MechanicalMixerBlockEntity;

import net.minecraft.util.Mth;

/**
 * Lubrication: the Mixer's processing ticks ({@code Math.max(log2(512 / speed) * ceil(15 * duration / 100) + 1, 1)} in
 * {@code tick}) are divided by the lubricant speed, rounded up, at least 1. The fixed head animation around them is
 * not. Covers the Compressed and Parallel Mixers (they shorten the result afterwards).
 */
@Mixin(MechanicalMixerBlockEntity.class)
public abstract class MixerLubricationMixin {

    @ModifyExpressionValue(method = "tick", at = @At(value = "INVOKE", target = "Ljava/lang/Math;max(II)I"),
        remap = false)
    private int createevenmorerecipes$lubricate(int ticks) {
        float factor = Lubrications.speedFactor((MechanicalMixerBlockEntity) (Object) this);
        return factor == 1 ? ticks : Math.max(1, Mth.ceil(ticks / factor));
    }
}
