package com.more_recipes.even_more_recipes.mixin;

import com.more_recipes.even_more_recipes.maintenance.MachineBuffs;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.more_recipes.even_more_recipes.advanced_logistics.arm.AdvancedArm;
import com.more_recipes.even_more_recipes.parallel.arm.DualArmBlockEntity;
import com.simibubi.create.content.kinetics.mechanicalArm.ArmBlockEntity;
import com.simibubi.create.content.kinetics.mechanicalArm.ArmInteractionPoint;

import net.minecraft.world.item.ItemStack;

/**
 * Advanced Mechanical Arm and Compressed Dual Mechanical Arm (hand A) speed: scales the clamped speed Create adds to the arm's movement progress each tick
 * ({@code Math.min(256, |speed|) / 1024}). Runs on both sides, because the client animates from its own progress.
 */
@Mixin(ArmBlockEntity.class)
public abstract class ArmBlockEntityMixin {

    @ModifyExpressionValue(method = "tickMovementProgress", at = @At(value = "INVOKE", target = "Ljava/lang/Math;min(FF)F"),
        remap = false)
    private float createevenmorerecipes$advancedSpeed(float speed) {
        ArmBlockEntity self = (ArmBlockEntity) (Object) this;
        // Maintenance: Lubrication, Cooling and Overdrive speed arms too (cap applied).
        return speed * AdvancedArm.speedMultiplier(self) * MachineBuffs.speedFactor(self);
    }

    /**
     * Routed Dual Arm sorting (hand A): an output point whose filter rejects the item acts as if it were full, both
     * when picking a destination and when checking that an input's item has somewhere to go.
     */
    @WrapOperation(method = {"searchForDestination", "simulateInsertion", "depositItem"}, at = @At(value = "INVOKE",
        target = "Lcom/simibubi/create/content/kinetics/mechanicalArm/ArmInteractionPoint;insert(Lcom/simibubi/create/content/kinetics/mechanicalArm/ArmBlockEntity;Lnet/minecraft/world/item/ItemStack;Z)Lnet/minecraft/world/item/ItemStack;"),
        remap = false)
    private ItemStack createevenmorerecipes$sorting(ArmInteractionPoint point, ArmBlockEntity arm, ItemStack stack,
                                                    boolean simulate, Operation<ItemStack> original) {
        if ((Object) this instanceof DualArmBlockEntity dual && !dual.allowsOutput(point, stack))
            return stack;
        return original.call(point, arm, stack, simulate);
    }
}
