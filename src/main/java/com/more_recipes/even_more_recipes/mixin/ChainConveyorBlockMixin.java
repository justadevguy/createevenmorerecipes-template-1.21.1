package com.more_recipes.even_more_recipes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.more_recipes.even_more_recipes.compressed_frogport.CompressedFrogport;
import com.more_recipes.even_more_recipes.network.chain.ReinforcedChains;
import com.simibubi.create.content.kinetics.chainConveyor.ChainConveyorBlock;
import com.simibubi.create.content.kinetics.chainConveyor.ChainConveyorBlockEntity;
import com.tterrag.registrate.util.entry.BlockEntry;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

/**
 * Using our frogports on a chain conveyor picks the frogport's target, as Create's frogport does; using Reinforced
 * Chain on it starts a connection, as vanilla chain does; sneak-wrenching it gives back Reinforced Chain for its
 * reinforced links.
 */
@Mixin(ChainConveyorBlock.class)
public abstract class ChainConveyorBlockMixin {

    @WrapOperation(method = "useItemOn", at = @At(value = "INVOKE",
        target = "Lcom/tterrag/registrate/util/entry/BlockEntry;isIn(Lnet/minecraft/world/item/ItemStack;)Z"), remap = false)
    private boolean createevenmorerecipes$compressedFrogport(BlockEntry<?> entry, ItemStack stack, Operation<Boolean> original) {
        return CompressedFrogport.isFrogportItem(entry, stack, original.call(entry, stack));
    }

    @WrapOperation(method = "useItemOn", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/item/ItemStack;is(Lnet/minecraft/world/item/Item;)Z"), remap = false)
    private boolean createevenmorerecipes$reinforcedChain(ItemStack stack, Item item, Operation<Boolean> original) {
        return original.call(stack, item) || ReinforcedChains.isReinforcedChain(stack);
    }

    @ModifyArg(method = "lambda$onSneakWrenched$1", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/item/ItemStack;<init>(Lnet/minecraft/world/level/ItemLike;I)V"), remap = false)
    private static ItemLike createevenmorerecipes$refund(ItemLike item, @Local(argsOnly = true) ChainConveyorBlockEntity be,
                                                        @Local(name = "targetPos") BlockPos targetPos) {
        return ReinforcedChains.refund(item, ReinforcedChains.isReinforced(be, targetPos));
    }
}
