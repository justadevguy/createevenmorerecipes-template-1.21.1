package com.more_recipes.even_more_recipes.mixin;

import org.spongepowered.asm.mixin.Mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.more_recipes.even_more_recipes.fan_extension.FanBoost;
import com.more_recipes.even_more_recipes.growing.FanAdvancements;
import com.more_recipes.even_more_recipes.growing.Growing;
import com.more_recipes.even_more_recipes.quartz.boost.FanBoosters;
import com.simibubi.create.content.kinetics.belt.behaviour.TransportedItemStackHandlerBehaviour.TransportedResult;
import com.simibubi.create.content.kinetics.belt.transport.TransportedItemStack;
import com.simibubi.create.content.kinetics.fan.processing.FanProcessing;
import com.simibubi.create.content.kinetics.fan.processing.FanProcessingType;

import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Speeds up fan processing. Each tick Create counts an item's processing timer down by one.
 * When a fan has a running extension, we repeat that step (2x, 4x or 6x per tick), stopping as soon
 * as the item is processed, so the result is the same as normal processing, only sooner.
 * A Quartz fan booster adds +1 to the multiplier of its segment ({@link FanBoosters}).
 * Bulk Growing gets half the boost ({@link Growing#boost}; a fraction is a chance of one more step).
 * A processed item in a Growing or Sanding current also awards the first-use advancements.
 */
@Mixin(value = FanProcessing.class, remap = false)
public abstract class FanProcessingMixin {

    /** Loose items flying through the air current. */
    @WrapMethod(method = "applyProcessing(Lnet/minecraft/world/entity/item/ItemEntity;Lcom/simibubi/create/content/kinetics/fan/processing/FanProcessingType;)Z")
    private static boolean createevenmorerecipes$boostItemEntity(ItemEntity entity, FanProcessingType type,
                                                                 Operation<Boolean> original) {
        int extraSteps = steps(type, entity.level().random) - 1;
        boolean processed = original.call(entity, type);
        while (extraSteps-- > 0 && !processed && !entity.isRemoved() && remainingTime(entity) > 0)
            processed = original.call(entity, type);
        if (processed)
            FanAdvancements.onProcessed(entity.level(), entity.position(), type);
        return processed;
    }

    /** Items on belts and depots in the air current. */
    @WrapMethod(method = "applyProcessing(Lcom/simibubi/create/content/kinetics/belt/transport/TransportedItemStack;Lnet/minecraft/world/level/Level;Lcom/simibubi/create/content/kinetics/fan/processing/FanProcessingType;)Lcom/simibubi/create/content/kinetics/belt/behaviour/TransportedItemStackHandlerBehaviour$TransportedResult;")
    private static TransportedResult createevenmorerecipes$boostTransported(TransportedItemStack transported, Level world,
                                                                            FanProcessingType type,
                                                                            Operation<TransportedResult> original) {
        int extraSteps = steps(type, world.random) - 1;
        TransportedResult result = original.call(transported, world, type);
        // processingTime -1 means "this item can't be processed by this fan type".
        while (extraSteps-- > 0 && result.doesNothing() && transported.processedBy == type
            && transported.processingTime >= 0)
            result = original.call(transported, world, type);
        if (!result.doesNothing() && FanBoost.origin() != null)
            FanAdvancements.onProcessed(world, Vec3.atCenterOf(FanBoost.origin()), type);
        return result;
    }

    /** Steps per tick: the Fan Extension boost, or Growing's half of it (floor, plus one with the fraction as chance). */
    private static int steps(FanProcessingType type, RandomSource random) {
        // A Quartz fan booster (Frost / Verdant Quartz Block) next to the segment's catalyst adds +1 to the total.
        int total = FanBoost.current() + FanBoosters.bonusFor(type);
        // Maintenance speed buffs of the fan multiply the steps (a fraction is a chance of one more step).
        float boost = (type == Growing.FAN_TYPE.get() ? Growing.boost(total) : total) * FanBoost.buff();
        int whole = (int) boost;
        return random.nextFloat() < boost - whole ? whole + 1 : whole;
    }

    /** The timer Create stores on a loose item: CreateData.Processing.Time. */
    private static int remainingTime(ItemEntity entity) {
        return entity.getPersistentData()
            .getCompound("CreateData")
            .getCompound("Processing")
            .getInt("Time");
    }
}
