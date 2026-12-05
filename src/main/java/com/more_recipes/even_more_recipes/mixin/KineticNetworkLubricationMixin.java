package com.more_recipes.even_more_recipes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.more_recipes.even_more_recipes.kinetic.lubricator.LubricatedNetwork;
import com.more_recipes.even_more_recipes.kinetic.storage.FlywheelAccumulatorBlockEntity;
import com.simibubi.create.content.kinetics.KineticNetwork;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;

/**
 * Gear Oil: while a Lubricator keeps its network lubricated, every member's positive stress counts for 75%.
 * Negative contributions (a discharging accumulator) are untouched, and accumulators are skipped entirely so that
 * charging one costs the network exactly what it stores.
 */
@Mixin(KineticNetwork.class)
public abstract class KineticNetworkLubricationMixin implements LubricatedNetwork {

    @Unique
    private long createevenmorerecipes$lubricatedUntil = Long.MIN_VALUE;

    @Override
    public long createevenmorerecipes$getLubricatedUntil() {
        return createevenmorerecipes$lubricatedUntil;
    }

    @Override
    public void createevenmorerecipes$setLubricatedUntil(long gameTime) {
        createevenmorerecipes$lubricatedUntil = gameTime;
    }

    @ModifyReturnValue(method = "getActualStressOf", at = @At("RETURN"), remap = false)
    private float createevenmorerecipes$lubricate(float stress, KineticBlockEntity be) {
        if (stress <= 0 || createevenmorerecipes$lubricatedUntil == Long.MIN_VALUE
            || be instanceof FlywheelAccumulatorBlockEntity || be.getLevel() == null
            || be.getLevel().getGameTime() > createevenmorerecipes$lubricatedUntil)
            return stress;
        return stress * STRESS_FACTOR;
    }
}
