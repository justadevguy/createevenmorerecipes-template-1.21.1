package com.more_recipes.even_more_recipes.fluids2.ponder;

import static com.more_recipes.even_more_recipes.kinetic.ponder.KineticPonder.id;

import com.more_recipes.even_more_recipes.fluids2.ponder.scenes.ChemistryScenes;

import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.minecraft.resources.ResourceLocation;

/**
 * Registers the Fluid Expansion II chemistry and hydraulics scenes on the registry ids of the items they explain.
 * Called from {@code KineticPonderScenes.register} (checklist in that class's javadoc): structures are written by
 * {@code tools/ponder/fluids2_chemistry.py}, text is read by {@code tools/gen_ponder_lang.py} from
 * {@code fluids2/ponder}. Scene ids are prefixed {@code fluids2/}.
 */
public final class ChemistryPonderScenes {

    private ChemistryPonderScenes() {}

    public static void register(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        ResourceLocation chemistry = ChemistryPonderTags.CHEMISTRY;
        helper.forComponents(id("nitrator"), id("cold_plate"))
            .addStoryBoard("fluids2/nitrator_cold", ChemistryScenes::nitratorCold, chemistry);
        helper.forComponents(id("soul_still"), id("compressed_soul_still"), id("mending_bath"))
            .addStoryBoard("fluids2/soul_mending", ChemistryScenes::soulMending, chemistry);
        helper.forComponents(id("pharmacy_reactor"), id("compressed_pharmacy_reactor"), id("parallel_pharmacy_reactor"),
            id("routed_pharmacy_reactor"), id("bandage"), id("antidote_vial"), id("stim_shot"), id("tonic_flask"),
            id("medkit"))
            .addStoryBoard("fluids2/pharmacy", ChemistryScenes::pharmacy, chemistry);
        helper.forComponents(id("glass_tube"), id("neon_tube_white"), id("neon_tube_krypton"), id("neon_tube_xenon"),
            id("cryo_dewar"), id("compressed_cryo_dewar"))
            .addStoryBoard("fluids2/noble_neon", ChemistryScenes::nobleNeon, chemistry);
        helper.forComponents(id("hydraulic_line"), id("steel_hydraulic_line"), id("hydraulic_power_unit"),
            id("steel_hydraulic_power_unit"), id("hydraulic_motor"), id("steel_hydraulic_motor"),
            id("hydraulic_accumulator"), id("hydrostatic_press"), id("compressed_hydrostatic_press"))
            .addStoryBoard("fluids2/hydraulic_line", ChemistryScenes::hydraulicLine, ChemistryPonderTags.HYDRAULICS);
    }
}
