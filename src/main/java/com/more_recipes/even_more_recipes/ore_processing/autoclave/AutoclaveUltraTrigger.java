package com.more_recipes.even_more_recipes.ore_processing.autoclave;

import java.util.Optional;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.advancements.critereon.ContextAwarePredicate;
import net.minecraft.advancements.critereon.ItemPredicate;
import net.minecraft.advancements.critereon.SimpleCriterionTrigger;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

/**
 * {@code createevenmorerecipes:autoclave_ultra_growth}: fired for the players near an Autoclave when it finishes a
 * run of an {@code "ultra": true} recipe. The condition is an optional predicate on the main result.
 */
public class AutoclaveUltraTrigger extends SimpleCriterionTrigger<AutoclaveUltraTrigger.TriggerInstance> {

    @Override
    public Codec<TriggerInstance> codec() {
        return TriggerInstance.CODEC;
    }

    public void trigger(ServerPlayer player, ItemStack result) {
        trigger(player, instance -> instance.matches(result));
    }

    public record TriggerInstance(Optional<ContextAwarePredicate> player, Optional<ItemPredicate> result)
        implements SimpleCriterionTrigger.SimpleInstance {

        public static final Codec<TriggerInstance> CODEC = RecordCodecBuilder.create(i -> i.group(
            ContextAwarePredicate.CODEC.optionalFieldOf("player").forGetter(TriggerInstance::player),
            ItemPredicate.CODEC.optionalFieldOf("result").forGetter(TriggerInstance::result)
        ).apply(i, TriggerInstance::new));

        public boolean matches(ItemStack stack) {
            return result.isEmpty() || result.get().test(stack);
        }
    }
}
