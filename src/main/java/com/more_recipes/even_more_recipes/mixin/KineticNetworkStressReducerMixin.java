package com.more_recipes.even_more_recipes.mixin;

import java.util.HashMap;
import java.util.Map;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.more_recipes.even_more_recipes.kinetic.storage.FlywheelAccumulatorBlockEntity;
import com.more_recipes.even_more_recipes.millworks.api.StressReducers;
import com.simibubi.create.content.kinetics.KineticNetwork;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;

import net.minecraft.core.BlockPos;

/**
 * Millworks Bronze Shaft Bushings ({@link StressReducers}): every member's positive stress is reduced by the network's
 * total reduction. Negative contributions and Flywheel Accumulators are untouched, as with Gear Oil.
 */
@Mixin(KineticNetwork.class)
public abstract class KineticNetworkStressReducerMixin implements StressReducers.ReducedNetwork {

    @Unique
    private final Map<BlockPos, float[]> createevenmorerecipes$reducers = new HashMap<>();

    @Unique
    private float createevenmorerecipes$reduction;

    @Override
    public Map<BlockPos, float[]> createevenmorerecipes$reducers() {
        return createevenmorerecipes$reducers;
    }

    @Override
    public float createevenmorerecipes$reduction() {
        return createevenmorerecipes$reduction;
    }

    @Override
    public void createevenmorerecipes$setReduction(float reduction) {
        createevenmorerecipes$reduction = reduction;
    }

    @ModifyReturnValue(method = "getActualStressOf", at = @At("RETURN"), remap = false)
    private float createevenmorerecipes$reduceStress(float stress, KineticBlockEntity be) {
        if (stress <= 0 || createevenmorerecipes$reduction <= 0 || be instanceof FlywheelAccumulatorBlockEntity)
            return stress;
        return stress * (1 - createevenmorerecipes$reduction);
    }
}
