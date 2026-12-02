package com.more_recipes.even_more_recipes.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.more_recipes.even_more_recipes.compressed_pipes.CompressedFluidBlock;
import com.more_recipes.even_more_recipes.compressed_pipes.client.CompressedPipePartials;
import com.simibubi.create.content.fluids.pipes.valve.FluidValveBlockEntity;
import com.simibubi.create.content.fluids.pipes.valve.FluidValveVisual;

import dev.engine_room.flywheel.api.model.Model;
import dev.engine_room.flywheel.lib.model.baked.PartialModel;

/** Flywheel rendering of the valve's pointer: use the recoloured pointer on a Compressed Fluid Valve. */
@Mixin(FluidValveVisual.class)
public abstract class FluidValveVisualMixin {

    @WrapOperation(method = "<init>",
        at = @At(value = "INVOKE",
            target = "Ldev/engine_room/flywheel/lib/model/Models;partial(Ldev/engine_room/flywheel/lib/model/baked/PartialModel;)Ldev/engine_room/flywheel/api/model/Model;"),
        remap = false)
    private Model createevenmorerecipes$compressedPointer(PartialModel partial, Operation<Model> original,
                                                         @Local(argsOnly = true) FluidValveBlockEntity blockEntity) {
        if (CompressedFluidBlock.isCompressed(blockEntity.getBlockState()))
            partial = CompressedPipePartials.VALVE_POINTER;
        return original.call(partial);
    }
}
