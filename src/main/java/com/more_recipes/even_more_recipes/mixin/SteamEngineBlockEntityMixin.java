package com.more_recipes.even_more_recipes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.more_recipes.even_more_recipes.compressed_tank.CompressedFluidTankBlock;
import com.simibubi.create.content.kinetics.steamEngine.SteamEngineBlockEntity;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Steam Engines only run when the block behind them is exactly Create's Fluid Tank.
 * Also accept the Compressed Fluid Tank so it works as a boiler.
 */
@Mixin(SteamEngineBlockEntity.class)
public abstract class SteamEngineBlockEntityMixin {

    @WrapOperation(method = "isValid",
        at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/block/state/BlockState;is(Lnet/minecraft/world/level/block/Block;)Z"),
        remap = false)
    private boolean createevenmorerecipes$acceptCompressedTank(BlockState state, Block block, Operation<Boolean> original) {
        return original.call(state, block) || state.getBlock() instanceof CompressedFluidTankBlock;
    }
}
