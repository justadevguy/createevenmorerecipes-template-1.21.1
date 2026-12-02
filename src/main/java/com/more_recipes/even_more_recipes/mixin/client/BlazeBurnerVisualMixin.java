package com.more_recipes.even_more_recipes.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.more_recipes.even_more_recipes.extreme_burner.ExtremeBlazeBurnerBlock;
import com.more_recipes.even_more_recipes.extreme_burner.client.UltraBurnerPartials;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlockEntity;
import com.simibubi.create.content.processing.burner.BlazeBurnerVisual;

import dev.engine_room.flywheel.api.model.Model;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import dev.engine_room.flywheel.lib.visual.AbstractBlockEntityVisual;
import net.createmod.catnip.render.SpriteShiftEntry;

/**
 * Flywheel rendering: purple blaze, rods and flame on an Ultra-heated Extreme Blaze Burner.
 * (Extends the visual's parent class only to read its blockEntity field.)
 */
@Mixin(BlazeBurnerVisual.class)
public abstract class BlazeBurnerVisualMixin extends AbstractBlockEntityVisual<BlazeBurnerBlockEntity> {

    private BlazeBurnerVisualMixin(VisualizationContext ctx, BlazeBurnerBlockEntity blockEntity, float partialTick) {
        super(ctx, blockEntity, partialTick);
    }

    @WrapOperation(method = {"<init>", "animate", "setupFlameInstance"},
        at = @At(value = "INVOKE",
            target = "Ldev/engine_room/flywheel/lib/model/Models;partial(Ldev/engine_room/flywheel/lib/model/baked/PartialModel;)Ldev/engine_room/flywheel/api/model/Model;"),
        remap = false)
    private Model createevenmorerecipes$ultraParts(PartialModel partial, Operation<Model> original) {
        if (ExtremeBlazeBurnerBlock.isUltra(blockEntity.getBlockState()))
            partial = UltraBurnerPartials.swap(partial);
        return original.call(partial);
    }

    @ModifyExpressionValue(method = "setupFlameInstance",
        at = @At(value = "FIELD",
            target = "Lcom/simibubi/create/AllSpriteShifts;SUPER_BURNER_FLAME:Lnet/createmod/catnip/render/SpriteShiftEntry;"),
        remap = false)
    private SpriteShiftEntry createevenmorerecipes$ultraFlame(SpriteShiftEntry flame) {
        return ExtremeBlazeBurnerBlock.isUltra(blockEntity.getBlockState()) ? UltraBurnerPartials.FLAME : flame;
    }
}
