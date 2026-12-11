package com.more_recipes.even_more_recipes.homestead;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.industry.distillation.PlayerTrigger;

import net.minecraft.advancements.CriterionTrigger;
import net.minecraft.core.registries.Registries;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Code-awarded advancement triggers for the Homestead & Frontier Expansion.
 */
public final class HomesteadAdvancements {

    private HomesteadAdvancements() {}

    public static final DeferredRegister<CriterionTrigger<?>> TRIGGERS =
        DeferredRegister.create(Registries.TRIGGER_TYPE, CreateEvenMoreRecipes.MODID);

    public static final DeferredHolder<CriterionTrigger<?>, PlayerTrigger> PANNING_STRIKE =
        TRIGGERS.register("homestead_panning_strike", PlayerTrigger::new);
    public static final DeferredHolder<CriterionTrigger<?>, PlayerTrigger> PROSPECTOR_PING =
        TRIGGERS.register("homestead_prospector_ping", PlayerTrigger::new);
    public static final DeferredHolder<CriterionTrigger<?>, PlayerTrigger> TOOL_HONED =
        TRIGGERS.register("homestead_tool_honed", PlayerTrigger::new);
    public static final DeferredHolder<CriterionTrigger<?>, PlayerTrigger> ZIPLINE_RIDE =
        TRIGGERS.register("homestead_zipline_ride", PlayerTrigger::new);
    public static final DeferredHolder<CriterionTrigger<?>, PlayerTrigger> FLARE_FIRED =
        TRIGGERS.register("homestead_flare_fired", PlayerTrigger::new);

    static void register(IEventBus modEventBus) {
        TRIGGERS.register(modEventBus);
    }
}
