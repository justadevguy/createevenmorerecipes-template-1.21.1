package com.more_recipes.even_more_recipes.foundry.ponder;

import com.more_recipes.even_more_recipes.foundry.blast_furnace.BlastFurnaces;
import com.more_recipes.even_more_recipes.kinetic.ponder.KineticPonder;
import com.simibubi.create.infrastructure.ponder.AllCreatePonderTags;

import net.createmod.ponder.api.registration.PonderTagRegistrationHelper;
import net.minecraft.resources.ResourceLocation;

/**
 * The "Foundry" Ponder tag (its title and description are read by {@code tools/gen_ponder_lang.py}, so keep them as
 * plain string literals). Called from {@code KineticPonderTags.register}: the mod has one Ponder plugin.
 * <p>
 * The tag screen only shows items that have a scene, so listing an id before its scene is written is harmless.
 */
public final class FoundryPonderTags {

    public static final ResourceLocation FOUNDRY = KineticPonder.id("foundry");

    private FoundryPonderTags() {}

    /** Every item with a Foundry scene: add new ones here as well as in {@link FoundryPonderScenes}. */
    public static final String[] FOUNDRY_ITEMS = {
        "blast_furnace_controller", "compressed_blast_furnace_controller", "blast_furnace_tuyere", "blast_furnace_tap",
        "firebricks", "compressed_firebricks", "slag_wool", "cast_iron_ingot",
        "hot_blast_stove", "coke_firebox",
        "bessemer_converter", "refractory_lining",
        "sand_caster", "casting_sand", "cast_iron_gear",
        "pyrometer",
    };

    public static void register(PonderTagRegistrationHelper<ResourceLocation> helper) {
        helper.registerTag(FOUNDRY)
            .addToIndex()
            .item(BlastFurnaces.CONTROLLER.block().get(), true, false)
            .title("Foundry")
            .description("Firebrick furnaces, hot blast and converters which smelt Cast Iron and blow it into Steel")
            .register();

        var foundry = helper.addToTag(FOUNDRY);
        for (String item : FOUNDRY_ITEMS)
            foundry.add(KineticPonder.id(item));

        helper.addToTag(AllCreatePonderTags.DISPLAY_SOURCES)
            .add(KineticPonder.id("pyrometer"));
    }
}
