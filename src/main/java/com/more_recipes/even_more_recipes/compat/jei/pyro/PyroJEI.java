package com.more_recipes.even_more_recipes.compat.jei.pyro;

import java.util.List;
import java.util.function.Supplier;

import com.more_recipes.even_more_recipes.compat.jei.frontier2.GridCategory;
import com.more_recipes.even_more_recipes.pyro.Pyro;
import com.more_recipes.even_more_recipes.pyro.demolition.PyroDemolition;
import com.more_recipes.even_more_recipes.pyro.engines.PyroEngines;
import com.more_recipes.even_more_recipes.pyro.fireworks.PyroFireworks;
import com.more_recipes.even_more_recipes.pyro.upgrades.PyroTwins;
import com.simibubi.create.compat.jei.category.CreateRecipeCategory;

import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

/**
 * JEI of Pyro: the Briquetting category (generic {@link GridCategory}) and the info pages ({@code createevenmorerecipes.info.pyro.<id>};
 * the fuel pages quote the burn time, soot and ash of {@code PyroFuels}). Hooked from {@code FrontierJEI}; every chat adds a block
 * per method.
 */
public final class PyroJEI {

    private static final String KEY = "createevenmorerecipes.info.pyro.";

    private PyroJEI() {}

    public static void addCategories(List<CreateRecipeCategory<?>> categories) {
        // chat 1: foundation
        categories.add(GridCategory.create(Pyro.Briquetting.class, Pyro.BRIQUETTING, Pyro.BRIQUETTE_PRESS.block()::get, "briquetting", twin("fuel_briquette_press")));
        // chat 3: fireworks
        categories.add(GridCategory.create(PyroFireworks.StarRolling.class, PyroFireworks.STAR_ROLLING, PyroFireworks.STAR_ROLLER.block()::get, "star_rolling", twin("star_roller")));
        categories.add(GridCategory.create(PyroFireworks.RocketRolling.class, PyroFireworks.ROCKET_ROLLING, PyroFireworks.ROCKET_ROLLER.block()::get,
            "rocket_rolling", twin("rocket_roller")));
        // chat 4: demolition
        categories.add(GridCategory.create(PyroDemolition.DynamiteRolling.class, PyroDemolition.DYNAMITE_ROLLING, PyroDemolition.DYNAMITE_ROLLER.block()::get,
            "dynamite_rolling", twin("dynamite_roller")));
    }

    private static Supplier<? extends Block> twin(String base) {
        return PyroTwins.TWINS.stream().filter(t -> t.id().equals("compressed_" + base)).findFirst().orElseThrow()
            .machine().block()::get;
    }

    public static void registerRecipes(IRecipeRegistration registration) {
        // chat 1: foundation
        info(registration, Pyro.BRIQUETTE_PRESS.stack(), "fuel_briquette_press");
        info(registration, Pyro.ASH_PAN_ITEM.toStack(), "ash_pan");
        info(registration, Pyro.FIRE_MECHANISM.toStack(), "fire_mechanism");
        info(registration, Pyro.COMBUSTION_MECHANISM.toStack(), "combustion_mechanism");
        info(registration, Pyro.FLINT_STRIKER.toStack(), "flint_striker");
        info(registration, Pyro.TINDERBOX.toStack(), "tinderbox");
        info(registration, Pyro.OIL_LIGHTER.toStack(), "oil_lighter");
        info(registration, Pyro.FIRELOG.toStack(), "firelog");
        info(registration, Pyro.PITCH_BRAND.toStack(), "pitch_brand");
        info(registration, Pyro.COAL_BRICK.toStack(), "coal_brick");
        info(registration, Pyro.FUEL_PELLET.toStack(), "fuel_pellet");
        info(registration, Pyro.SOOT.toStack(), "soot");
        // chat 2: open fires
        info(registration, Pyro.FIRE_PIT_ITEM.toStack(), "fire_pit");
        info(registration, Pyro.BONFIRE_ITEM.toStack(), "bonfire");
        info(registration, Pyro.FIREPLACE_ITEM.toStack(), "fireplace");
        info(registration, Pyro.MANTEL_ITEM.toStack(), "mantel");
        info(registration, Pyro.FLUE_PIPE_ITEM.toStack(), "flue_pipe");
        info(registration, Pyro.PITCH_TORCH_ITEM.toStack(), "pitch_torch");
        info(registration, Pyro.OIL_SCONCE_ITEM.toStack(), "oil_sconce");
        info(registration, Pyro.HAND_WARMER.toStack(), "hand_warmer");
        // chat 3: fireworks
        info(registration, PyroFireworks.STAR_ROLLER.stack(), "star_roller");
        info(registration, PyroFireworks.ROCKET_ROLLER.stack(), "rocket_roller");
        info(registration, PyroFireworks.COLOURANT_SALT.toStack(), "colourant_salt");
        info(registration, PyroFireworks.AERIAL_SHELL_1.toStack(), "aerial_shell_1");
        info(registration, PyroFireworks.AERIAL_SHELL_2.toStack(), "aerial_shell_2");
        info(registration, PyroFireworks.AERIAL_SHELL_3.toStack(), "aerial_shell_3");
        info(registration, PyroFireworks.MORTAR_TUBE_ITEM.toStack(), "mortar_tube");
        info(registration, PyroFireworks.MORTAR_RACK_ITEM.toStack(), "mortar_rack");
        info(registration, PyroFireworks.FIRING_BOARD_ITEM.toStack(), "firing_board");
        // chat 4: demolition
        info(registration, PyroDemolition.PLUNGER_DETONATOR_ITEM.toStack(), "plunger_detonator");
        info(registration, PyroDemolition.REMOTE_DETONATOR.toStack(), "remote_detonator");
        info(registration, PyroDemolition.TRENCH_CHARGE_ITEM.toStack(), "trench_charge");
        info(registration, PyroDemolition.TERRACE_CHARGE_ITEM.toStack(), "terrace_charge");
        info(registration, PyroDemolition.BLAST_BLANKET_ITEM.toStack(), "blast_blanket");
        info(registration, PyroDemolition.DYNAMITE_ROLLER.stack(), "dynamite_roller");
        info(registration, PyroDemolition.DYNAMITE_STICK_ITEM.toStack(), "dynamite_stick");
        // chat 5: engines
        info(registration, PyroEngines.STIRLING_ENGINE_ITEM.toStack(), "stirling_engine");
        info(registration, PyroEngines.TWO_STROKE_ENGINE_ITEM.toStack(), "two_stroke_engine");
        info(registration, PyroEngines.GAS_ENGINE_ITEM.toStack(), "gas_engine");
        info(registration, PyroEngines.ROTARY_ENGINE_ITEM.toStack(), "rotary_engine");
        info(registration, PyroEngines.COGENERATION_UNIT_ITEM.toStack(), "cogeneration_unit");
        info(registration, PyroEngines.THROTTLE_VALVE_ITEM.toStack(), "throttle_valve");
        info(registration, com.more_recipes.even_more_recipes.pyro.heat.PyroHeat.PELLET_BURNER_ITEM.toStack(), "pellet_burner");
        info(registration, com.more_recipes.even_more_recipes.pyro.heat.PyroHeat.GAS_BURNER_ITEM.toStack(), "gas_burner");
        info(registration, com.more_recipes.even_more_recipes.pyro.heat.PyroHeat.OIL_BURNER_ITEM.toStack(), "oil_burner");
        info(registration, com.more_recipes.even_more_recipes.pyro.heat.PyroHeat.HEAT_CONDUIT_ITEM.toStack(), "heat_conduit");
        info(registration, com.more_recipes.even_more_recipes.pyro.heat.PyroHeat.HEAT_VENT_ITEM.toStack(), "heat_vent");
        info(registration, com.more_recipes.even_more_recipes.pyro.heat.PyroHeat.STORAGE_HEATER_ITEM.toStack(), "storage_heater");
        info(registration, com.more_recipes.even_more_recipes.pyro.heat.PyroHeat.BURNER_GAUGE_ITEM.toStack(), "burner_gauge");
        // chat 7: charring and candles
        info(registration, com.more_recipes.even_more_recipes.pyro.charring.PyroCharring.CHARRED_LOG_ITEM.toStack(), "charred_log");
        info(registration, com.more_recipes.even_more_recipes.pyro.charring.PyroCharring.CHARRED_PLANKS_ITEM.toStack(), "charred_planks");
        info(registration, com.more_recipes.even_more_recipes.pyro.charring.PyroCharring.TAPER_ITEM.toStack(), "taper");
        info(registration, com.more_recipes.even_more_recipes.pyro.charring.PyroCharring.BLOWTORCH.toStack(), "blowtorch");
        info(registration, com.more_recipes.even_more_recipes.pyro.charring.PyroCharring.SOUL_BRAZIER_ITEM.toStack(), "soul_brazier");
        info(registration, com.more_recipes.even_more_recipes.pyro.charring.PyroCharring.ROASTED_SEEDS.toStack(), "roasted_seeds");
        // chat 8: fire safety
        info(registration, com.more_recipes.even_more_recipes.pyro.safety.PyroSafety.FIRE_EXTINGUISHER.toStack(), "fire_extinguisher");
        info(registration, com.more_recipes.even_more_recipes.pyro.safety.PyroSafety.HEAT_DETECTOR_ITEM.toStack(), "heat_detector");
        info(registration, com.more_recipes.even_more_recipes.pyro.safety.PyroSafety.FIREBREAK_ITEM.toStack(), "firebreak");
        info(registration, com.more_recipes.even_more_recipes.pyro.safety.PyroSafety.FIRE_CONTROL_PANEL_ITEM.toStack(), "fire_control_panel");
        info(registration, com.more_recipes.even_more_recipes.pyro.safety.PyroSafety.FLARE_GUN.toStack(), "flare_gun");
        for (var piece : com.more_recipes.even_more_recipes.pyro.safety.FireSuit.pieces())
            info(registration, piece.toStack(), "fire_suit");
        // chat 9: fire weapons and traps
        for (var jet : com.more_recipes.even_more_recipes.pyro.weapons.PyroWeapons.flameJetStacks())
            info(registration, jet, "flame_jet_trap");
        info(registration, com.more_recipes.even_more_recipes.pyro.weapons.PyroWeapons.NAPALM_PIT_ITEM.toStack(), "napalm_pit");
        info(registration, com.more_recipes.even_more_recipes.pyro.weapons.PyroWeapons.INCENDIARY_MINE_ITEM.toStack(), "incendiary_mine");
        info(registration, com.more_recipes.even_more_recipes.pyro.weapons.PyroWeapons.SMOKE_SCREEN_ITEM.toStack(), "smoke_screen_generator");
        info(registration, com.more_recipes.even_more_recipes.pyro.weapons.PyroWeapons.EMBER_BED_ITEM.toStack(), "ember_bed");
        info(registration, com.more_recipes.even_more_recipes.pyro.weapons.PyroWeapons.PITCH_ARROW.toStack(), "pitch_arrow");
        info(registration, com.more_recipes.even_more_recipes.pyro.weapons.PyroWeapons.FIRE_ARROW.toStack(), "fire_arrow");
        // chat 10: upgrades, twins and decor
        for (var stack : com.more_recipes.even_more_recipes.pyro.upgrades.PyroUpgrades.tabItems()) {
            String id = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath();
            boolean upgrade = id.equals("turbocharger") || id.equals("nitrous_injector") || id.equals("exhaust_recuperator")
                || id.equals("catalytic_converter");
            info(registration, stack, upgrade ? id : "pyro_decor");
        }
        for (var stack : com.more_recipes.even_more_recipes.pyro.upgrades.PyroTwins.tabItems())
            info(registration, stack, "compressed_pyro");
        for (var stack : PyroEngines.tabItems())
            if (stack.getDescriptionId().contains("compressed_"))
                info(registration, stack, "compressed_pyro");
        for (var stack : com.more_recipes.even_more_recipes.pyro.heat.PyroHeat.tabItems())
            if (stack.getDescriptionId().contains("compressed_"))
                info(registration, stack, "compressed_pyro");
    }

    private static void info(IRecipeRegistration registration, ItemStack stack, String page) {
        registration.addItemStackInfo(stack, Component.translatable(KEY + page));
    }
}
