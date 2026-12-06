package com.more_recipes.even_more_recipes.frontier;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.industry.distillation.PlayerTrigger;

import net.minecraft.advancements.CriterionTrigger;
import net.minecraft.core.registries.Registries;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * The Frontier's code-awarded advancement triggers (conditionless {@link PlayerTrigger}s, fired by the machines for the
 * players within 16 blocks of them). The tree is {@code advancement/frontier/}; most of it uses plain data triggers.
 * A stage that needs a code trigger adds ONE field here under its own comment, named {@code frontier_<what>}.
 */
public final class FrontierAdvancements {

    private FrontierAdvancements() {}

    public static final DeferredRegister<CriterionTrigger<?>> TRIGGERS =
        DeferredRegister.create(Registries.TRIGGER_TYPE, CreateEvenMoreRecipes.MODID);

    // FR5 Horse Gin
    /** A mob was harnessed to a Horse Gin. */
    public static final DeferredHolder<CriterionTrigger<?>, PlayerTrigger> HORSE_GIN =
        TRIGGERS.register("frontier_horse_gin", PlayerTrigger::new);
    /** Diamond Horse Armor sits in the harness slot of a Horse Gin that has a mob. */
    public static final DeferredHolder<CriterionTrigger<?>, PlayerTrigger> DIAMOND_GIN =
        TRIGGERS.register("frontier_diamond_gin", PlayerTrigger::new);
    // FR6 Copper Kettle
    // FR13 Brass Crafting Bench
    // FR16 Storm Collector

    /** From {@code Frontier.register}: the advancement triggers. */
    static void register(IEventBus modEventBus) {
        TRIGGERS.register(modEventBus);
    }
}
