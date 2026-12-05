package com.more_recipes.even_more_recipes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.more_recipes.even_more_recipes.kinetic.movers.SteelMovers;
import com.simibubi.create.content.contraptions.piston.MechanicalPistonBlock;

import net.minecraft.world.level.block.state.BlockState;

/**
 * Create's {@code isPiston} / {@code isStickyPiston} test its own two piston blocks by identity. Every piston check
 * (assembly, a broken head or pole finding its piston, placing the piston back as retracted, a carried sticky piston
 * dragging what is in front) goes through them, so widening them covers the Steel Mechanical Pistons. Breaking a
 * piston removes its poles up to the pole limit, which is doubled for a steel one.
 */
@Mixin(MechanicalPistonBlock.class)
public abstract class MechanicalPistonBlockSteelMixin {

    @ModifyReturnValue(method = "isPiston", at = @At("RETURN"), remap = false)
    private static boolean createevenmorerecipes$steelPiston(boolean original, @Local(argsOnly = true) BlockState state) {
        return original || SteelMovers.isSteelPiston(state);
    }

    @ModifyReturnValue(method = "isStickyPiston", at = @At("RETURN"), remap = false)
    private static boolean createevenmorerecipes$stickySteelPiston(boolean original,
                                                                  @Local(argsOnly = true) BlockState state) {
        return original || SteelMovers.isStickySteelPiston(state);
    }

    @WrapOperation(method = "playerWillDestroy",
        at = @At(value = "INVOKE",
            target = "Lcom/simibubi/create/content/contraptions/piston/MechanicalPistonBlock;maxAllowedPistonPoles()I"),
        remap = false)
    private int createevenmorerecipes$steelPoleLimit(Operation<Integer> original, @Local(argsOnly = true) BlockState state) {
        return SteelMovers.maxPoles(state, original.call());
    }
}
