package com.more_recipes.even_more_recipes.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.more_recipes.even_more_recipes.tiered_fluids.FluidTier;
import com.more_recipes.even_more_recipes.tiered_fluids.client.TieredFluidPartials;
import com.simibubi.create.content.fluids.pipes.valve.FluidValveRenderer;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.createmod.catnip.render.SuperByteBuffer;
import net.minecraft.world.level.block.state.BlockState;

/** Fallback rendering (Flywheel off) of the valve's pointer: use the tier's recoloured pointer on a tiered Fluid Valve. */
@Mixin(FluidValveRenderer.class)
public abstract class FluidValveRendererMixin {

    @WrapOperation(method = "renderSafe",
        at = @At(value = "INVOKE",
            target = "Lnet/createmod/catnip/render/CachedBuffers;partial(Ldev/engine_room/flywheel/lib/model/baked/PartialModel;Lnet/minecraft/world/level/block/state/BlockState;)Lnet/createmod/catnip/render/SuperByteBuffer;"),
        remap = false)
    private SuperByteBuffer createevenmorerecipes$tieredPointer(PartialModel partial, BlockState state,
                                                                   Operation<SuperByteBuffer> original) {
        FluidTier tier = FluidTier.of(state);
        if (tier != null)
            partial = TieredFluidPartials.of(tier).valvePointer;
        return original.call(partial, state);
    }
}
