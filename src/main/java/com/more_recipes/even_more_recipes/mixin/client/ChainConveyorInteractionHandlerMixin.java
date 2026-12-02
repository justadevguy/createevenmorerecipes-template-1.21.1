package com.more_recipes.even_more_recipes.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.more_recipes.even_more_recipes.compressed_frogport.CompressedFrogport;
import com.simibubi.create.content.kinetics.chainConveyor.ChainConveyorInteractionHandler;
import com.tterrag.registrate.util.entry.BlockEntry;

import net.minecraft.world.item.ItemStack;

/** Holding a Compressed Frogport highlights chain conveyor spots, and clicking one picks it as the target. */
@Mixin(ChainConveyorInteractionHandler.class)
public abstract class ChainConveyorInteractionHandlerMixin {

    @WrapOperation(method = {"isActive", "onUse"}, at = @At(value = "INVOKE",
        target = "Lcom/tterrag/registrate/util/entry/BlockEntry;isIn(Lnet/minecraft/world/item/ItemStack;)Z"), remap = false)
    private static boolean createevenmorerecipes$compressedFrogport(BlockEntry<?> entry, ItemStack stack, Operation<Boolean> original) {
        return CompressedFrogport.isFrogportItem(entry, stack, original.call(entry, stack));
    }
}
