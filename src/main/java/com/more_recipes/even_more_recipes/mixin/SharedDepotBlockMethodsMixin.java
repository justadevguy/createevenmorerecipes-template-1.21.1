package com.more_recipes.even_more_recipes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.more_recipes.even_more_recipes.advanced_logistics.arm.AdvancedArm;
import com.simibubi.create.content.logistics.depot.SharedDepotBlockMethods;
import com.tterrag.registrate.util.entry.BlockEntry;

import net.minecraft.world.item.ItemStack;

/** Depots don't take a Mechanical Arm item on right-click (arm point selection): also the Advanced Mechanical Arm. */
@Mixin(SharedDepotBlockMethods.class)
public abstract class SharedDepotBlockMethodsMixin {

    @WrapOperation(method = "onUse", at = @At(value = "INVOKE",
        target = "Lcom/tterrag/registrate/util/entry/BlockEntry;isIn(Lnet/minecraft/world/item/ItemStack;)Z"), remap = false)
    private static boolean createevenmorerecipes$advancedArm(BlockEntry<?> entry, ItemStack stack, Operation<Boolean> original) {
        return AdvancedArm.isArmItem(entry, stack, original.call(entry, stack));
    }
}
