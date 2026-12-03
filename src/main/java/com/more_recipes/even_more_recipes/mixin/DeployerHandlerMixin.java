package com.more_recipes.even_more_recipes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.more_recipes.even_more_recipes.tacz.DeployerGuns;
import com.simibubi.create.content.kinetics.deployer.DeployerFakePlayer;
import com.simibubi.create.content.kinetics.deployer.DeployerHandler;

import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;

/** A Deployer in "use" mode holding a TaCZ gun fires it instead of using the item (see DeployerGuns). */
@Mixin(DeployerHandler.class)
public abstract class DeployerHandlerMixin {

    /** {@code mode} is Create's package-private DeployerBlockEntity.Mode, so it's taken as Object. */
    @Inject(method = "activate", at = @At("HEAD"), cancellable = true, remap = false)
    private static void createevenmorerecipes$fireGun(DeployerFakePlayer player, Vec3 center, BlockPos clickedPos,
                                                     Vec3 extensionVector, @Coerce Object mode, CallbackInfo ci) {
        if (!"USE".equals(((Enum<?>) mode).name()) || !DeployerGuns.holdsGun(player))
            return;
        // Same spot Create puts the fake player for a normal use: at the Deployer's extended hand.
        DeployerGuns.fire(player, center.add(extensionVector.scale(3 / 2f + 1 / 64f)));
        ci.cancel();
    }
}
