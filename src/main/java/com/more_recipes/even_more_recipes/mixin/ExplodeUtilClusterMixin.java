package com.more_recipes.even_more_recipes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.more_recipes.even_more_recipes.tacz.rockets.RocketBehavior;
import com.tacz.guns.util.ExplodeUtil;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/** Cluster Rocket: sheds bomblets where the TaCZ explosion starts. */
@Mixin(value = ExplodeUtil.class, remap = false)
public abstract class ExplodeUtilClusterMixin {

    @Inject(method = "createExplosion", at = @At("HEAD"), remap = false)
    private static void createevenmorerecipes$cluster(Entity owner, Entity exploder, float damage, float radius,
                                                      boolean knockback, boolean destroyBlock, Vec3 pos, CallbackInfo ci) {
        RocketBehavior.burst(owner, exploder, pos);
    }
}
