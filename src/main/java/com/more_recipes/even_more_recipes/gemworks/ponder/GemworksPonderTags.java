package com.more_recipes.even_more_recipes.gemworks.ponder;

import com.more_recipes.even_more_recipes.kinetic.ponder.KineticPonder;

import net.createmod.ponder.api.registration.PonderTagRegistrationHelper;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;

/**
 * The "Gemworks" Ponder tag (title and description are read by {@code tools/gen_ponder_lang.py}: plain string literals). Called
 * from {@code KineticPonderTags.register}: the mod has one Ponder plugin. The tag screen only shows items that have a scene.
 */
public final class GemworksPonderTags {

    public static final ResourceLocation GEMWORKS = KineticPonder.id("gemworks");

    private GemworksPonderTags() {}

    /** Every item with a Gemworks scene: add new ones here as well as in {@link GemworksPonderScenes}. */
    public static final String[] GEMWORKS_ITEMS = {
        "graphite", "graphite_block", "industrial_diamond_grit", "diamond_sandpaper", "hpht_press",
        "diamond_seed_plate", "cvd_reactor", "lab_rough_diamond", "flawless_lab_rough_diamond",
        "alumina", "ruby_dopant", "sapphire_dopant", "verneuil_furnace", "lab_rough_ruby", "lab_rough_sapphire",
        "lapidary_bench", "diamond_cabochon", "diamond_brilliant", "diamond_flawless_brilliant", "ruby_lamp", "sapphire_glass",
        "ruby_lens_kit", "sapphire_lens_kit", "topaz_lens_kit", "diamond_lens_kit",
        "compressed_hpht_press", "compressed_cvd_reactor", "compressed_verneuil_furnace", "compressed_lapidary_bench",
        "supercompressed_hpht_press", "supercompressed_cvd_reactor", "supercompressed_verneuil_furnace",
        "supercompressed_lapidary_bench",
    };

    public static void register(PonderTagRegistrationHelper<ResourceLocation> helper) {
        helper.registerTag(GEMWORKS)
            .addToIndex()
            .item(BuiltInRegistries.ITEM.get(KineticPonder.id("hpht_press")), true, false)
            .title("Gemworks")
            .description("Lab diamonds from graphite, the HPHT Press and the CVD Reactor, lab rubies and sapphires from the Verneuil Furnace, the Lapidary Bench and its cuts, and the Compressed twins")
            .register();

        var gemworks = helper.addToTag(GEMWORKS);
        for (String item : GEMWORKS_ITEMS)
            gemworks.add(KineticPonder.id(item));
    }
}
