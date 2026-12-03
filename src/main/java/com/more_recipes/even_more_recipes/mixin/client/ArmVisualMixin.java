package com.more_recipes.even_more_recipes.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Slice;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.more_recipes.even_more_recipes.advanced_logistics.arm.AdvancedArmBlockEntity;
import com.more_recipes.even_more_recipes.advanced_logistics.client.AdvancedArmPartials;
import com.simibubi.create.content.kinetics.base.SingleAxisRotatingVisual;
import com.simibubi.create.content.kinetics.mechanicalArm.ArmBlockEntity;
import com.simibubi.create.content.kinetics.mechanicalArm.ArmVisual;

import dev.engine_room.flywheel.api.model.Model;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.model.baked.PartialModel;

/**
 * Flywheel rendering of the arm: recoloured parts on the Advanced Mechanical Arm. Extends the visual's superclass to
 * read its protected {@code blockEntity} field. The constructor's first partial (the cog) is built before
 * {@code super()}, where an instance handler can't run, so the constructor wrap starts at the base part.
 */
@Mixin(ArmVisual.class)
public abstract class ArmVisualMixin extends SingleAxisRotatingVisual<ArmBlockEntity> {

    private ArmVisualMixin(VisualizationContext context, ArmBlockEntity blockEntity, float partialTick, Model model) {
        super(context, blockEntity, partialTick, model);
    }

    @WrapOperation(method = "<init>",
        slice = @Slice(from = @At(value = "FIELD",
            target = "Lcom/simibubi/create/AllPartialModels;ARM_BASE:Ldev/engine_room/flywheel/lib/model/baked/PartialModel;")),
        at = @At(value = "INVOKE",
            target = "Ldev/engine_room/flywheel/lib/model/Models;partial(Ldev/engine_room/flywheel/lib/model/baked/PartialModel;)Ldev/engine_room/flywheel/api/model/Model;"),
        remap = false)
    private Model createevenmorerecipes$advancedParts(PartialModel partial, Operation<Model> original) {
        return original.call(swap(partial));
    }

    /** The claw (with or without goggles) is rebuilt on update. */
    @WrapOperation(method = "update",
        at = @At(value = "INVOKE",
            target = "Ldev/engine_room/flywheel/lib/model/Models;partial(Ldev/engine_room/flywheel/lib/model/baked/PartialModel;)Ldev/engine_room/flywheel/api/model/Model;"),
        remap = false)
    private Model createevenmorerecipes$advancedClaw(PartialModel partial, Operation<Model> original) {
        return original.call(swap(partial));
    }

    private PartialModel swap(PartialModel partial) {
        return blockEntity instanceof AdvancedArmBlockEntity ? AdvancedArmPartials.swap(partial) : partial;
    }
}
