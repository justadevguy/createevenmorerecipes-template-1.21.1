package com.more_recipes.even_more_recipes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.more_recipes.even_more_recipes.network.crate.CargoCrates;
import com.simibubi.create.content.logistics.box.PackageItem;
import com.simibubi.create.content.logistics.packagePort.PackagePortBlockEntity;

import net.minecraft.world.item.ItemStack;

/**
 * Create's frogports and postboxes refuse Cargo Crates: the inventory's slot validator (a static lambda in the
 * constructor) also requires "not a crate". The Cargo Frogport and Cargo Postbox build their own inventory.
 */
@Mixin(PackagePortBlockEntity.class)
public abstract class PackagePortBlockEntityCrateMixin {

    @WrapOperation(method = "lambda$new$0", at = @At(value = "INVOKE",
        target = "Lcom/simibubi/create/content/logistics/box/PackageItem;isPackage(Lnet/minecraft/world/item/ItemStack;)Z"),
        remap = false)
    private static boolean createevenmorerecipes$noCrates(ItemStack stack, Operation<Boolean> original) {
        return original.call(stack) && !CargoCrates.isCrate(stack);
    }
}
