package com.more_recipes.even_more_recipes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.more_recipes.even_more_recipes.kinetic.SteelSailBlock;
import com.simibubi.create.content.contraptions.bearing.SailBlock;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Dyeing (or shearing) a Create sail spreads to the connected sails of the same orientation. A Steel Sail can't be
 * dyed, so the spread must not turn it into a canvas: while {@code applyDye} looks around it, a Steel Sail reads as
 * air (so it is skipped, and the spread doesn't go through it either).
 */
@Mixin(SailBlock.class)
public abstract class SailBlockSteelMixin {

    @WrapOperation(method = "applyDye",
        at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/Level;getBlockState(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/BlockState;"),
        remap = false)
    private BlockState createevenmorerecipes$skipSteelSails(Level level, BlockPos pos, Operation<BlockState> original) {
        BlockState state = original.call(level, pos);
        return state.getBlock() instanceof SteelSailBlock ? Blocks.AIR.defaultBlockState() : state;
    }
}
