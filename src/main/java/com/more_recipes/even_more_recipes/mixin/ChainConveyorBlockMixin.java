package com.more_recipes.even_more_recipes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.more_recipes.even_more_recipes.compressed_frogport.CompressedFrogport;
import com.simibubi.create.content.kinetics.chainConveyor.ChainConveyorBlock;
import com.tterrag.registrate.util.entry.BlockEntry;

import net.minecraft.world.item.ItemStack;

/** Using a Compressed Frogport on a chain conveyor picks the frogport's target, as Create's frogport does. */
@Mixin(ChainConveyorBlock.class)
public abstract class ChainConveyorBlockMixin {

    @WrapOperation(method = "useItemOn", at = @At(value = "INVOKE",
        target = "Lcom/tterrag/registrate/util/entry/BlockEntry;isIn(Lnet/minecraft/world/item/ItemStack;)Z"), remap = false)
    private boolean createevenmorerecipes$compressedFrogport(BlockEntry<?> entry, ItemStack stack, Operation<Boolean> original) {
        return CompressedFrogport.isFrogportItem(entry, stack, original.call(entry, stack));
    }
}
