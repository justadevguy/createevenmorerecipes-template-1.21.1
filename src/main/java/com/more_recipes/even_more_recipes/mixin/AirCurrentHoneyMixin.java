package com.more_recipes.even_more_recipes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.more_recipes.even_more_recipes.workshop.honey.HiveSweetening;
import com.simibubi.create.content.kinetics.fan.AirCurrent;

/** Bulk Sweetening speeds up beehives (see {@link HiveSweetening}). Separate from AirCurrentMixin, which other stages share. */
@Mixin(value = AirCurrent.class, remap = false)
public abstract class AirCurrentHoneyMixin {

    /** The hives in this current's Sweetening stretch, refreshed whenever Create rebuilds it. */
    @Unique
    private long[] createevenmorerecipes$hives = HiveSweetening.NONE;

    @Inject(method = "tick", at = @At("HEAD"))
    private void createevenmorerecipes$sweetenHives(CallbackInfo ci) {
        if (createevenmorerecipes$hives.length > 0)
            HiveSweetening.tick((AirCurrent) (Object) this, createevenmorerecipes$hives);
    }

    /** Covers every return, including the early one when the fan stops (which clears the scan). */
    @Inject(method = "rebuild", at = @At("RETURN"))
    private void createevenmorerecipes$scanHives(CallbackInfo ci) {
        createevenmorerecipes$hives = HiveSweetening.scan((AirCurrent) (Object) this);
    }
}
