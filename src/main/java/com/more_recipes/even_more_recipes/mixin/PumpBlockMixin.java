package com.more_recipes.even_more_recipes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.more_recipes.even_more_recipes.tiered_fluids.FluidTier;
import com.more_recipes.even_more_recipes.tiered_fluids.TieredFluidBlock;
import com.simibubi.create.content.fluids.pump.PumpBlock;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;

/** When placed, a pump turns to line up with nearby pipes; only consider pipes of its own tier. */
@Mixin(PumpBlock.class)
public abstract class PumpBlockMixin {

    @WrapOperation(method = "getStateForPlacement",
        at = @At(value = "INVOKE",
            target = "Lcom/simibubi/create/content/fluids/pipes/FluidPipeBlock;canConnectTo(Lnet/minecraft/world/level/BlockAndTintGetter;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/Direction;)Z"),
        remap = false)
    private boolean createevenmorerecipes$alignWithSameKind(BlockAndTintGetter world, BlockPos neighbourPos,
                                                            BlockState neighbour, Direction direction,
                                                            Operation<Boolean> original) {
        FluidTier self = (Object) this instanceof TieredFluidBlock tiered ? tiered.tier() : null;
        return original.call(world, neighbourPos, neighbour, direction)
            && !TieredFluidBlock.isOtherNetwork(self, world, neighbourPos, neighbour);
    }
}
