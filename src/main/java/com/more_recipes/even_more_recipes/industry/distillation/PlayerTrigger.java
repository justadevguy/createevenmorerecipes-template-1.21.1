package com.more_recipes.even_more_recipes.industry.distillation;

import java.util.Optional;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.advancements.critereon.ContextAwarePredicate;
import net.minecraft.advancements.critereon.SimpleCriterionTrigger;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

/**
 * An advancement trigger with no conditions of its own (only the optional {@code player} predicate), fired by a
 * machine for the players near it: {@code createevenmorerecipes:distillation_full_column} (a Distillation Column
 * produced a level-8 output), {@code distillation_cracking}, {@code distillation_max_reflux} and
 * {@code createevenmorerecipes:combustion_coolant} (a Combustion Engine runs on Coolant).
 */
public class PlayerTrigger extends SimpleCriterionTrigger<PlayerTrigger.TriggerInstance> {

    /** How far from the machine a player still gets it. */
    public static final double RANGE = 16;

    @Override
    public Codec<TriggerInstance> codec() {
        return TriggerInstance.CODEC;
    }

    public void trigger(ServerPlayer player) {
        trigger(player, instance -> true);
    }

    /** Fires for every server player within {@value #RANGE} blocks of the position. */
    public void triggerNear(Level level, BlockPos pos) {
        if (level == null || level.isClientSide)
            return;
        for (ServerPlayer player : level.getEntitiesOfClass(ServerPlayer.class, new AABB(pos).inflate(RANGE)))
            trigger(player);
    }

    public record TriggerInstance(Optional<ContextAwarePredicate> player) implements SimpleCriterionTrigger.SimpleInstance {

        public static final Codec<TriggerInstance> CODEC = RecordCodecBuilder.create(i -> i.group(
            ContextAwarePredicate.CODEC.optionalFieldOf("player").forGetter(TriggerInstance::player)
        ).apply(i, TriggerInstance::new));
    }
}
