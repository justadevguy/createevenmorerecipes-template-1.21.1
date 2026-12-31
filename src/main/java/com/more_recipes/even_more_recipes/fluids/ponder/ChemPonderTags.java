package com.more_recipes.even_more_recipes.fluids.ponder;

import com.more_recipes.even_more_recipes.fluids.sulfur.SulfurBurners;
import com.more_recipes.even_more_recipes.kinetic.ponder.KineticPonder;

import net.createmod.ponder.api.registration.PonderTagRegistrationHelper;
import net.minecraft.resources.ResourceLocation;

/**
 * The "Fluid Expansion: Chemistry" Ponder tag (its title and description are read by {@code tools/gen_ponder_lang.py},
 * so keep them as plain string literals). Called from {@code KineticPonderTags.register}: the mod has one Ponder plugin.
 * The tag screen only shows items that have a scene.
 */
public final class ChemPonderTags {

    public static final ResourceLocation CHEMISTRY = KineticPonder.id("fluid_chemistry");

    private ChemPonderTags() {}

    /** Every item with a chemistry scene: add new ones here as well as in {@link ChemPonderScenes}. */
    public static final String[] CHEMISTRY_ITEMS = {
        "sulfur_burner", "glass_tank_furnace", "concrete_mixer", "formwork", "molten_salt_thermal_store",
        "chemical_reactor", "compressed_chemical_reactor", "parallel_chemical_reactor", "routed_chemical_reactor",
        "chemical_mechanism", "zeolite_catalyst",
        "electrolyzer", "compressed_electrolyzer", "parallel_electrolyzer", "routed_electrolyzer", "copper_electrode",
        "steam_cracker", "compressed_steam_cracker", "polymerizer", "compressed_polymerizer",
        "air_intake", "gas_compressor", "compressed_gas_compressor", "gas_cylinder", "compressed_gas_cylinder", "horton_sphere",
        "fluid_loading_arm", "rail_tank", "compressed_rail_tank",
        "oxy_hydrogen_burner", "ceramic_nozzle",
        "catalytic_reformer", "compressed_catalytic_reformer",
        "gas_turbine", "compressed_gas_turbine",
        "oxygen_injector", "liquid_sprayer",
        "acid_etcher", "compressed_acid_etcher", "parallel_acid_etcher", "routed_acid_etcher",
        "cryo_quench_chamber", "compressed_cryo_quench_chamber",
        "solvent_extractor", "compressed_solvent_extractor", "parallel_solvent_extractor", "routed_solvent_extractor",
        "discharge_lamp", "greenhouse_diffuser", "cryo_diffuser",
    };

    public static void register(PonderTagRegistrationHelper<ResourceLocation> helper) {
        helper.registerTag(CHEMISTRY)
            .addToIndex()
            .item(SulfurBurners.SULFUR_BURNER_ITEM.get(), true, false)
            .title("Fluid Expansion: Chemistry")
            .description("Furnaces, reactors, crackers, gas storage and burners that turn fluids into plastics, concrete, glass and Ultra heat")
            .register();

        var chemistry = helper.addToTag(CHEMISTRY);
        for (String item : CHEMISTRY_ITEMS)
            chemistry.add(KineticPonder.id(item));
    }
}
