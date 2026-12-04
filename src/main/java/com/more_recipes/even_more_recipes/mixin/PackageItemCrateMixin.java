package com.more_recipes.even_more_recipes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import com.llamalad7.mixinextras.sugar.Local;
import com.more_recipes.even_more_recipes.network.crate.CargoCrates;
import com.simibubi.create.content.logistics.box.PackageItem;

import net.minecraft.world.item.ItemStack;

/** Reading a Cargo Crate's contents reads all 27 slots (Create's handler has 9). */
@Mixin(PackageItem.class)
public abstract class PackageItemCrateMixin {

    @ModifyArg(method = "getContents", at = @At(value = "INVOKE",
        target = "Lnet/neoforged/neoforge/items/ItemStackHandler;<init>(I)V"), remap = false)
    private static int createevenmorerecipes$crateSlots(int slots, @Local(argsOnly = true) ItemStack box) {
        return CargoCrates.slotsFor(box, slots);
    }
}
