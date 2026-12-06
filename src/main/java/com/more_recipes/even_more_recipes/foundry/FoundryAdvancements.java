package com.more_recipes.even_more_recipes.foundry;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.industry.distillation.PlayerTrigger;

import net.minecraft.advancements.CriterionTrigger;
import net.minecraft.core.registries.Registries;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * The Foundry's code-awarded advancement triggers (conditionless {@link PlayerTrigger}s, fired by the machines for the
 * players within 16 blocks of them). The tree is {@code advancement/foundry/}; the others are plain data triggers.
 */
public final class FoundryAdvancements {

    private FoundryAdvancements() {}

    public static final DeferredRegister<CriterionTrigger<?>> TRIGGERS =
        DeferredRegister.create(Registries.TRIGGER_TYPE, CreateEvenMoreRecipes.MODID);

    /** {@code foundry/blast_furnace}: a Blast Furnace (3x3x4) formed. */
    public static final DeferredHolder<CriterionTrigger<?>, PlayerTrigger> BLAST_FURNACE_FORMED =
        TRIGGERS.register("foundry_blast_furnace_formed", PlayerTrigger::new);
    /** {@code foundry/compressed_blast_furnace}: a Compressed Blast Furnace (5x5x6) formed. */
    public static final DeferredHolder<CriterionTrigger<?>, PlayerTrigger> COMPRESSED_BLAST_FURNACE_FORMED =
        TRIGGERS.register("foundry_compressed_blast_furnace_formed", PlayerTrigger::new);
    /** {@code foundry/blasting}: a Blast Furnace reached the Blasting band ({@code Temperature.BLASTING}). */
    public static final DeferredHolder<CriterionTrigger<?>, PlayerTrigger> BLASTING =
        TRIGGERS.register("foundry_blasting", PlayerTrigger::new);
    /** {@code foundry/white_hot}: a Blast Furnace reached the White-hot band ({@code Temperature.WHITE_HOT}). */
    public static final DeferredHolder<CriterionTrigger<?>, PlayerTrigger> WHITE_HOT =
        TRIGGERS.register("foundry_white_hot", PlayerTrigger::new);
    /** {@code foundry/tap_molten}: a Tap drained molten Cast Iron from a Blast Furnace. */
    public static final DeferredHolder<CriterionTrigger<?>, PlayerTrigger> TAP_MOLTEN =
        TRIGGERS.register("foundry_tap_molten", PlayerTrigger::new);
    /** {@code foundry/firebox_seething}: a Coke Firebox went Seething (Superheated). */
    public static final DeferredHolder<CriterionTrigger<?>, PlayerTrigger> FIREBOX_SEETHING =
        TRIGGERS.register("foundry_firebox_seething", PlayerTrigger::new);
    /** {@code foundry/bessemer_process}: a Bessemer Converter finished a blow. */
    public static final DeferredHolder<CriterionTrigger<?>, PlayerTrigger> BESSEMER_BLOW =
        TRIGGERS.register("foundry_bessemer_blow", PlayerTrigger::new);
    /** {@code foundry/reline}: a Bessemer Converter was relined (fired for the player who did it). */
    public static final DeferredHolder<CriterionTrigger<?>, PlayerTrigger> BESSEMER_RELINE =
        TRIGGERS.register("foundry_bessemer_reline", PlayerTrigger::new);

    /** From {@code Foundry.register}: the advancement triggers. */
    public static void register(IEventBus modEventBus) {
        TRIGGERS.register(modEventBus);
    }
}
