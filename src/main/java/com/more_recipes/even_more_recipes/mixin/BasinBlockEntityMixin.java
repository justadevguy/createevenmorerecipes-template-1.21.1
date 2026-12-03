package com.more_recipes.even_more_recipes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.more_recipes.even_more_recipes.parallel.ParallelPartBlockEntity;
import com.simibubi.create.content.processing.basin.BasinBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

/**
 * A basin looks two blocks up for the machine working it: to wake it when its contents change and tell it when it
 * is removed ({@code getOperator}), and to show its fluid swirling under a running mixer ({@code lazyTick}). Under a
 * side lane of a Parallel Press / Mixer that block is a {@link ParallelPartBlockEntity}; it resolves to its master.
 */
@Mixin(value = BasinBlockEntity.class, remap = false)
public abstract class BasinBlockEntityMixin {

    @WrapOperation(method = {"getOperator", "lazyTick"}, at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/level/Level;getBlockEntity(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/entity/BlockEntity;"))
    private BlockEntity createevenmorerecipes$parallelOperator(Level level, BlockPos pos, Operation<BlockEntity> original) {
        BlockEntity be = original.call(level, pos);
        if (be instanceof ParallelPartBlockEntity part) {
            BlockEntity master = part.master();
            return master != null ? master : be;
        }
        return be;
    }
}
