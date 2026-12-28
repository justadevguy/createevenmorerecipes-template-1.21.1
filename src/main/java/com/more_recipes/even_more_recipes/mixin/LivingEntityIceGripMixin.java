package com.more_recipes.even_more_recipes.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.more_recipes.even_more_recipes.ruins.FrostGear;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Cleats and Rimeweave boots: no sliding on ice. */
@Mixin(value = LivingEntity.class, remap = false)
public abstract class LivingEntityIceGripMixin {

    @ModifyExpressionValue(method = "travel", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/level/block/state/BlockState;getFriction(Lnet/minecraft/world/level/LevelReader;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/entity/Entity;)F"))
    private float createevenmorerecipes$grip(float friction) {
        return FrostGear.grip((LivingEntity) (Object) this, friction);
    }
}
