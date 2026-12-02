package com.more_recipes.even_more_recipes.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.more_recipes.even_more_recipes.compressed_pipes.CompressedFluidBlock;
import com.more_recipes.even_more_recipes.compressed_pipes.client.CompressedPipePartials;
import com.simibubi.create.content.fluids.pipes.valve.FluidValveRenderer;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.createmod.catnip.render.SuperByteBuffer;
import net.minecraft.world.level.block.state.BlockState;

/** Fallback rendering (Flywheel off) of the valve's pointer: use the recoloured pointer on a Compressed Fluid Valve. */
@Mixin(FluidValveRenderer.class)
public abstract class FluidValveRendererMixin {

    @WrapOperation(method = "renderSafe",
        at = @At(value = "INVOKE",
            target = "Lnet/createmod/catnip/render/CachedBuffers;partial(Ldev/engine_room/flywheel/lib/model/baked/PartialModel;Lnet/minecraft/world/level/block/state/BlockState;)Lnet/createmod/catnip/render/SuperByteBuffer;"),
        remap = false)
    private SuperByteBuffer createevenmorerecipes$compressedPointer(PartialModel partial, BlockState state,
                                                                   Operation<SuperByteBuffer> original) {
        if (CompressedFluidBlock.isCompressed(state))
            partial = CompressedPipePartials.VALVE_POINTER;
        return original.call(partial, state);
    }
}
