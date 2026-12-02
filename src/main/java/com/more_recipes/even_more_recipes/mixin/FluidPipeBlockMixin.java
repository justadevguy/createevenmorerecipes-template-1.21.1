package com.more_recipes.even_more_recipes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.more_recipes.even_more_recipes.compressed_pipes.CompressedFluidBlock;
import com.simibubi.create.content.fluids.pipes.FluidPipeBlock;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Pipe shapes: a fluid pipe (normal or compressed) doesn't bend towards a pipe-network block of the other
 * kind, and draws a rim where it ends next to one.
 */
@Mixin(FluidPipeBlock.class)
public abstract class FluidPipeBlockMixin {

    private static final String CAN_CONNECT_TO =
        "Lcom/simibubi/create/content/fluids/pipes/FluidPipeBlock;canConnectTo(Lnet/minecraft/world/level/BlockAndTintGetter;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/Direction;)Z";

    /** Working out which sides this pipe connects to. */
    @WrapOperation(method = "updateBlockState", at = @At(value = "INVOKE", target = CAN_CONNECT_TO), remap = false)
    private boolean createevenmorerecipes$connectSameKind(BlockAndTintGetter world, BlockPos neighbourPos,
                                                          BlockState neighbour, Direction direction,
                                                          Operation<Boolean> original) {
        boolean selfCompressed = (Object) this instanceof CompressedFluidBlock;
        return original.call(world, neighbourPos, neighbour, direction)
            && !CompressedFluidBlock.isOtherNetwork(selfCompressed, world, neighbourPos, neighbour);
    }

    /** Rendering: a pipe ending next to the other kind of pipe gets a rim. */
    @WrapOperation(method = "shouldDrawRim", at = @At(value = "INVOKE", target = CAN_CONNECT_TO), remap = false)
    private static boolean createevenmorerecipes$rimAtOtherKind(BlockAndTintGetter world, BlockPos neighbourPos,
                                                                BlockState neighbour, Direction direction,
                                                                Operation<Boolean> original,
                                                                @Local(argsOnly = true) BlockState state) {
        return original.call(world, neighbourPos, neighbour, direction)
            && !CompressedFluidBlock.isOtherNetwork(CompressedFluidBlock.isCompressed(state), world, neighbourPos, neighbour);
    }
}
