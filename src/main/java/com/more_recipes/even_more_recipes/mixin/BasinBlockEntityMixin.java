package com.more_recipes.even_more_recipes.mixin;

import java.util.List;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.more_recipes.even_more_recipes.parallel.ParallelPartBlockEntity;
import com.more_recipes.even_more_recipes.parallel.routing.BasinPacking;
import com.simibubi.create.content.processing.basin.BasinBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * A basin looks two blocks up for the machine working it: to wake it when its contents change and tell it when it
 * is removed ({@code getOperator}), and to show its fluid swirling under a running mixer ({@code lazyTick}). Under a
 * side lane of a Parallel Press / Mixer that block is a {@link ParallelPartBlockEntity}; it resolves to its master.
 * <p>
 * Routed machines also collect a packing lane's results through {@code acceptOutputs}.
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

    /** A Routed machine's lane that is packing its results takes them before the basin does (see BasinPacking). */
    @WrapMethod(method = "acceptOutputs")
    private boolean createevenmorerecipes$routedPacking(List<ItemStack> outputItems, List<FluidStack> outputFluids,
                                                        boolean simulate, Operation<Boolean> original) {
        Boolean packed = BasinPacking.acceptOutputs((BasinBlockEntity) (Object) this, outputItems, outputFluids, simulate,
            (items, fluids, sim) -> original.call(items, fluids, sim));
        return packed != null ? packed : original.call(outputItems, outputFluids, simulate);
    }
}
