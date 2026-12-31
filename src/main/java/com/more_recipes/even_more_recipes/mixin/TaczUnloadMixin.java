package com.more_recipes.even_more_recipes.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.more_recipes.even_more_recipes.tacz.specialammo.SpecialAmmo;
import com.tacz.guns.util.GunAmmoUnloadHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Unloading gives back the kind of round that was loaded. */
@Mixin(value = GunAmmoUnloadHelper.class, remap = false)
public abstract class TaczUnloadMixin {

    @ModifyExpressionValue(method = "unloadAmmo", at = @At(value = "INVOKE",
        target = "Lcom/tacz/guns/resource/pojo/data/gun/GunData;getAmmoId()Lnet/minecraft/resources/ResourceLocation;"))
    private static ResourceLocation createevenmorerecipes$unloadLoaded(ResourceLocation ammo, @Local(argsOnly = true) ItemStack gun) {
        return SpecialAmmo.loaded(gun);
    }
}
