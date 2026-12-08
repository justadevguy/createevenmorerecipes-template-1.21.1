package com.more_recipes.even_more_recipes.quartz.ponder;

import com.more_recipes.even_more_recipes.kinetic.ponder.KineticPonder;
import com.more_recipes.even_more_recipes.quartz.growth.GrowthChambers;

import net.createmod.ponder.api.registration.PonderTagRegistrationHelper;
import net.minecraft.resources.ResourceLocation;

/**
 * The "Quartz" Ponder tag (its title and description are read by {@code tools/gen_ponder_lang.py}, so keep them as
 * plain string literals). Called from {@code KineticPonderTags.register}: the mod has one Ponder plugin.
 * <p>
 * The tag screen only shows items that have a scene, so listing an id before its block exists is harmless.
 */
public final class QuartzPonderTags {

    public static final ResourceLocation QUARTZ = KineticPonder.id("quartz");

    private QuartzPonderTags() {}

    /** Every item with a Quartz scene: add new ones here as well as in the scene holders. */
    public static final String[] QUARTZ_ITEMS = {
        // Growth and heat / light (Q16c)
        "crystal_growth_chamber", "compressed_crystal_growth_chamber", "parallel_crystal_growth_chamber",
        "rose_tuning_crystal", "smoky_tuning_crystal", "frost_tuning_crystal", "verdant_tuning_crystal",
        "onyx_tuning_crystal", "prismatic_tuning_crystal",
        "frost_quartz_block", "verdant_quartz_block",
        "heat_sight_glass", "thermocouple", "photocell", "solar_concentrator", "solar_receiver", "heliostat",
    };

    public static void register(PonderTagRegistrationHelper<ResourceLocation> helper) {
        helper.registerTag(QUARTZ)
            .addToIndex()
            .item(GrowthChambers.CHAMBER.item().get(), true, false)
            .title("Quartz")
            .description("Crystals grown on budding blocks and in Growth Chambers, and the quartz machines that read heat and light")
            .register();

        var quartz = helper.addToTag(QUARTZ);
        for (String item : QUARTZ_ITEMS)
            quartz.add(KineticPonder.id(item));
    }
}
