package com.more_recipes.even_more_recipes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.more_recipes.even_more_recipes.pyro.safety.Firebreaks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.FireBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Pyro Firebreak: inside a Firebreak's cube a fire block goes out on its tick (before it burns or spreads anything), no neighbour
 * burns away ({@code checkBurnOut}, NeoForge's 6-argument form) and fire never spreads into an air block there ({@code getIgniteOdds}
 * of a position returns 0). Descriptors checked with {@code javap -c -p} against NeoForge 21.1.267.
 */
@Mixin(FireBlock.class)
public abstract class FireBlockFirebreakMixin {

    @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
    private void createevenmorerecipes$firebreakTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random, CallbackInfo ci) {
        if (Firebreaks.protects(level, pos)) {
            level.removeBlock(pos, false);
            ci.cancel();
        }
    }

    @Inject(method = "checkBurnOut", at = @At("HEAD"), cancellable = true)
    private void createevenmorerecipes$firebreakBurn(Level level, BlockPos pos, int chance, RandomSource random, int age, Direction face,
        CallbackInfo ci) {
        if (Firebreaks.protects(level, pos))
            ci.cancel();
    }

    @Inject(method = "getIgniteOdds(Lnet/minecraft/world/level/LevelReader;Lnet/minecraft/core/BlockPos;)I", at = @At("HEAD"), cancellable = true)
    private void createevenmorerecipes$firebreakSpread(LevelReader level, BlockPos pos, CallbackInfoReturnable<Integer> cir) {
        if (Firebreaks.protects(level, pos))
            cir.setReturnValue(0);
    }
}
