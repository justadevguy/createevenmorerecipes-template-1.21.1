package com.more_recipes.even_more_recipes.fluids2.ponder;

import static com.more_recipes.even_more_recipes.kinetic.ponder.KineticPonder.id;

import com.more_recipes.even_more_recipes.fluids2.ponder.scenes.AgroScenes;

import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.minecraft.resources.ResourceLocation;

/**
 * Registers the Fluid Expansion II Agrochemistry and Biorefinery scenes on the registry ids of the items they explain.
 * Called from {@code KineticPonderScenes.register} (checklist in that class's javadoc): structures are written by
 * {@code tools/ponder/fluids2_agro.py} (files {@code ponder/fluids2/<name>.nbt}), text is read by
 * {@code tools/gen_ponder_lang.py} from {@code fluids2/ponder}. Scene ids are prefixed {@code fluids2/}.
 */
public final class AgroPonderScenes {

    private AgroPonderScenes() {}

    public static void register(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        ResourceLocation tag = AgroPonderTags.AGRO;
        helper.forComponents(id("septic_inlet"), id("sewage_digester"), id("compressed_sewage_digester"),
                id("parallel_sewage_digester"), id("routed_sewage_digester"), id("fertigation_manifold"))
            .addStoryBoard("fluids2/sewage_biogas", AgroScenes::sewageBiogas, tag);
        helper.forComponents(id("algae_bioreactor"), id("compressed_algae_bioreactor"), id("reverse_osmosis_unit"),
                id("compressed_reverse_osmosis_unit"), id("hydrolyzer"))
            .addStoryBoard("fluids2/algae_bioreactor", AgroScenes::algaeBioreactor, tag);
    }
}
