package com.more_recipes.even_more_recipes.booster;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.industry.distillation.PlayerTrigger;

import com.more_recipes.even_more_recipes.maintenance.BuffChannel;
import com.more_recipes.even_more_recipes.maintenance.BuffGrade;
import com.more_recipes.even_more_recipes.maintenance.BuffGrades;

import net.minecraft.advancements.CriterionTrigger;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** The Booster Fluids update's code-awarded advancement triggers (tree {@code advancement/booster/}). */
public final class BoosterAdvancements {

    private BoosterAdvancements() {}

    public static final DeferredRegister<CriterionTrigger<?>> TRIGGERS =
        DeferredRegister.create(Registries.TRIGGER_TYPE, CreateEvenMoreRecipes.MODID);

    /** {@code booster/hyper}: a Booster Injector near the player gave a machine a Hyper grade (ceiling past x6). */
    public static final DeferredHolder<CriterionTrigger<?>, PlayerTrigger> HYPER =
        TRIGGERS.register("booster_hyper", PlayerTrigger::new);

    /** {@code booster/assist}: a Booster Injector fed a machine Hydraulic Assist. */
    public static final DeferredHolder<CriterionTrigger<?>, PlayerTrigger> ASSIST =
        TRIGGERS.register("booster_assist", PlayerTrigger::new);
    /** {@code booster/catalysis}: a Booster Injector fed a chemical machine Catalysis. */
    public static final DeferredHolder<CriterionTrigger<?>, PlayerTrigger> CATALYSIS =
        TRIGGERS.register("booster_catalysis", PlayerTrigger::new);
    /** {@code booster/shield}: a Booster Injector shielded a machine with Liquid Argon. */
    public static final DeferredHolder<CriterionTrigger<?>, PlayerTrigger> SHIELD =
        TRIGGERS.register("booster_shield", PlayerTrigger::new);

    /** {@code booster/afterburner}: an Afterburner fired a burst into a machine. */
    public static final DeferredHolder<CriterionTrigger<?>, PlayerTrigger> AFTERBURNER =
        TRIGGERS.register("booster_afterburner", PlayerTrigger::new);
    /** {@code booster/ozone}: Ozone reached a heater (Oxygen Lance or Injector). */
    public static final DeferredHolder<CriterionTrigger<?>, PlayerTrigger> OZONE =
        TRIGGERS.register("booster_ozone", PlayerTrigger::new);
    /** {@code booster/bloom}: Liquid Experience or Liquid Light boosted a farming machine. */
    public static final DeferredHolder<CriterionTrigger<?>, PlayerTrigger> BLOOM =
        TRIGGERS.register("booster_bloom", PlayerTrigger::new);

    /** {@code booster/bay}: a Booster Bay near the player topped up a machine. */
    public static final DeferredHolder<CriterionTrigger<?>, PlayerTrigger> BAY =
        TRIGGERS.register("booster_bay", PlayerTrigger::new);

    /** Awards the advancement of a signature grade that a Booster Injector has just given a machine. */
    public static void granted(ServerPlayer player, BuffGrade grade) {
        if (grade.channel() == BuffChannel.HYPER)
            HYPER.get().trigger(player);
        else if (grade.channel() == BuffChannel.ASSIST)
            ASSIST.get().trigger(player);
        else if (grade.channel() == BuffChannel.CATALYSIS)
            CATALYSIS.get().trigger(player);
        else if (grade == BuffGrades.LIQUID_ARGON)
            SHIELD.get().trigger(player);
        else if (grade == BuffGrades.OZONE)
            OZONE.get().trigger(player);
        else if (grade == BuffGrades.LIQUID_LIGHT || grade == BuffGrades.LIQUID_EXPERIENCE)
            BLOOM.get().trigger(player);
    }

    static void register(IEventBus modEventBus) {
        TRIGGERS.register(modEventBus);
    }
}
