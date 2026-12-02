package com.more_recipes.even_more_recipes.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.more_recipes.even_more_recipes.compressed_frogport.CompressedFrogport;
import com.simibubi.create.foundation.events.InputEvents;
import com.tterrag.registrate.util.entry.BlockEntry;

import net.minecraft.world.item.ItemStack;

/** Clicking a chain conveyor with a Compressed Frogport doesn't grab packages off it, as with Create's frogport. */
@Mixin(InputEvents.class)
public abstract class InputEventsMixin {

    @WrapOperation(method = "onClickInput", at = @At(value = "INVOKE",
        target = "Lcom/tterrag/registrate/util/entry/BlockEntry;isIn(Lnet/minecraft/world/item/ItemStack;)Z"), remap = false)
    private static boolean createevenmorerecipes$compressedFrogport(BlockEntry<?> entry, ItemStack stack, Operation<Boolean> original) {
        return CompressedFrogport.isFrogportItem(entry, stack, original.call(entry, stack));
    }
}
