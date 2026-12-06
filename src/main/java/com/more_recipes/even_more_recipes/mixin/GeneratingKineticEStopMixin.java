package com.more_recipes.even_more_recipes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.more_recipes.even_more_recipes.infrastructure.signals.EStopRegistry;
import com.simibubi.create.content.kinetics.base.GeneratingKineticBlockEntity;

import net.minecraft.world.level.Level;

/**
 * Infrastructure I14: a latched Emergency Stop within {@link EStopRegistry#RANGE} blocks makes a generator produce no
 * rotation. Only the speed {@code updateGeneratedRotation} applies is changed (not {@code getGeneratedSpeed} itself, which
 * Create's networks also use for stress bookkeeping), so the generator detaches like a motor turned down to 0 and
 * reattaches on the refresh the E-Stop sends when it is released.
 */
@Mixin(value = GeneratingKineticBlockEntity.class, remap = false)
public abstract class GeneratingKineticEStopMixin {

    @WrapOperation(method = "updateGeneratedRotation",
        at = @At(value = "INVOKE",
            target = "Lcom/simibubi/create/content/kinetics/base/GeneratingKineticBlockEntity;getGeneratedSpeed()F"))
    private float createevenmorerecipes$eStop(GeneratingKineticBlockEntity self, Operation<Float> original) {
        float speed = original.call(self);
        Level level = self.getLevel();
        if (speed != 0 && level != null && EStopRegistry.isStopped(level, self.getBlockPos()))
            return 0;
        return speed;
    }
}
