package com.more_recipes.even_more_recipes.infrastructure;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.industry.distillation.PlayerTrigger;

import net.minecraft.advancements.CriterionTrigger;
import net.minecraft.core.registries.Registries;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * The Infrastructure update's code-awarded advancement triggers (conditionless {@link PlayerTrigger}s). The tree is
 * {@code advancement/infrastructure/}; every other advancement there is a plain data trigger.
 */
public final class InfrastructureAdvancements {

    private InfrastructureAdvancements() {}

    public static final DeferredRegister<CriterionTrigger<?>> TRIGGERS =
        DeferredRegister.create(Registries.TRIGGER_TYPE, CreateEvenMoreRecipes.MODID);

    /** {@code infrastructure/lockdown}: a Blast Door was locked (fired for the player who locks it). */
    public static final DeferredHolder<CriterionTrigger<?>, PlayerTrigger> LOCKDOWN =
        TRIGGERS.register("infrastructure_lockdown", PlayerTrigger::new);
    /** {@code infrastructure/all_hands}: an Emergency Stop was latched (fired for the player who pressed it). */
    public static final DeferredHolder<CriterionTrigger<?>, PlayerTrigger> ALL_HANDS =
        TRIGGERS.register("infrastructure_all_hands", PlayerTrigger::new);
    /**
     * {@code infrastructure/up_in_smoke}: a host reached 8 smokestack segments. NOT fired yet: it must be fired from
     * the smokestack host code ({@code triggerNear(level, hostPos)} when a host's counted draft first reaches 8).
     */
    public static final DeferredHolder<CriterionTrigger<?>, PlayerTrigger> UP_IN_SMOKE =
        TRIGGERS.register("infrastructure_up_in_smoke", PlayerTrigger::new);
    /** {@code infrastructure/lift_off}: a player was carried to the top of a Superheated (12 block) Steam Vent column. */
    public static final DeferredHolder<CriterionTrigger<?>, PlayerTrigger> LIFT_OFF =
        TRIGGERS.register("infrastructure_lift_off", PlayerTrigger::new);

    /** From {@code Infrastructure.register}: the advancement triggers. */
    public static void register(IEventBus modEventBus) {
        TRIGGERS.register(modEventBus);
    }
}
