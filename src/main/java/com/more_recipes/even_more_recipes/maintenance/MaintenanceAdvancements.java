package com.more_recipes.even_more_recipes.maintenance;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.industry.distillation.PlayerTrigger;

import net.minecraft.advancements.CriterionTrigger;
import net.minecraft.core.registries.Registries;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** The Maintenance update's code-awarded advancement triggers (tree {@code advancement/maintenance/}). */
public final class MaintenanceAdvancements {

    private MaintenanceAdvancements() {}

    public static final DeferredRegister<CriterionTrigger<?>> TRIGGERS =
        DeferredRegister.create(Registries.TRIGGER_TYPE, CreateEvenMoreRecipes.MODID);

    /** {@code maintenance/fully_serviced}: a player's buff made a machine Fully Serviced (4+ channels). */
    public static final DeferredHolder<CriterionTrigger<?>, PlayerTrigger> FULLY_SERVICED =
        TRIGGERS.register("maintenance_fully_serviced", PlayerTrigger::new);
    /** {@code maintenance/overclocked}: a machine's buffs reached the x6 hard ceiling. */
    public static final DeferredHolder<CriterionTrigger<?>, PlayerTrigger> OVERCLOCKED =
        TRIGGERS.register("maintenance_overclocked", PlayerTrigger::new);

    static void register(IEventBus modEventBus) {
        TRIGGERS.register(modEventBus);
    }
}
