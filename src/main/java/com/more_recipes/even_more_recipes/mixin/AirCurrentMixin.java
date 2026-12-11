package com.more_recipes.even_more_recipes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.more_recipes.even_more_recipes.fan_extension.FanBoost;
import com.more_recipes.even_more_recipes.growing.GrowingBlocks;
import com.more_recipes.even_more_recipes.nozzle.NozzleFeeds;
import com.simibubi.create.content.kinetics.fan.AirCurrent;

/**
 * Works out the speed-up for this fan before Create processes the items in its air current, and runs
 * Bulk Growing's block effects (see {@link GrowingBlocks}), which Create has no hook for. After every rebuild it
 * tells a nozzle the current ends on about it ({@link NozzleFeeds#offer}).
 */
@Mixin(value = AirCurrent.class, remap = false)
public abstract class AirCurrentMixin {

    /** This current's catalyst saplings and growable blocks, refreshed whenever Create rebuilds it. */
    @Unique
    private GrowingBlocks.Scan createevenmorerecipes$growing = GrowingBlocks.Scan.EMPTY;

    @Inject(method = "tick", at = @At("HEAD"))
    private void createevenmorerecipes$beginBoost(CallbackInfo ci) {
        AirCurrent self = (AirCurrent) (Object) this;
        FanBoost.begin(self.source);
        GrowingBlocks.tick(self, createevenmorerecipes$growing);
    }

    @Inject(method = "tick", at = @At("RETURN"))
    private void createevenmorerecipes$endBoost(CallbackInfo ci) {
        FanBoost.end(((AirCurrent) (Object) this).source);
    }

    /** Covers every return, including the early one when the fan stops (which clears the scan). */
    @Inject(method = "rebuild", at = @At("RETURN"))
    private void createevenmorerecipes$scanGrowing(CallbackInfo ci) {
        createevenmorerecipes$growing = GrowingBlocks.scan((AirCurrent) (Object) this);
        NozzleFeeds.offer((AirCurrent) (Object) this);
    }
}
