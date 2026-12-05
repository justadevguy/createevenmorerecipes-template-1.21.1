package com.more_recipes.even_more_recipes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.more_recipes.even_more_recipes.kinetic.bearing.SteelMechanicalBearingBlock;
import com.more_recipes.even_more_recipes.kinetic.movers.SteelMovers;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.impl.contraption.BlockMovementChecksImpl;
import com.tterrag.registrate.util.entry.BlockEntry;

import net.minecraft.world.level.block.state.BlockState;

/**
 * Create's "not supportive" fallback says a Mechanical Bearing's front face (where its contraption attaches) holds
 * nothing up, so the bearing is not dragged along with what it carries. It tests {@code AllBlocks.MECHANICAL_BEARING}
 * by identity; the Steel Mechanical Bearing needs the same rule. The same fallback says a Rope Pulley's underside
 * (where its rope hangs) holds nothing up; the Steel Rope Pulley too.
 */
@Mixin(BlockMovementChecksImpl.class)
public abstract class BlockMovementChecksSteelBearingMixin {

    @WrapOperation(method = "isNotSupportiveFallback",
        at = @At(value = "INVOKE",
            target = "Lcom/tterrag/registrate/util/entry/BlockEntry;has(Lnet/minecraft/world/level/block/state/BlockState;)Z"),
        remap = false)
    private static boolean createevenmorerecipes$steelBearing(BlockEntry<?> entry, BlockState state,
                                                              Operation<Boolean> original) {
        if (entry == AllBlocks.MECHANICAL_BEARING && state.getBlock() instanceof SteelMechanicalBearingBlock)
            return true;
        if (entry == AllBlocks.ROPE_PULLEY && SteelMovers.isSteelPulley(state))
            return true;
        return original.call(entry, state);
    }
}
