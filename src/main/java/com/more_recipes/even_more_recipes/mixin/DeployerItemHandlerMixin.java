package com.more_recipes.even_more_recipes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.more_recipes.even_more_recipes.tacz.DeployerGuns;
import com.simibubi.create.content.kinetics.deployer.DeployerBlockEntity;
import com.simibubi.create.content.kinetics.deployer.DeployerFakePlayer;
import com.simibubi.create.content.kinetics.deployer.DeployerItemHandler;

import net.minecraft.world.item.ItemStack;

/**
 * Funnels, hoppers, chutes and Mechanical Arms feeding a Deployer that holds a TaCZ gun: ammo for that gun goes
 * into the fake player's inventory (kept for reloading, see DeployerGuns) instead of being refused.
 *
 * Create's handler has the overflow slots and then the held item. Most inserters only try a slot that is empty
 * or already holds the same item, and the held slot holds the gun, so a gun Deployer gets one more slot after it:
 * always empty, accepting only that gun's ammo.
 */
@Mixin(DeployerItemHandler.class)
public abstract class DeployerItemHandlerMixin {

    @Shadow(remap = false)
    private DeployerBlockEntity be;
    @Shadow(remap = false)
    private DeployerFakePlayer player;

    @Unique
    private boolean createevenmorerecipes$hasAmmoSlot() {
        return player != null && DeployerGuns.holdsGun(player);
    }

    @Unique
    private boolean createevenmorerecipes$isAmmoSlot(int slot) {
        return createevenmorerecipes$hasAmmoSlot()
            && slot == ((DeployerBlockEntityAccessor) be).createevenmorerecipes$getOverflowItems().size() + 1;
    }

    @ModifyReturnValue(method = "getSlots", at = @At("RETURN"), remap = false)
    private int createevenmorerecipes$addAmmoSlot(int slots) {
        return createevenmorerecipes$hasAmmoSlot() ? slots + 1 : slots;
    }

    @Inject(method = "getStackInSlot", at = @At("HEAD"), cancellable = true, remap = false)
    private void createevenmorerecipes$emptyAmmoSlot(int slot, CallbackInfoReturnable<ItemStack> cir) {
        if (createevenmorerecipes$isAmmoSlot(slot))
            cir.setReturnValue(ItemStack.EMPTY);
    }

    @Inject(method = "extractItem", at = @At("HEAD"), cancellable = true, remap = false)
    private void createevenmorerecipes$extractAmmoSlot(int slot, int amount, boolean simulate,
                                                      CallbackInfoReturnable<ItemStack> cir) {
        if (createevenmorerecipes$isAmmoSlot(slot))
            cir.setReturnValue(ItemStack.EMPTY);
    }

    @Inject(method = "setStackInSlot", at = @At("HEAD"), cancellable = true, remap = false)
    private void createevenmorerecipes$setAmmoSlot(int slot, ItemStack stack, CallbackInfo ci) {
        if (createevenmorerecipes$isAmmoSlot(slot))
            ci.cancel();
    }

    @Inject(method = "isItemValid", at = @At("HEAD"), cancellable = true, remap = false)
    private void createevenmorerecipes$ammoValid(int slot, ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        if (player != null && DeployerGuns.isAmmoForHeldGun(player, stack))
            cir.setReturnValue(true);
        else if (createevenmorerecipes$isAmmoSlot(slot))
            cir.setReturnValue(false);
    }

    /** Ammo for the held gun, into any slot, is kept; anything else offered to the ammo slot is refused. */
    @Inject(method = "insertItem", at = @At("HEAD"), cancellable = true, remap = false)
    private void createevenmorerecipes$insertGunAmmo(int slot, ItemStack stack, boolean simulate,
                                                    CallbackInfoReturnable<ItemStack> cir) {
        if (player != null && DeployerGuns.isAmmoForHeldGun(player, stack)) {
            ItemStack remainder = DeployerGuns.insertAmmo(player, stack, simulate);
            if (!simulate && remainder.getCount() != stack.getCount())
                be.setChanged();
            cir.setReturnValue(remainder);
        } else if (createevenmorerecipes$isAmmoSlot(slot)) {
            cir.setReturnValue(stack);
        }
    }
}
