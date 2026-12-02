package com.more_recipes.even_more_recipes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.more_recipes.even_more_recipes.fan_extension.FanBoost;
import com.simibubi.create.content.kinetics.fan.AirCurrent;

/** Works out the speed-up for this fan before Create processes the items in its air current. */
@Mixin(AirCurrent.class)
public abstract class AirCurrentMixin {

    @Inject(method = "tick", at = @At("HEAD"))
    private void createevenmorerecipes$beginBoost(CallbackInfo ci) {
        FanBoost.begin(((AirCurrent) (Object) this).source);
    }

    @Inject(method = "tick", at = @At("RETURN"))
    private void createevenmorerecipes$endBoost(CallbackInfo ci) {
        FanBoost.end(((AirCurrent) (Object) this).source);
    }
}
