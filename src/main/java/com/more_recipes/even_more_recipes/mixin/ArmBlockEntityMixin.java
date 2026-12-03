package com.more_recipes.even_more_recipes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.more_recipes.even_more_recipes.advanced_logistics.arm.AdvancedArm;
import com.simibubi.create.content.kinetics.mechanicalArm.ArmBlockEntity;

/**
 * Advanced Mechanical Arm and Compressed Dual Mechanical Arm (hand A) speed: scales the clamped speed Create adds to the arm's movement progress each tick
 * ({@code Math.min(256, |speed|) / 1024}). Runs on both sides, because the client animates from its own progress.
 */
@Mixin(ArmBlockEntity.class)
public abstract class ArmBlockEntityMixin {

    @ModifyExpressionValue(method = "tickMovementProgress", at = @At(value = "INVOKE", target = "Ljava/lang/Math;min(FF)F"),
        remap = false)
    private float createevenmorerecipes$advancedSpeed(float speed) {
        return speed * AdvancedArm.speedMultiplier((ArmBlockEntity) (Object) this);
    }
}
