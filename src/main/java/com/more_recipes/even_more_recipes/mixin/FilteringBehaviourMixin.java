package com.more_recipes.even_more_recipes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.more_recipes.even_more_recipes.advanced_logistics.arm.AdvancedArm;
import com.simibubi.create.foundation.blockEntity.behaviour.filtering.FilteringBehaviour;
import com.tterrag.registrate.util.entry.BlockEntry;

import net.minecraft.world.item.ItemStack;

/** A filter slot doesn't take a Mechanical Arm item as its filter: also the Advanced Mechanical Arm. */
@Mixin(FilteringBehaviour.class)
public abstract class FilteringBehaviourMixin {

    // The method also tests the wrench, through ItemEntry: a different owner, so not matched here.
    @WrapOperation(method = "canShortInteract", at = @At(value = "INVOKE",
        target = "Lcom/tterrag/registrate/util/entry/BlockEntry;isIn(Lnet/minecraft/world/item/ItemStack;)Z"), remap = false)
    private boolean createevenmorerecipes$advancedArm(BlockEntry<?> entry, ItemStack stack, Operation<Boolean> original) {
        return AdvancedArm.isArmItem(entry, stack, original.call(entry, stack));
    }
}
