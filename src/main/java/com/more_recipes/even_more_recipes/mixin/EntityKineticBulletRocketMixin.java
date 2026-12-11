package com.more_recipes.even_more_recipes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.more_recipes.even_more_recipes.tacz.rockets.RocketBehavior;
import com.tacz.guns.entity.EntityKineticBullet;

/** Guided Rocket: steers the TaCZ bullet toward the shooter's aim point before it moves each tick. */
@Mixin(value = EntityKineticBullet.class, remap = false)
public abstract class EntityKineticBulletRocketMixin {

    @Inject(method = "onBulletTick", at = @At("HEAD"), remap = false)
    private void createevenmorerecipes$guide(CallbackInfo ci) {
        RocketBehavior.steer((EntityKineticBullet) (Object) this);
    }
}
