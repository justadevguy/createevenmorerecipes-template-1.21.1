package com.more_recipes.even_more_recipes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.more_recipes.even_more_recipes.advanced_logistics.arm.AdvancedArm;
import com.simibubi.create.content.schematics.SchematicPrinter;
import com.tterrag.registrate.util.entry.BlockEntry;

import net.minecraft.world.level.block.state.BlockState;

/**
 * Schematicannons print arms last, after the blocks they point at (an arm drops points whose block isn't there yet
 * when it first loads them): also the Advanced Mechanical Arm.
 */
@Mixin(SchematicPrinter.class)
public abstract class SchematicPrinterMixin {

    // Also called for the Gantry Carriage; isArm compares the entry.
    @WrapOperation(method = "shouldDeferBlock", at = @At(value = "INVOKE",
        target = "Lcom/tterrag/registrate/util/entry/BlockEntry;has(Lnet/minecraft/world/level/block/state/BlockState;)Z"),
        remap = false)
    private static boolean createevenmorerecipes$advancedArm(BlockEntry<?> entry, BlockState state, Operation<Boolean> original) {
        return AdvancedArm.isArm(entry, state, original.call(entry, state));
    }
}
