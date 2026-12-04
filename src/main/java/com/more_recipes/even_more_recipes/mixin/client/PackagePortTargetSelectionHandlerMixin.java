package com.more_recipes.even_more_recipes.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.more_recipes.even_more_recipes.compat.sable.SableCompat;
import com.more_recipes.even_more_recipes.compressed_frogport.CompressedFrogport;
import com.more_recipes.even_more_recipes.compressed_frogport.CompressedFrogportBlock;
import com.more_recipes.even_more_recipes.network.postbox.CargoPostboxes;
import com.simibubi.create.AllTags;
import com.simibubi.create.content.logistics.packagePort.PackagePortTargetSelectionHandler;
import com.simibubi.create.infrastructure.config.AllConfigs;
import com.tterrag.registrate.util.entry.BlockEntry;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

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
     * Our frogports' longer reach. Wraps the calls to validateDiff (while aiming, and right after placing, when
     * the hand may already be empty but the placed block is there) rather than injecting into it, because Sable
     * replaces validateDiff with a sub-level-aware version. When the original says "too far", the distance is
     * checked again against our reach, in global space so either end may be on a Sable sub-level.
     */
    @WrapOperation(method = {"flushSettings", "tick"}, at = @At(value = "INVOKE",
        target = "Lcom/simibubi/create/content/logistics/packagePort/PackagePortTargetSelectionHandler;validateDiff(Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/core/BlockPos;)Ljava/lang/String;"),
        remap = false)
    private static String createevenmorerecipes$compressedRange(Vec3 target, BlockPos placedPos, Operation<String> original) {
        String result = original.call(target, placedPos);
        Minecraft mc = Minecraft.getInstance();
        if (!TOO_FAR.equals(result) || mc.level == null)
            return result;
        CompressedFrogportBlock block = mc.player == null ? null : CompressedFrogport.block(mc.player.getMainHandItem());
        if (block == null)
            block = CompressedFrogport.block(mc.level.getBlockEntity(placedPos));
        if (block == null)
            return result;
        int reach = (Integer) CompressedFrogport.range(AllConfigs.server().logistics.packagePortRange.get(), block);
        double distanceSqr = SableCompat.distanceSqr(mc.level, target, Vec3.atBottomCenterOf(placedPos));
        return distanceSqr > (double) reach * reach ? result : null;
    }

    private static final String TOO_FAR = "package_port.too_far";
}
