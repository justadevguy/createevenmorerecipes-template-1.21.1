package com.more_recipes.even_more_recipes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import com.more_recipes.even_more_recipes.network.frogport.CargoFrogportBlock;
import com.more_recipes.even_more_recipes.network.frogport.CargoFrogportBlockEntity;
import com.simibubi.create.content.logistics.packagePort.frogport.FrogportBlockEntity;

/**
 * The Cargo Frogport's throw and catch animation, which paces how often it moves a package, runs faster. Create
 * chases the animation to 1 at a fixed speed per tick on both sides.
 */
@Mixin(FrogportBlockEntity.class)
public abstract class FrogportBlockEntityMixin {

    @ModifyArg(method = "startAnimation", at = @At(value = "INVOKE",
        target = "Lnet/createmod/catnip/animation/LerpedFloat;chase(DDLnet/createmod/catnip/animation/LerpedFloat$Chaser;)Lnet/createmod/catnip/animation/LerpedFloat;"),
        index = 1, remap = false)
    private double createevenmorerecipes$cargoSpeed(double speed) {
        return (Object) this instanceof CargoFrogportBlockEntity ? speed * CargoFrogportBlock.SPEED_MULTIPLIER : speed;
    }
}
