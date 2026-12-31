package com.more_recipes.even_more_recipes.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.more_recipes.even_more_recipes.supply.control.Reservations;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBehaviour;
import com.simibubi.create.content.logistics.packager.InventorySummary;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.UUID;

/**
 * A recipe gauge does not count reserved stock as input, so it never promises an output whose order would be cut. The
 * default priority keeps this inside the fluid mode's wrap, which turns the mB left over into buckets.
 */
@Mixin(FactoryPanelBehaviour.class)
public abstract class FactoryPanelBehaviourReserveMixin {

    @WrapOperation(method = "tickRequests", at = @At(value = "INVOKE",
        target = "Lcom/simibubi/create/content/logistics/packager/InventorySummary;getCountOf(Lnet/minecraft/world/item/ItemStack;)I"),
        remap = false)
    private int createevenmorerecipes$unreserved(InventorySummary summary, ItemStack stack, Operation<Integer> original,
                                                 @Local UUID network) {
        return Reservations.free(network, stack, original.call(summary, stack));
    }
}
