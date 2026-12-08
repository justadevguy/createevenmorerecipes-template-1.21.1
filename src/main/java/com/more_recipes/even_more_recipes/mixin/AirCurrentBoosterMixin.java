package com.more_recipes.even_more_recipes.mixin;

import java.util.function.Function;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.more_recipes.even_more_recipes.quartz.boost.FanBoosters;
import com.simibubi.create.content.kinetics.belt.behaviour.TransportedItemStackHandlerBehaviour;
import com.simibubi.create.content.kinetics.belt.behaviour.TransportedItemStackHandlerBehaviour.TransportedResult;
import com.simibubi.create.content.kinetics.belt.transport.TransportedItemStack;
import com.simibubi.create.content.kinetics.fan.AirCurrent;
import com.simibubi.create.content.kinetics.fan.processing.FanProcessingType;

/**
 * Quartz fan boosters (see {@link FanBoosters}): works out which segments are boosted on every rebuild, and tells
 * {@code FanProcessingMixin} which boosted type the entity or belt about to be processed is in. Nozzle outlets run the
 * same {@code AirCurrent} code, so they are covered too. Separate from AirCurrentMixin, which other stages share.
 */
@Mixin(value = AirCurrent.class, remap = false)
public abstract class AirCurrentBoosterMixin {

    /** This current's boosted segments, refreshed whenever Create rebuilds it. */
    @Unique
    private FanBoosters.Scan createevenmorerecipes$boosters = FanBoosters.Scan.EMPTY;

    /** Covers every return, including the early one when the fan stops (which clears the segments). */
    @Inject(method = "rebuild", at = @At("RETURN"))
    private void createevenmorerecipes$scanBoosters(CallbackInfo ci) {
        createevenmorerecipes$boosters = FanBoosters.scan((AirCurrent) (Object) this);
    }

    /** Never leaves a selection behind, even after an exception inside a tick. */
    @Inject(method = "tick", at = @At("HEAD"))
    private void createevenmorerecipes$clearBoosterStart(CallbackInfo ci) {
        FanBoosters.clear();
    }

    @Inject(method = "tick", at = @At("RETURN"))
    private void createevenmorerecipes$clearBoosterEnd(CallbackInfo ci) {
        FanBoosters.clear();
    }

    /** Loose items: Create asks for the type at the entity's distance right before processing it. */
    @WrapOperation(method = "tickAffectedEntities", at = @At(value = "INVOKE",
        target = "Lcom/simibubi/create/content/kinetics/fan/AirCurrent;getTypeAt(F)Lcom/simibubi/create/content/kinetics/fan/processing/FanProcessingType;"))
    private FanProcessingType createevenmorerecipes$selectEntity(AirCurrent instance, float offset,
                                                                  Operation<FanProcessingType> original) {
        FanBoosters.select(createevenmorerecipes$boosters, instance, offset);
        return original.call(instance, offset);
    }

    /** Items on belts and depots. */
    @WrapOperation(method = "tickAffectedHandlers", at = @At(value = "INVOKE",
        target = "Lcom/simibubi/create/content/kinetics/belt/behaviour/TransportedItemStackHandlerBehaviour;handleProcessingOnAllItems(Ljava/util/function/Function;)V"))
    private void createevenmorerecipes$selectHandler(TransportedItemStackHandlerBehaviour handler,
                                                     Function<TransportedItemStack, TransportedResult> processor,
                                                     Operation<Void> original) {
        FanBoosters.select(createevenmorerecipes$boosters, (AirCurrent) (Object) this, handler.getPos());
        original.call(handler, processor);
        FanBoosters.clear();
    }
}
