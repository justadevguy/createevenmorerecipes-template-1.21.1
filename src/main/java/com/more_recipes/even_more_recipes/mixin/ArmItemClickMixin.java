package com.more_recipes.even_more_recipes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.more_recipes.even_more_recipes.advanced_logistics.arm.AdvancedArm;
import com.simibubi.create.content.kinetics.crafter.MechanicalCrafterBlock;
import com.simibubi.create.content.logistics.funnel.FunnelBlock;
import com.tterrag.registrate.util.entry.BlockEntry;

import net.minecraft.world.item.ItemStack;

/**
 * Funnels and Mechanical Crafters let a Mechanical Arm item pass through a right-click (so arm points can be
 * selected on them) instead of taking it: also for the Advanced Mechanical Arm.
 */
@Mixin({FunnelBlock.class, MechanicalCrafterBlock.class})
public abstract class ArmItemClickMixin {

    @WrapOperation(method = "useItemOn", at = @At(value = "INVOKE",
        target = "Lcom/tterrag/registrate/util/entry/BlockEntry;isIn(Lnet/minecraft/world/item/ItemStack;)Z"), remap = false)
    private boolean createevenmorerecipes$advancedArm(BlockEntry<?> entry, ItemStack stack, Operation<Boolean> original) {
        return AdvancedArm.isArmItem(entry, stack, original.call(entry, stack));
    }
}
