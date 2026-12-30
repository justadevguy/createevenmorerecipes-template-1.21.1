package com.more_recipes.even_more_recipes.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.more_recipes.even_more_recipes.ruins.DiveGear;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Ballast Boots: flowing water cannot push the wearer. */
@Mixin(value = Player.class, remap = false)
public abstract class PlayerBallastMixin {

    @ModifyReturnValue(method = "isPushedByFluid()Z", at = @At("RETURN"))
    private boolean createevenmorerecipes$ballast(boolean pushed) {
        return pushed && !DiveGear.weighted((Player) (Object) this);
    }
}
