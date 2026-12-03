package com.more_recipes.even_more_recipes.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.more_recipes.even_more_recipes.tiered_fluids.FluidTier;
import com.more_recipes.even_more_recipes.tiered_fluids.client.TieredFluidPartials;
import com.simibubi.create.content.kinetics.steamEngine.SteamEngineBlockEntity;
import com.simibubi.create.content.kinetics.steamEngine.SteamEngineVisual;

import dev.engine_room.flywheel.api.model.Model;
import dev.engine_room.flywheel.lib.model.baked.PartialModel;

/** Flywheel rendering of the engine's moving parts: use the tier's recoloured parts for tiered engines. */
@Mixin(SteamEngineVisual.class)
public abstract class SteamEngineVisualMixin {

    @WrapOperation(method = "<init>",
        at = @At(value = "INVOKE",
            target = "Ldev/engine_room/flywheel/lib/model/Models;partial(Ldev/engine_room/flywheel/lib/model/baked/PartialModel;)Ldev/engine_room/flywheel/api/model/Model;"),
        remap = false)
    private Model createevenmorerecipes$tieredParts(PartialModel partial, Operation<Model> original,
                                                       @Local(argsOnly = true) SteamEngineBlockEntity blockEntity) {
        FluidTier tier = FluidTier.of(blockEntity.getBlockState());
        if (tier != null)
            partial = TieredFluidPartials.of(tier).engine(partial);
        return original.call(partial);
    }
}
