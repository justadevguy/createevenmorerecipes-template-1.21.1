package com.more_recipes.even_more_recipes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.more_recipes.even_more_recipes.lubrication.Lubrications;
import com.simibubi.create.content.kinetics.crafter.MechanicalCrafterBlockEntity;

/** Lubrication: the Mechanical Crafter's countdown speed (4..250) is x the lubricant speed. */
@Mixin(MechanicalCrafterBlockEntity.class)
public abstract class MechanicalCrafterLubricationMixin {

    @ModifyReturnValue(method = "getCountDownSpeed", at = @At("RETURN"), remap = false)
    private int createevenmorerecipes$lubricate(int speed) {
        float factor = Lubrications.speedFactor((MechanicalCrafterBlockEntity) (Object) this);
        return factor == 1 || speed == 0 ? speed : Math.round(speed * factor);
    }
}
