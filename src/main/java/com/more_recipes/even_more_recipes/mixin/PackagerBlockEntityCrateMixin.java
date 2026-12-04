package com.more_recipes.even_more_recipes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.more_recipes.even_more_recipes.network.crate.CargoCrates;
import com.more_recipes.even_more_recipes.network.crate.CargoPackagerBlockEntity;
import com.simibubi.create.content.logistics.packager.PackagerBlockEntity;

import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * A Cargo Packager packs into Cargo Crates: {@code attemptToSend} gathers {@link CargoCrates#SLOTS} stacks instead of
 * {@code PackageItem.SLOTS} (9, inlined by javac as both the handler size and the pass count) and boxes them in a
 * crate instead of a random cardboard package.
 */
@Mixin(PackagerBlockEntity.class)
public abstract class PackagerBlockEntityCrateMixin {

    @ModifyConstant(method = "attemptToSend", constant = @Constant(intValue = 9), remap = false)
    private int createevenmorerecipes$crateSlots(int slots) {
        return (Object) this instanceof CargoPackagerBlockEntity ? CargoCrates.SLOTS : slots;
    }

    @WrapOperation(method = "attemptToSend", at = @At(value = "INVOKE",
        target = "Lcom/simibubi/create/content/logistics/box/PackageItem;containing(Lnet/neoforged/neoforge/items/ItemStackHandler;)Lnet/minecraft/world/item/ItemStack;"),
        remap = false)
    private ItemStack createevenmorerecipes$crate(ItemStackHandler contents, Operation<ItemStack> original) {
        if ((Object) this instanceof CargoPackagerBlockEntity)
            return CargoCrates.containing(contents);
        return original.call(contents);
    }
}
