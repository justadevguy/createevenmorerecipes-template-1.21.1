package com.more_recipes.even_more_recipes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.more_recipes.even_more_recipes.kinetic.movers.SteelMovers;
import com.more_recipes.even_more_recipes.kinetic.movers.SteelRopePulleyBlockEntity;
import com.simibubi.create.content.contraptions.pulley.PulleyBlockEntity;

import net.createmod.catnip.config.ConfigBase;

/**
 * At assembly a pulley counts the rope already hanging below it, up to {@code maxRopeLength}. A Steel Rope Pulley
 * leaves up to twice that much rope when it stops, so it counts twice as far (otherwise it would pick up its own rope
 * as part of the contraption).
 */
@Mixin(PulleyBlockEntity.class)
public abstract class PulleyBlockEntitySteelMixin {

    @WrapOperation(method = "assemble",
        at = @At(value = "INVOKE", target = "Lnet/createmod/catnip/config/ConfigBase$ConfigInt;get()Ljava/lang/Object;"),
        remap = false)
    private Object createevenmorerecipes$steelRopeLength(ConfigBase.ConfigInt config, Operation<Object> original) {
        Object value = original.call(config);
        if ((Object) this instanceof SteelRopePulleyBlockEntity && value instanceof Integer length)
            return length * SteelMovers.REACH_MULTIPLIER;
        return value;
    }
}
