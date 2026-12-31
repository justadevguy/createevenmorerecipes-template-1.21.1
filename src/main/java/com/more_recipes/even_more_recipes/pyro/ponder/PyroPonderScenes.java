package com.more_recipes.even_more_recipes.pyro.ponder;

import static com.more_recipes.even_more_recipes.kinetic.ponder.KineticPonder.id;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.pyro.ponder.scenes.PyroScenes;

import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.minecraft.resources.ResourceLocation;

/**
 * Registers the Pyro scenes (called from {@code KineticPonderScenes.register}). Structures are written by
 * {@code tools/ponder/pyro.py} ({@code ponder/pyro/<name>.nbt}), text is read by {@code tools/gen_ponder_lang.py}.
 */
public final class PyroPonderScenes {

    private PyroPonderScenes() {}

    private static List<ResourceLocation> plain(String... names) {
        List<ResourceLocation> list = new ArrayList<>();
        for (String name : names)
            list.add(id(name));
        return list;
    }

    public static void register(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        ResourceLocation tag = PyroPonderTags.PYRO;
        helper.forComponents(plain("fuel_briquette_press", "ash_pan"))
            .addStoryBoard("pyro/press", PyroScenes::press, tag);
        helper.forComponents(plain("fire_pit", "bonfire", "fireplace", "flue_pipe", "ash_pan"))
            .addStoryBoard("pyro/open_fire", PyroScenes::openFire, tag);
        helper.forComponents(plain("star_roller", "rocket_roller", "mortar_tube", "mortar_rack", "firing_board"))
            .addStoryBoard("pyro/fireworks", PyroScenes::fireworks, tag);
        helper.forComponents(plain("plunger_detonator", "remote_detonator", "trench_charge", "terrace_charge", "dynamite_stick",
                "blast_blanket", "dynamite_roller"))
            .addStoryBoard("pyro/demolition", PyroScenes::demolition, tag);
        helper.forComponents(plain("stirling_engine", "two_stroke_engine", "throttle_valve"))
            .addStoryBoard("pyro/engines", PyroScenes::engines, tag);
        helper.forComponents(plain("gas_engine", "rotary_engine", "cogeneration_unit"))
            .addStoryBoard("pyro/tank_engines", PyroScenes::tankEngines, tag);
        helper.forComponents(plain("pellet_burner", "gas_burner", "oil_burner", "heat_conduit", "heat_vent"))
            .addStoryBoard("pyro/burners", PyroScenes::burners, tag);
        helper.forComponents(plain("storage_heater", "burner_gauge"))
            .addStoryBoard("pyro/storage", PyroScenes::storage, tag);
        helper.forComponents(plain("heat_detector", "fire_control_panel", "firebreak"))
            .addStoryBoard("pyro/safety", PyroScenes::safety, tag);
        helper.forComponents(plain("iron_flame_jet_trap", "bronze_flame_jet_trap", "steel_flame_jet_trap",
                "blazesteel_flame_jet_trap", "incendiary_mine", "ember_bed", "napalm_pit", "smoke_screen_generator"))
            .addStoryBoard("pyro/traps", PyroScenes::traps, tag);
        helper.forComponents(plain("turbocharger", "nitrous_injector", "exhaust_recuperator", "catalytic_converter"))
            .addStoryBoard("pyro/upgrades", PyroScenes::upgrades, tag);
    }
}
