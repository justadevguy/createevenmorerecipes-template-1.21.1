package com.more_recipes.even_more_recipes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.more_recipes.even_more_recipes.kinetic.movers.SteelMovers;
import com.simibubi.create.content.contraptions.AssemblyException;
import com.simibubi.create.content.contraptions.piston.MechanicalPistonBlock;
import com.simibubi.create.content.contraptions.piston.PistonContraption;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

/**
 * A Steel Mechanical Piston takes twice Create's {@code maxPistonPoles}: the limit read while collecting the poles in
 * front of and behind the piston, and the number its "too many poles" message names.
 */
@Mixin(PistonContraption.class)
public abstract class PistonContraptionSteelMixin {

    @WrapOperation(method = "collectExtensions",
        at = @At(value = "INVOKE",
            target = "Lcom/simibubi/create/content/contraptions/piston/MechanicalPistonBlock;maxAllowedPistonPoles()I"),
        remap = false)
    private int createevenmorerecipes$steelPoleLimit(Operation<Integer> original, @Local(argsOnly = true) Level world,
                                                     @Local(argsOnly = true) BlockPos pos) {
        return SteelMovers.maxPoles(world.getBlockState(pos), original.call());
    }

    @WrapOperation(method = "collectExtensions",
        at = @At(value = "INVOKE",
            target = "Lcom/simibubi/create/content/contraptions/AssemblyException;tooManyPistonPoles()Lcom/simibubi/create/content/contraptions/AssemblyException;"),
        remap = false)
    private AssemblyException createevenmorerecipes$steelPoleMessage(Operation<AssemblyException> original,
                                                                     @Local(argsOnly = true) Level world,
                                                                     @Local(argsOnly = true) BlockPos pos) {
        if (!SteelMovers.isSteelPiston(world.getBlockState(pos)))
            return original.call();
        return new AssemblyException("tooManyPistonPoles",
            SteelMovers.maxPoles(world.getBlockState(pos), MechanicalPistonBlock.maxAllowedPistonPoles()));
    }
}
