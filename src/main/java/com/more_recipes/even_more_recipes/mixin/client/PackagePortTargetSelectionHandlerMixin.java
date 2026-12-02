package com.more_recipes.even_more_recipes.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.compressed_frogport.CompressedFrogport;
import com.more_recipes.even_more_recipes.compressed_frogport.CompressedFrogportBlockEntity;
import com.simibubi.create.content.logistics.packagePort.PackagePortTargetSelectionHandler;
import com.tterrag.registrate.util.entry.BlockEntry;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;

/** Client-side placement preview for frogports: shown for the Compressed Frogport too, with its longer reach. */
@Mixin(PackagePortTargetSelectionHandler.class)
public abstract class PackagePortTargetSelectionHandlerMixin {

    @WrapOperation(method = "tick", at = @At(value = "INVOKE",
        target = "Lcom/tterrag/registrate/util/entry/BlockEntry;isIn(Lnet/minecraft/world/item/ItemStack;)Z"), remap = false)
    private static boolean createevenmorerecipes$compressedFrogport(BlockEntry<?> entry, ItemStack stack, Operation<Boolean> original) {
        return CompressedFrogport.isFrogportItem(entry, stack, original.call(entry, stack));
    }

    /**
     * Used both while aiming (Compressed Frogport in hand) and right after placing, when the hand may already be
     * empty but the placed block is there.
     */
    @ModifyExpressionValue(method = "validateDiff", at = @At(value = "INVOKE",
        target = "Lnet/createmod/catnip/config/ConfigBase$ConfigInt;get()Ljava/lang/Object;"), remap = false)
    private static Object createevenmorerecipes$compressedRange(Object range, @Local(argsOnly = true) BlockPos placedPos) {
        Minecraft mc = Minecraft.getInstance();
        boolean compressed = mc.player != null && mc.player.getMainHandItem().is(CreateEvenMoreRecipes.COMPRESSED_FROGPORT_ITEM.get())
            || mc.level != null && mc.level.getBlockEntity(placedPos) instanceof CompressedFrogportBlockEntity;
        return CompressedFrogport.range(range, compressed);
    }
}
