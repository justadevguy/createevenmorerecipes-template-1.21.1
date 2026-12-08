package com.more_recipes.even_more_recipes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.more_recipes.even_more_recipes.fluids.mechanics.FluidDecay;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Fluid Expansion: the random tick of Create's fluid blocks runs {@link FluidDecay#randomTick} (corrosion, gas
 * leaks, melting). Hooked on the block state, not the blocks, because Create's fluid blocks don't override
 * {@code randomTick}; their own (empty) tick still runs afterwards.
 */
@Mixin(BlockBehaviour.BlockStateBase.class)
public abstract class FluidDecayRandomTickMixin {

    @Shadow
    public abstract Block getBlock();

    @Inject(method = "randomTick", at = @At("HEAD"))
    private void createevenmorerecipes$fluidDecay(ServerLevel level, BlockPos pos, RandomSource random,
                                                  CallbackInfo ci) {
        if (FluidDecay.active && FluidDecay.handles(getBlock()))
            FluidDecay.randomTick((BlockState) (Object) this, level, pos, random);
    }
}
