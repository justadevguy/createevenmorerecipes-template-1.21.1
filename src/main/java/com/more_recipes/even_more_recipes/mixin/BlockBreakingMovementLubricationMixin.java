package com.more_recipes.even_more_recipes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.more_recipes.even_more_recipes.lubrication.Lubricant;
import com.more_recipes.even_more_recipes.lubrication.contraption.LubricatedContraption;
import com.simibubi.create.content.contraptions.behaviour.MovementContext;
import com.simibubi.create.content.kinetics.base.BlockBreakingMovementBehaviour;

/**
 * Lubrication: Drills and Saws (and every block-breaking actor built on Create's behaviour, the Steel ones included)
 * on a contraption lubricated by a mounted Drip Oiler break blocks x the lubricant speed. Breaking runs on the server.
 */
@Mixin(BlockBreakingMovementBehaviour.class)
public abstract class BlockBreakingMovementLubricationMixin {

    @ModifyReturnValue(method = "getBlockBreakingSpeed", at = @At("RETURN"), remap = false)
    private float createevenmorerecipes$lubricate(float speed, MovementContext context) {
        Lubricant lubricant = LubricatedContraption.active(context.contraption, context.world);
        return lubricant == null ? speed : speed * lubricant.speed();
    }
}
