package com.more_recipes.even_more_recipes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.more_recipes.even_more_recipes.kinetic.movers.SteelMovers;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.contraptions.glue.SuperGlueEntity;
import com.tterrag.registrate.util.entry.BlockEntry;

import net.minecraft.world.level.block.state.BlockState;

/**
 * Super glue's "sticky side" rule names Create's Sticky Mechanical Piston (its face) and Gantry Carriage (its front)
 * by identity; the Sticky Steel Mechanical Piston and the Steel Gantry Carriage follow the same rule.
 */
@Mixin(SuperGlueEntity.class)
public abstract class SuperGlueEntitySteelMoversMixin {

    @WrapOperation(method = "isSideSticky",
        at = @At(value = "INVOKE",
            target = "Lcom/tterrag/registrate/util/entry/BlockEntry;has(Lnet/minecraft/world/level/block/state/BlockState;)Z"),
        remap = false)
    private static boolean createevenmorerecipes$steelMovers(BlockEntry<?> entry, BlockState state,
                                                             Operation<Boolean> original) {
        if (entry == AllBlocks.STICKY_MECHANICAL_PISTON && SteelMovers.isStickySteelPiston(state))
            return true;
        if (entry == AllBlocks.GANTRY_CARRIAGE && SteelMovers.isSteelCarriage(state))
            return true;
        return original.call(entry, state);
    }
}
