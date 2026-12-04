package com.more_recipes.even_more_recipes.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.more_recipes.even_more_recipes.compressed_frogport.CompressedFrogport;
import com.more_recipes.even_more_recipes.compressed_frogport.CompressedFrogportBlock;
import com.more_recipes.even_more_recipes.network.postbox.CargoPostboxes;
import com.simibubi.create.AllTags;
import com.simibubi.create.content.logistics.packagePort.PackagePortTargetSelectionHandler;
import com.tterrag.registrate.util.entry.BlockEntry;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;

/** Client-side placement preview for frogports: shown for our frogports too, with their longer reach. */
@Mixin(PackagePortTargetSelectionHandler.class)
public abstract class PackagePortTargetSelectionHandlerMixin {

    @WrapOperation(method = "tick", at = @At(value = "INVOKE",
        target = "Lcom/tterrag/registrate/util/entry/BlockEntry;isIn(Lnet/minecraft/world/item/ItemStack;)Z"), remap = false)
    private static boolean createevenmorerecipes$compressedFrogport(BlockEntry<?> entry, ItemStack stack, Operation<Boolean> original) {
        return CompressedFrogport.isFrogportItem(entry, stack, original.call(entry, stack));
    }

    /** Holding a Cargo Postbox picks a train station as its target, like Create's postboxes (tested by item tag). */
    @WrapOperation(method = {"onUse", "tick"}, at = @At(value = "INVOKE",
        target = "Lcom/simibubi/create/AllTags$AllItemTags;matches(Lnet/minecraft/world/item/ItemStack;)Z"), remap = false)
    private static boolean createevenmorerecipes$cargoPostbox(AllTags.AllItemTags tag, ItemStack stack, Operation<Boolean> original) {
        return original.call(tag, stack) || tag == AllTags.AllItemTags.POSTBOXES && CargoPostboxes.isCargoPostboxItem(stack);
    }

    /**
     * Used both while aiming (our frogport in hand) and right after placing, when the hand may already be
     * empty but the placed block is there.
     */
    @ModifyExpressionValue(method = "validateDiff", at = @At(value = "INVOKE",
        target = "Lnet/createmod/catnip/config/ConfigBase$ConfigInt;get()Ljava/lang/Object;"), remap = false)
    private static Object createevenmorerecipes$compressedRange(Object range, @Local(argsOnly = true) BlockPos placedPos) {
        Minecraft mc = Minecraft.getInstance();
        CompressedFrogportBlock block = mc.player == null ? null : CompressedFrogport.block(mc.player.getMainHandItem());
        if (block == null && mc.level != null)
            block = CompressedFrogport.block(mc.level.getBlockEntity(placedPos));
        return CompressedFrogport.range(range, block);
    }
}
