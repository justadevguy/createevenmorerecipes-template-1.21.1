package com.more_recipes.even_more_recipes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.more_recipes.even_more_recipes.compressed_engine.CompressedSteamEngineBlock;
import com.more_recipes.even_more_recipes.compressed_engine.CompressedSteamEngineBlockEntity;
import com.more_recipes.even_more_recipes.compressed_tank.CompressedFluidTankBlock;
import com.simibubi.create.content.kinetics.steamEngine.SteamEngineBlockEntity;
import com.tterrag.registrate.util.entry.BlockEntry;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/** Lets Create's Steam Engine code run the Compressed Steam Engine, and pairs engines with tanks strictly. */
@Mixin(SteamEngineBlockEntity.class)
public abstract class SteamEngineBlockEntityMixin {

    /**
     * An engine only runs when the block behind it is the right tank: Create's check (exactly a Fluid Tank)
     * for normal engines, a Compressed Fluid Tank for compressed engines.
     */
    @WrapOperation(method = "isValid",
        at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/block/state/BlockState;is(Lnet/minecraft/world/level/block/Block;)Z"),
        remap = false)
    private boolean createevenmorerecipes$pairEngineWithTank(BlockState tankState, Block block, Operation<Boolean> original) {
        if ((Object) this instanceof CompressedSteamEngineBlockEntity)
            return tankState.getBlock() instanceof CompressedFluidTankBlock;
        return original.call(tankState, block);
    }

    /** Create checks "is this block a Steam Engine?" before running and animating. Accept the compressed one too. */
    @WrapOperation(method = {"tick", "getTargetAngle"},
        at = @At(value = "INVOKE",
            target = "Lcom/tterrag/registrate/util/entry/BlockEntry;has(Lnet/minecraft/world/level/block/state/BlockState;)Z"),
        remap = false)
    private boolean createevenmorerecipes$acceptCompressedEngine(BlockEntry<?> entry, BlockState state, Operation<Boolean> original) {
        return original.call(entry, state) || state.getBlock() instanceof CompressedSteamEngineBlock;
    }
}
