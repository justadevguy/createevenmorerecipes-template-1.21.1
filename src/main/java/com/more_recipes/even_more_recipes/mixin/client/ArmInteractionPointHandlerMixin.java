package com.more_recipes.even_more_recipes.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.more_recipes.even_more_recipes.advanced_logistics.AdvancedLogistics;
import com.more_recipes.even_more_recipes.advanced_logistics.arm.AdvancedArm;
import com.more_recipes.even_more_recipes.advanced_logistics.arm.AdvancedArmBlock;
import com.simibubi.create.content.kinetics.mechanicalArm.ArmInteractionPointHandler;
import com.tterrag.registrate.util.entry.BlockEntry;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;

/**
 * Selecting interaction points with an arm item (client). Create only does this while a Mechanical Arm is held, and
 * drops points beyond its reach when sending them to the placed arm: accept the Advanced Mechanical Arm, with its
 * longer reach, and the Dual Mechanical Arm, with Create's reach.
 */
@Mixin(ArmInteractionPointHandler.class)
public abstract class ArmInteractionPointHandlerMixin {

    @WrapOperation(method = "tick", at = @At(value = "INVOKE",
        target = "Lcom/tterrag/registrate/util/entry/BlockEntry;isIn(Lnet/minecraft/world/item/ItemStack;)Z"), remap = false)
    private static boolean createevenmorerecipes$otherArms(BlockEntry<?> entry, ItemStack stack, Operation<Boolean> original) {
        return AdvancedArm.isArmItem(entry, stack, original.call(entry, stack));
    }

    /** {@code pos} is the placed arm. The item check covers the moment before the block exists client-side. */
    @ModifyExpressionValue(method = "flushSettings", at = @At(value = "INVOKE",
        target = "Lcom/simibubi/create/content/kinetics/mechanicalArm/ArmBlockEntity;getRange()I"), remap = false)
    private static int createevenmorerecipes$advancedRange(int range, @Local(argsOnly = true) BlockPos pos) {
        Minecraft mc = Minecraft.getInstance();
        boolean advanced = mc.level != null && mc.level.getBlockState(pos).getBlock() instanceof AdvancedArmBlock
            || mc.player != null && mc.player.getMainHandItem().is(AdvancedLogistics.ADVANCED_MECHANICAL_ARM_ITEM.get());
        return advanced ? Math.max(range, AdvancedArm.range()) : range;
    }
}
