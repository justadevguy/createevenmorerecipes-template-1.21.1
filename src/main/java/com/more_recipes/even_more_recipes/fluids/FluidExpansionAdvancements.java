package com.more_recipes.even_more_recipes.fluids;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.industry.distillation.PlayerTrigger;

import net.minecraft.advancements.CriterionTrigger;
import net.minecraft.core.registries.Registries;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * The Fluid Expansion's code-awarded advancement triggers (conditionless {@link PlayerTrigger}s, fired for the players
 * within 16 blocks). The tree is {@code advancement/fluids/}; the rest of it uses {@code minecraft:inventory_changed}.
 */
public final class FluidExpansionAdvancements {

    private FluidExpansionAdvancements() {}

    public static final DeferredRegister<CriterionTrigger<?>> TRIGGERS =
        DeferredRegister.create(Registries.TRIGGER_TYPE, CreateEvenMoreRecipes.MODID);

    /** {@code fluids/corroded}: a corroded pipe or tank burst ({@code FluidDecay.burst}). */
    public static final DeferredHolder<CriterionTrigger<?>, PlayerTrigger> CORRODED =
        TRIGGERS.register("fluids_corroded", PlayerTrigger::new);
    /** {@code fluids/chlor_alkali}: an Electrolyzer finished a run. */
    public static final DeferredHolder<CriterionTrigger<?>, PlayerTrigger> CHLOR_ALKALI =
        TRIGGERS.register("fluids_chlor_alkali", PlayerTrigger::new);
    /** {@code fluids/oxy_hydrogen}: an Oxy-Hydrogen Burner lit. */
    public static final DeferredHolder<CriterionTrigger<?>, PlayerTrigger> OXY_HYDROGEN =
        TRIGGERS.register("fluids_oxy_hydrogen", PlayerTrigger::new);
    /** {@code fluids/blazesteel_by_torch}: a fan blows a Bulk Fluxing current through a lit Oxy-Hydrogen Burner. */
    public static final DeferredHolder<CriterionTrigger<?>, PlayerTrigger> BLAZESTEEL_BY_TORCH =
        TRIGGERS.register("fluids_blazesteel_by_torch", PlayerTrigger::new);

    static void register(IEventBus modEventBus) {
        TRIGGERS.register(modEventBus);
    }
}
