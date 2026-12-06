package com.more_recipes.even_more_recipes.fabrication.ponder;

import com.more_recipes.even_more_recipes.fabrication.stamping.StampingPresses;
import com.more_recipes.even_more_recipes.kinetic.ponder.KineticPonder;

import net.createmod.ponder.api.registration.PonderTagRegistrationHelper;
import net.minecraft.resources.ResourceLocation;

/**
 * The "Fabrication" Ponder tag (its title and description are read by {@code tools/gen_ponder_lang.py}, so keep them as
 * plain string literals). Called from {@code KineticPonderTags.register}: the mod has one Ponder plugin.
 * <p>
 * The tag screen only shows items that have a scene, so listing an id before its block exists (or before its scene is
 * written) is harmless.
 */
public final class FabricationPonderTags {

    public static final ResourceLocation FABRICATION = KineticPonder.id("fabrication");

    private FabricationPonderTags() {}

    /** Every item with a Fabrication scene: add new ones here as well as in {@link FabricationPonderScenes}. */
    public static final String[] FABRICATION_ITEMS = {
        "stamping_press", "parallel_stamping_press", "routed_stamping_press",
        "plate_die", "frame_die", "shell_die", "rail_die",
        "extruder",
        "gear_hobber", "iron_hob", "bronze_hob", "steel_hob", "blazesteel_hob",
        "die_caster", "sand_caster",
        // add: any Compressed Parallel Stamping Press id, once that block exists
    };

    public static void register(PonderTagRegistrationHelper<ResourceLocation> helper) {
        helper.registerTag(FABRICATION)
            .addToIndex()
            .item(StampingPresses.STAMPING_PRESS.get(), true, false)
            .title("Fabrication")
            .description("Machines which stamp, extrude, hob and cast metal into boilerplate parts at better yields than crafting")
            .register();

        var fabrication = helper.addToTag(FABRICATION);
        for (String item : FABRICATION_ITEMS)
            fabrication.add(KineticPonder.id(item));
    }
}
