package com.more_recipes.even_more_recipes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.more_recipes.even_more_recipes.lubrication.Lubrications;
import com.simibubi.create.content.kinetics.press.PressingBehaviour;

/**
 * Lubrication: a pressing machine's stroke step in {@code PressingBehaviour.tick} is x its block entity's lubricant
 * speed, the fraction carried to the next tick (the step can be 1). Runs on both sides with the synced lubricant, so
 * the head animation stays in step. Covers the Mechanical Press and every press built on the behaviour.
 */
@Mixin(PressingBehaviour.class)
public abstract class PressingBehaviourLubricationMixin {

    @Unique
    private float createevenmorerecipes$carry;

    @WrapOperation(method = "tick", at = @At(value = "INVOKE",
        target = "Lcom/simibubi/create/content/kinetics/press/PressingBehaviour;getRunningTickSpeed()I"),
        remap = false)
    private int createevenmorerecipes$lubricatedStep(PressingBehaviour self, Operation<Integer> original) {
        int step = original.call(self);
        float factor = Lubrications.speedFactor(self.blockEntity);
        if (factor == 1 || step == 0) {
            createevenmorerecipes$carry = 0;
            return step;
        }
        float exact = step * factor + createevenmorerecipes$carry;
        int whole = (int) exact;
        createevenmorerecipes$carry = exact - whole;
        return whole;
    }
}
