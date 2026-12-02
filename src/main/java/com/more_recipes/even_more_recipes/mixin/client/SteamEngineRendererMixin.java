package com.more_recipes.even_more_recipes.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.more_recipes.even_more_recipes.compressed_engine.CompressedEnginePartials;
import com.more_recipes.even_more_recipes.compressed_engine.CompressedSteamEngineBlockEntity;
import com.simibubi.create.content.kinetics.steamEngine.SteamEngineBlockEntity;
import com.simibubi.create.content.kinetics.steamEngine.SteamEngineRenderer;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.createmod.catnip.render.SuperByteBuffer;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

/** Fallback rendering (Flywheel off) of the engine's moving parts: use the recoloured parts for compressed engines. */
@Mixin(SteamEngineRenderer.class)
public abstract class SteamEngineRendererMixin {

    @WrapOperation(method = "renderSafe",
        at = @At(value = "INVOKE",
            target = "Lcom/simibubi/create/content/kinetics/steamEngine/SteamEngineRenderer;transformed(Ldev/engine_room/flywheel/lib/model/baked/PartialModel;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/Direction;Z)Lnet/createmod/catnip/render/SuperByteBuffer;"),
        remap = false)
    private SuperByteBuffer createevenmorerecipes$compressedParts(SteamEngineRenderer renderer, PartialModel partial,
                                                                 BlockState state, Direction facing, boolean roll90,
                                                                 Operation<SuperByteBuffer> original,
                                                                 @Local(argsOnly = true) SteamEngineBlockEntity be) {
        if (be instanceof CompressedSteamEngineBlockEntity)
            partial = CompressedEnginePartials.swap(partial);
        return original.call(renderer, partial, state, facing, roll90);
    }
}
