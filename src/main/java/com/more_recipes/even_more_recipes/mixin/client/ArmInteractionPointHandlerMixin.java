package com.more_recipes.even_more_recipes.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.more_recipes.even_more_recipes.parallel.ParallelMachines;
import com.simibubi.create.content.kinetics.mechanicalArm.ArmInteractionPointHandler;
import com.tterrag.registrate.util.entry.BlockEntry;

import net.minecraft.world.item.ItemStack;

/**
 * Holding a Mechanical Arm turns on Create's point selection (right-click blocks to add them, outlines). It checks for
 * Create's arm item only; the Dual Mechanical Arm's item selects points the same way.
 */
@Mixin(value = ArmInteractionPointHandler.class, remap = false)
public abstract class ArmInteractionPointHandlerMixin {

    @WrapOperation(method = "tick", at = @At(value = "INVOKE",
        target = "Lcom/tterrag/registrate/util/entry/BlockEntry;isIn(Lnet/minecraft/world/item/ItemStack;)Z"))
    private static boolean createevenmorerecipes$dualArm(BlockEntry<?> entry, ItemStack stack, Operation<Boolean> original) {
        return original.call(entry, stack) || stack.is(ParallelMachines.DUAL_ARM_ITEM.get());
    }
}
