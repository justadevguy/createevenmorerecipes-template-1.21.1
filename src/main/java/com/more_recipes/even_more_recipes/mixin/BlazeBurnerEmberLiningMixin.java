package com.more_recipes.even_more_recipes.mixin;

import com.more_recipes.even_more_recipes.maintenance.MachineBuffs;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.more_recipes.even_more_recipes.quartz.ember.EmberLining;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlockEntity;

/**
 * Quartz update Q11: an Ember Lining (Create Blaze Burner) or an Ember Core (Extreme Blaze Burner, while Ultra)
 * halves fuel use by skipping the burn-time decrement on odd game ticks ({@link EmberLining#skipBurn}).
 *
 * The target is the first PUTFIELD of {@code remainingBurnTime} in {@code tick()}: {@code remainingBurnTime--},
 * server side, after the client and creative returns. Ordinal 1 (the Special -> Normal handover that sets 5000) is
 * left alone. The Extreme burner's tick calls super.tick(), so this covers both burners.
 */
@Mixin(value = BlazeBurnerBlockEntity.class, remap = false)
public abstract class BlazeBurnerEmberLiningMixin {

    @WrapOperation(method = "tick", at = @At(value = "FIELD",
        target = "Lcom/simibubi/create/content/processing/burner/BlazeBurnerBlockEntity;remainingBurnTime:I",
        opcode = Opcodes.PUTFIELD, ordinal = 0), remap = false)
    private void createevenmorerecipes$emberLining(BlazeBurnerBlockEntity self, int value, Operation<Void> original) {
        // Maintenance Fuel Economy skips a further share of the decrements (x4 at most with the lining).
        if (EmberLining.skipBurn(self) || !MachineBuffs.burnStep(self))
            return;
        original.call(self, value);
    }
}
