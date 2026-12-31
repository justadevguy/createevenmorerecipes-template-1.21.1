package com.more_recipes.even_more_recipes.fluids4.ponder;

import com.more_recipes.even_more_recipes.industry3.frame.FrameMachine;
import com.more_recipes.even_more_recipes.kinetic.ponder.KineticPonder;
import com.more_recipes.even_more_recipes.multiblocks.MultiblockDef;

import net.createmod.ponder.api.registration.PonderTagRegistrationHelper;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;

/**
 * The "Fluid Expansion IV" Ponder tag (its title and description are read by {@code tools/gen_ponder_lang.py}, so keep them as plain
 * string literals). Called from {@code KineticPonderTags.register}: the mod has one Ponder plugin.
 * <p>
 * The tag screen only shows items that have a scene: the gas beds have their own, the frame machine and Grand Multiblock controllers
 * are covered by the shared Industry III and Grand Multiblock scenes.
 */
public final class Fluids4PonderTags {

    public static final ResourceLocation FLUIDS4 = KineticPonder.id("fluids4");

    private Fluids4PonderTags() {}

    /** Gas beds (own scene) and the update's frame machines and Grand Multiblocks (shared scenes). */
    private static final String[] ITEMS = {
        "air_prepurifier", "noble_gas_adsorber", "compressed_air_prepurifier", "compressed_noble_gas_adsorber",
        "supercompressed_air_prepurifier", "supercompressed_noble_gas_adsorber",
    };

    private static final String[] FRAME_MACHINES = {
        "oil_expeller", "transesterifier", "bioplastic_polymerizer", "siemens_reactor", "photoresist_coater", "lithography_cell",
        "doping_chamber", "wet_etch_bench", "glaze_sprayer", "fibre_spinneret", "dye_vat", "composite_press",
    };

    private static final MultiblockDef[] PLANTS = {
        MultiblockDef.AIR_SEPARATION_PLANT, MultiblockDef.BIOREFINERY_COMPLEX, MultiblockDef.SEMICONDUCTOR_FAB, MultiblockDef.FLOAT_GLASS_PLANT,
    };

    public static void register(PonderTagRegistrationHelper<ResourceLocation> helper) {
        helper.registerTag(FLUIDS4)
            .addToIndex()
            .item(BuiltInRegistries.ITEM.get(KineticPonder.id("air_prepurifier")), true, false)
            .title("Fluid Expansion IV")
            .description("Cryogenic air and noble gases, the biorefinery, chip fabrication and glass, ceramics and fibre lines")
            .register();

        var tag = helper.addToTag(FLUIDS4);
        for (String item : ITEMS)
            tag.add(KineticPonder.id(item));
        for (String machine : FRAME_MACHINES)
            tag.add(KineticPonder.id(machine + "_controller"));
        for (MultiblockDef plant : PLANTS)
            tag.add(KineticPonder.id(plant.controllerId()));
    }
}
