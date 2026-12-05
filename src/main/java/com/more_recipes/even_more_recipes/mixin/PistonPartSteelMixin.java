package com.more_recipes.even_more_recipes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.more_recipes.even_more_recipes.kinetic.movers.SteelMovers;
import com.simibubi.create.content.contraptions.piston.MechanicalPistonHeadBlock;
import com.simibubi.create.content.contraptions.piston.PistonExtensionPoleBlock;

/**
 * A broken piston head or extension pole walks along the poles to find its piston (and head), up to
 * {@code maxPistonPoles} blocks. A Steel Mechanical Piston can be twice that long, so the walk goes as far as the
 * longest piston of any kind; it still stops at the first block that is not a pole.
 */
@Mixin({MechanicalPistonHeadBlock.class, PistonExtensionPoleBlock.class})
public abstract class PistonPartSteelMixin {

    @WrapOperation(method = "playerWillDestroy",
        at = @At(value = "INVOKE",
            target = "Lcom/simibubi/create/content/contraptions/piston/MechanicalPistonBlock;maxAllowedPistonPoles()I"),
        remap = false)
    private int createevenmorerecipes$steelPoleReach(Operation<Integer> original) {
        return Math.max(original.call(), SteelMovers.maxPolesAnyPiston());
    }
}
