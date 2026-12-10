package com.more_recipes.even_more_recipes.fluids.ponder;

import com.more_recipes.even_more_recipes.kinetic.ponder.KineticPonder;
import com.more_recipes.even_more_recipes.oilworks.sources.OilSources;

import net.createmod.ponder.api.registration.PonderTagRegistrationHelper;
import net.minecraft.resources.ResourceLocation;

/**
 * The "Oil Works" Ponder tag (title and description are read by {@code tools/gen_ponder_lang.py}: plain string
 * literals). Called from {@code KineticPonderTags.register}. Add new items here as well as in {@link OilWorksScenes}'s
 * scene file {@code scenes/OilWorksScenes}.
 */
public final class OilWorksPonderTags {

    public static final ResourceLocation OIL_WORKS = KineticPonder.id("oilworks");

    private OilWorksPonderTags() {}

    public static final String[] ITEMS = {
        "fluid_catalytic_cracker", "compressed_fluid_catalytic_cracker", "parallel_fluid_catalytic_cracker",
        "routed_fluid_catalytic_cracker", "delayed_coker", "compressed_delayed_coker", "vacuum_segment", "vacuum_pump",
        "desalter", "compressed_desalter", "amine_treater", "compressed_amine_treater",
        "gas_wellhead", "tar_sand", "offshore_wellhead", "platform_riser", "platform_deck", "oil_boom", "oil_skimmer",
        "gas_detector", "pig_launcher", "pipeline_pig",
    };

    public static void register(PonderTagRegistrationHelper<ResourceLocation> helper) {
        helper.registerTag(OIL_WORKS)
            .addToIndex()
            .item(OilSources.GAS_WELLHEAD.item().get(), true, false)
            .title("Oil Works")
            .description("Process units, gas and offshore wells, vacuum distillation and the safety gear of the oil industry")
            .register();

        var tag = helper.addToTag(OIL_WORKS);
        for (String item : ITEMS)
            tag.add(KineticPonder.id(item));
    }
}
