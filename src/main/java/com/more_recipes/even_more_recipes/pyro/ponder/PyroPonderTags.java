package com.more_recipes.even_more_recipes.pyro.ponder;

import com.more_recipes.even_more_recipes.kinetic.ponder.KineticPonder;

import net.createmod.ponder.api.registration.PonderTagRegistrationHelper;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;

/**
 * The "Pyro" Ponder tag (title and description are read by {@code tools/gen_ponder_lang.py}: plain string literals). Called
 * from {@code KineticPonderTags.register}.
 */
public final class PyroPonderTags {

    public static final ResourceLocation PYRO = KineticPonder.id("pyro");

    private PyroPonderTags() {}

    public static final String[] ITEMS = {
        "fuel_briquette_press", "ash_pan", "fire_pit", "bonfire", "fireplace", "flue_pipe",
        "star_roller", "rocket_roller", "mortar_tube", "mortar_rack", "firing_board",
        "plunger_detonator", "remote_detonator", "trench_charge", "terrace_charge", "dynamite_stick", "blast_blanket",
        "dynamite_roller", "stirling_engine", "two_stroke_engine", "throttle_valve", "gas_engine", "rotary_engine",
        "cogeneration_unit", "pellet_burner", "gas_burner", "oil_burner", "heat_conduit", "heat_vent", "storage_heater",
        "burner_gauge", "heat_detector", "fire_control_panel", "firebreak", "iron_flame_jet_trap", "bronze_flame_jet_trap",
        "steel_flame_jet_trap", "blazesteel_flame_jet_trap", "incendiary_mine", "ember_bed", "napalm_pit",
        "smoke_screen_generator", "turbocharger", "nitrous_injector", "exhaust_recuperator", "catalytic_converter",
    };

    public static void register(PonderTagRegistrationHelper<ResourceLocation> helper) {
        helper.registerTag(PYRO)
            .addToIndex()
            .item(BuiltInRegistries.ITEM.get(KineticPonder.id("fire_pit")), true, false)
            .title("Pyro")
            .description("Fires, fuels, fireworks, demolition, engines, burners, fire safety and traps")
            .register();

        var tag = helper.addToTag(PYRO);
        for (String item : ITEMS)
            tag.add(KineticPonder.id(item));
    }
}
