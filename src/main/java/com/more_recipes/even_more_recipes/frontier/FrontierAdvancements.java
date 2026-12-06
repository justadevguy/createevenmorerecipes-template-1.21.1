package com.more_recipes.even_more_recipes.frontier;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.industry.distillation.PlayerTrigger;

import net.minecraft.advancements.CriterionTrigger;
import net.minecraft.core.registries.Registries;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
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
    // FR6 Copper Kettle
    /** A Copper Kettle started making steam. */
    public static final DeferredHolder<CriterionTrigger<?>, PlayerTrigger> COPPER_KETTLE_TRIGGER =
        TRIGGERS.register("frontier_copper_kettle", PlayerTrigger::new);
    // FR7 Pot Still
    /** {@code frontier/pot_still}: a Pot Still finished a run. */
    public static final DeferredHolder<CriterionTrigger<?>, PlayerTrigger> POT_STILL =
        TRIGGERS.register("frontier_pot_still", PlayerTrigger::new);
    // FR13 Brass Crafting Bench
    // FR16 Storm Collector

    /** From {@code Frontier.register}: the advancement triggers. */
    static void register(IEventBus modEventBus) {
        TRIGGERS.register(modEventBus);
    }
}
