package com.more_recipes.even_more_recipes.compat.jei;

import java.util.List;
import java.util.Map;

import com.more_recipes.even_more_recipes.fluids.ExpansionFluids;
import com.more_recipes.even_more_recipes.booster.BoosterFluids;
import com.more_recipes.even_more_recipes.fluids2.Fluids2;
import com.more_recipes.even_more_recipes.fluids3.Fluids3;
import com.more_recipes.even_more_recipes.fluids4.Fluids4;
import com.more_recipes.even_more_recipes.industry.IndustryFluids;
import com.more_recipes.even_more_recipes.maintenance.MaintenanceFluids;
import com.more_recipes.even_more_recipes.ore_processing.OreProcessing;

import mezz.jei.api.neoforge.NeoForgeTypes;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * JEI info pages of the Maintenance update (lang {@code createevenmorerecipes.info.maintenance.<page>}); its grades are
 * on the Machine Buffs page ({@link MachineBuffsCategory}, registered by {@link LubricationJEI}). Pages are shared per
 * channel and per block family; an item that is missing is skipped. The numbers are copied by hand from
 * {@code BuffGrades}, {@code MachineBuffs} and the block entities: change both together.
 */
public final class MaintenanceJEI {

    private static final String KEY = "createevenmorerecipes.info.maintenance.";

    /** Page -> item ids that show it. */
    private static final Map<String, List<String>> PAGES = Map.ofEntries(
        Map.entry("cooling", List.of("ice_pack", "packed_ice_pack", "blue_ice_pack", "coolant_jacket", "compressed_coolant_jacket")),
        Map.entry("damping", List.of("felt_pad", "cork_mount", "spring_mount", "rubber_isolator")),
        Map.entry("cutting", List.of("cutting_fluid_nozzle", "compressed_cutting_fluid_nozzle")),
        Map.entry("fuel", List.of("fuel_stabilizer", "combustion_catalyst", "blazing_additive", "oxygen_lance",
            "compressed_oxygen_lance")),
        Map.entry("overdrive", List.of("overdrive_charge", "supercharged_overdrive_charge", "overdrive_coil")),
        Map.entry("overdrive_coil", List.of("overdrive_coil")),
        Map.entry("byproduct", List.of("sorting_reagent", "refining_reagent", "zeolite_reagent", "prismatic_reagent")),
        Map.entry("attachment", List.of("coolant_jacket", "compressed_coolant_jacket", "cutting_fluid_nozzle",
            "compressed_cutting_fluid_nozzle", "oxygen_lance", "compressed_oxygen_lance")),
        Map.entry("speed_cap", List.of("bronze_heat_sink", "cast_iron_heat_sink", "steel_heat_sink", "titanium_heat_sink",
            "cryosteel_heat_sink", "overclock_governor", "cryo_governor")),
        Map.entry("kit", List.of("maintenance_kit")),
        Map.entry("tablet", List.of("maintenance_tablet")),
        Map.entry("service_bay", List.of("service_bay", "compressed_service_bay")),
        Map.entry("service_gauge", List.of("service_gauge")),
        // Booster Fluids: Hyper (chat 1), chat 3
        Map.entry("hyper", List.of("booster_injector", "compressed_booster_injector")),
        Map.entry("booster_bay", List.of("booster_bay")),
        Map.entry("afterburner", List.of("afterburner")),
        Map.entry("booster_cell", List.of("booster_cell")),
        Map.entry("injector_rack", List.of("injector_rack_casing", "injector_rack_plating", "injector_rack_panel",
            "injector_rack_grate", "injector_rack_vent", "injector_rack_lamp", "injector_rack_pillar", "injector_rack_cabinet")));

    private MaintenanceJEI() {}

    static void registerRecipes(IRecipeRegistration registration) {
        for (var page : PAGES.entrySet())
            for (String id : page.getValue())
                LubricationJEI.optional(id).ifPresent(item ->
                    registration.addItemStackInfo(new ItemStack(item), Component.translatable(KEY + page.getKey())));
        // Fluids have no bucket: the pages are on the fluids themselves.
        fluid(registration, MaintenanceFluids.CRYO_COOLANT, "cooling", "speed_cap");
        fluid(registration, IndustryFluids.COOLANT, "cooling");
        fluid(registration, MaintenanceFluids.SOLUBLE_OIL, "cutting");
        fluid(registration, MaintenanceFluids.SULFURIZED_CUTTING_OIL, "cutting");
        fluid(registration, MaintenanceFluids.SYNTHETIC_CUTTING_FLUID, "cutting");
        // B12: Fluid Expansion fluids that are buffs
        fluid(registration, ExpansionFluids.CHILLED_BRINE.source().get(), "cooling");
        fluid(registration, ExpansionFluids.LIQUID_NITROGEN.source().get(), "cooling", "speed_cap");
        fluid(registration, ExpansionFluids.OXYGEN.source().get(), "fuel");
        fluid(registration, ExpansionFluids.LIQUID_OXYGEN.source().get(), "fuel");
        // Booster Fluids chat 2: signature pairs (all through a Booster Injector)
        fluid(registration, Fluids2.HYDRAULIC_FLUID.source().get(), "assist");
        fluid(registration, Fluids2.SYNTHETIC_HYDRAULIC_FLUID.source().get(), "assist");
        fluid(registration, Fluids2.SILICONE_OIL.source().get(), "damping");
        fluid(registration, Fluids4.LIQUID_ARGON.source().get(), "cutting");
        fluid(registration, Fluids2.HYDROGEN_PEROXIDE.source().get(), "catalysis");
        fluid(registration, Fluids3.FLUOROSULFURIC_ACID.source().get(), "catalysis");
        fluid(registration, Fluids2.LIQUID_HELIUM.source().get(), "hyper");
        fluid(registration, BoosterFluids.SUPERFLUID_COOLANT.source().get(), "hyper");
        // chat 3: burst and nature fluids
        fluid(registration, Fluids2.ROCKET_KEROSENE.source().get(), "afterburner");
        fluid(registration, Fluids2.HYPERGOLIC_FUEL.source().get(), "afterburner");
        fluid(registration, Fluids3.OZONE.source().get(), "ozone", "fuel");
        fluid(registration, Fluids2.LIQUID_EXPERIENCE.source().get(), "bloom");
        fluid(registration, Fluids2.LIQUID_LIGHT.source().get(), "bloom");
    }

    private static void fluid(IRecipeRegistration registration, OreProcessing.Slurry slurry, String... pages) {
        fluid(registration, slurry.source().get(), pages);
    }

    private static void fluid(IRecipeRegistration registration, net.minecraft.world.level.material.Fluid fluid, String... pages) {
        Component[] text = new Component[pages.length];
        for (int i = 0; i < pages.length; i++)
            text[i] = Component.translatable(KEY + pages[i]);
        registration.addIngredientInfo(new FluidStack(fluid, 1000), NeoForgeTypes.FLUID_STACK, text);
    }
}
