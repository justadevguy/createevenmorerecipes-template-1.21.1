package com.more_recipes.even_more_recipes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.more_recipes.even_more_recipes.lubrication.Lubrications;
import com.simibubi.create.content.kinetics.deployer.DeployerBlockEntity;

/** Lubrication: the Deployer's timer speed (8..512, so rounding is harmless) is x the lubricant speed. */
@Mixin(DeployerBlockEntity.class)
public abstract class DeployerLubricationMixin {

    @ModifyReturnValue(method = "getTimerSpeed", at = @At("RETURN"), remap = false)
    private int createevenmorerecipes$lubricate(int speed) {
        float factor = Lubrications.speedFactor((DeployerBlockEntity) (Object) this);
        return factor == 1 ? speed : Math.round(speed * factor);
    }
}
