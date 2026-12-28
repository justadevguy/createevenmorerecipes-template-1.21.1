package com.more_recipes.even_more_recipes.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.more_recipes.even_more_recipes.tacz.specialammo.SpecialAmmo;
import com.tacz.guns.api.item.gun.AbstractGunItem;
import com.tacz.guns.resource.index.CommonGunIndex;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** A reload takes one kind of round; a dropped magazine gives back the kind it held. */
@Mixin(value = AbstractGunItem.class, remap = false)
public abstract class TaczAmmoExtractMixin {

    @WrapMethod(method = "findAndExtractInventoryAmmo")
    private int createevenmorerecipes$oneKind(IItemHandler inventory, ItemStack gun, int count, Operation<Integer> original) {
        return SpecialAmmo.extract(inventory, gun, () -> original.call(inventory, gun, count));
    }

    @ModifyExpressionValue(method = "lambda$dropAllAmmo$4", at = @At(value = "INVOKE",
        target = "Lcom/tacz/guns/resource/pojo/data/gun/GunData;getAmmoId()Lnet/minecraft/resources/ResourceLocation;"))
    private ResourceLocation createevenmorerecipes$dropLoaded(ResourceLocation ammo, ItemStack gun, int count, Player player,
        CommonGunIndex index) {
        return SpecialAmmo.loaded(gun);
    }
}
