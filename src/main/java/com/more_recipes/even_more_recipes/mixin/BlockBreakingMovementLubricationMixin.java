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
        // Maintenance: a mounted Service Bay's Cooling and Cutting Fluid too, together at most the x4 base cap.
        float factor = (lubricant == null ? 1 : lubricant.speed())
            * com.more_recipes.even_more_recipes.maintenance.service.BuffedContraption.factor(context.contraption, context.world);
        return factor == 1 ? speed : speed * Math.min(factor, com.more_recipes.even_more_recipes.maintenance.MachineBuffs.BASE_CAP);
    }
}
