package com.more_recipes.even_more_recipes.mixin;

import org.spongepowered.asm.mixin.Mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.more_recipes.even_more_recipes.fan_extension.FanBoost;
import com.simibubi.create.content.kinetics.belt.behaviour.TransportedItemStackHandlerBehaviour.TransportedResult;
import com.simibubi.create.content.kinetics.belt.transport.TransportedItemStack;
import com.simibubi.create.content.kinetics.fan.processing.FanProcessing;
import com.simibubi.create.content.kinetics.fan.processing.FanProcessingType;

import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.Level;

/**
 * Speeds up fan processing. Each tick Create counts an item's processing timer down by one.
 * When a fan has a running extension, we repeat that step (2x, 4x or 6x per tick), stopping as soon
 * as the item is processed, so the result is the same as normal processing, only sooner.
 */
@Mixin(FanProcessing.class)
public abstract class FanProcessingMixin {

    /** Loose items flying through the air current. */
    @WrapMethod(method = "applyProcessing(Lnet/minecraft/world/entity/item/ItemEntity;Lcom/simibubi/create/content/kinetics/fan/processing/FanProcessingType;)Z")
    private static boolean createevenmorerecipes$boostItemEntity(ItemEntity entity, FanProcessingType type,
                                                                 Operation<Boolean> original) {
        int extraSteps = FanBoost.current() - 1;
        boolean processed = original.call(entity, type);
        while (extraSteps-- > 0 && !processed && !entity.isRemoved() && remainingTime(entity) > 0)
            processed = original.call(entity, type);
        return processed;
    }

    /** Items on belts and depots in the air current. */
    @WrapMethod(method = "applyProcessing(Lcom/simibubi/create/content/kinetics/belt/transport/TransportedItemStack;Lnet/minecraft/world/level/Level;Lcom/simibubi/create/content/kinetics/fan/processing/FanProcessingType;)Lcom/simibubi/create/content/kinetics/belt/behaviour/TransportedItemStackHandlerBehaviour$TransportedResult;")
    private static TransportedResult createevenmorerecipes$boostTransported(TransportedItemStack transported, Level world,
                                                                            FanProcessingType type,
                                                                            Operation<TransportedResult> original) {
        int extraSteps = FanBoost.current() - 1;
        TransportedResult result = original.call(transported, world, type);
        // processingTime -1 means "this item can't be processed by this fan type".
        while (extraSteps-- > 0 && result.doesNothing() && transported.processedBy == type
            && transported.processingTime >= 0)
            result = original.call(transported, world, type);
        return result;
    }

    /** The timer Create stores on a loose item: CreateData.Processing.Time. */
    private static int remainingTime(ItemEntity entity) {
        return entity.getPersistentData()
            .getCompound("CreateData")
            .getCompound("Processing")
            .getInt("Time");
    }
}
