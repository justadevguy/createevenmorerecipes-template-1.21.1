package com.more_recipes.even_more_recipes.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.more_recipes.even_more_recipes.compressed_frogport.CompressedFrogportBlockEntity;
import com.more_recipes.even_more_recipes.compressed_frogport.client.CompressedFrogportPartials;
import com.more_recipes.even_more_recipes.network.client.CargoFrogportPartials;
import com.more_recipes.even_more_recipes.network.frogport.CargoFrogportBlockEntity;
import com.simibubi.create.content.logistics.packagePort.frogport.FrogportBlockEntity;
import com.simibubi.create.content.logistics.packagePort.frogport.FrogportVisual;

import dev.engine_room.flywheel.api.model.Model;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import dev.engine_room.flywheel.lib.visual.AbstractBlockEntityVisual;

/**
 * Flywheel rendering of the frog: recoloured parts on the Compressed Frogport. Extends the visual's superclass to
 * read its protected {@code blockEntity} field (set before any of these calls, including the constructor's).
 */
@Mixin(FrogportVisual.class)
public abstract class FrogportVisualMixin extends AbstractBlockEntityVisual<FrogportBlockEntity> {

    private FrogportVisualMixin(VisualizationContext ctx, FrogportBlockEntity blockEntity, float partialTick) {
        super(ctx, blockEntity, partialTick);
    }

    @WrapOperation(method = {"<init>", "updateGoggles"},
        at = @At(value = "INVOKE",
            target = "Ldev/engine_room/flywheel/lib/model/Models;partial(Ldev/engine_room/flywheel/lib/model/baked/PartialModel;)Ldev/engine_room/flywheel/api/model/Model;"),
        remap = false)
    private Model createevenmorerecipes$compressedParts(PartialModel partial, Operation<Model> original) {
        if (blockEntity instanceof CargoFrogportBlockEntity)
            partial = CargoFrogportPartials.swap(partial);
        else if (blockEntity instanceof CompressedFrogportBlockEntity)
            partial = CompressedFrogportPartials.swap(partial);
        return original.call(partial);
    }
}
