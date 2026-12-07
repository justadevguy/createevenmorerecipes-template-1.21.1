package com.more_recipes.even_more_recipes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.more_recipes.even_more_recipes.lubrication.Lubrications;
import com.simibubi.create.content.kinetics.millstone.MillstoneBlockEntity;

/**
 * Lubrication: the Millstone's timer step in {@code tick} is x the lubricant's speed. The step is an int as low as 1,
 * so the fraction is carried to the next tick (1.25x at a step of 1 = 1, 1, 1, 2, ...). Covers the Compressed Millstone.
 */
@Mixin(MillstoneBlockEntity.class)
public abstract class MillstoneLubricationMixin {

    @Unique
    private float createevenmorerecipes$carry;

    @WrapOperation(method = "tick", at = @At(value = "INVOKE",
        target = "Lcom/simibubi/create/content/kinetics/millstone/MillstoneBlockEntity;getProcessingSpeed()I"),
        remap = false)
    private int createevenmorerecipes$lubricatedStep(MillstoneBlockEntity self, Operation<Integer> original) {
        int step = original.call(self);
        float factor = Lubrications.speedFactor(self);
        if (factor == 1) {
            createevenmorerecipes$carry = 0;
            return step;
        }
        float exact = step * factor + createevenmorerecipes$carry;
        int whole = (int) exact;
        createevenmorerecipes$carry = exact - whole;
        return whole;
    }
}
