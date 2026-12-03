package com.more_recipes.even_more_recipes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.more_recipes.even_more_recipes.tacz.DeployerGuns;
import com.simibubi.create.content.kinetics.deployer.DeployerBlockEntity;
import com.simibubi.create.content.kinetics.deployer.DeployerFakePlayer;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

/** Deployers holding a TaCZ gun (see DeployerGuns). */
@Mixin(DeployerBlockEntity.class)
public abstract class DeployerBlockEntityMixin {

    /** TaCZ's per-tick gun updates for the fake player, which is never ticked itself. */
    @Inject(method = "tick", at = @At("HEAD"), remap = false)
    private void createevenmorerecipes$tickGun(CallbackInfo ci) {
        DeployerBlockEntity self = (DeployerBlockEntity) (Object) this;
        DeployerFakePlayer player = self.getPlayer();
        if (player != null && self.getLevel() != null && !self.getLevel().isClientSide)
            DeployerGuns.tick(player);
    }

    /**
     * Before each cycle Create moves everything in the fake player's inventory except the held item to overflow
     * (ejected). Hide ammo for the held gun from that loop, so the Deployer keeps it for reloading.
     */
    @WrapOperation(method = "tick",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Inventory;getItem(I)Lnet/minecraft/world/item/ItemStack;"),
        remap = false)
    private ItemStack createevenmorerecipes$keepGunAmmo(Inventory inventory, int slot, Operation<ItemStack> original) {
        ItemStack item = original.call(inventory, slot);
        DeployerFakePlayer player = ((DeployerBlockEntity) (Object) this).getPlayer();
        if (player != null && DeployerGuns.isAmmoForHeldGun(player, item))
            return ItemStack.EMPTY;
        return item;
    }
}
