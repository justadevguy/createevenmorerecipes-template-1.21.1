package com.more_recipes.even_more_recipes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.more_recipes.even_more_recipes.growing.GrowingBlocks;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Bulk Growing: the sapling a fan uses as its Growing catalyst doesn't age. Hooked on the block state rather
 * than SaplingBlock because the mangrove propagule overrides randomTick without calling super.
 */
@Mixin(BlockBehaviour.BlockStateBase.class)
public abstract class BlockStateRandomTickMixin {

    @Inject(method = "randomTick", at = @At("HEAD"), cancellable = true)
    private void createevenmorerecipes$freezeGrowingCatalyst(ServerLevel level, BlockPos pos, RandomSource random,
                                                            CallbackInfo ci) {
        if (GrowingBlocks.isFrozen(level, pos, (BlockState) (Object) this))
            ci.cancel();
    }
}
