package com.more_recipes.even_more_recipes.trades.ponder;

import com.more_recipes.even_more_recipes.kinetic.ponder.KineticPonder;

import net.createmod.ponder.api.registration.PonderTagRegistrationHelper;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;

/**
 * The "Trades" Ponder tag (title and description are read by {@code tools/gen_ponder_lang.py}: plain string literals). Called
 * from {@code KineticPonderTags.register}. Every item here has a scene in {@link TradesPonderScenes}: add to both.
 */
public final class TradesPonderTags {

    public static final ResourceLocation TRADES = KineticPonder.id("trades");

    private TradesPonderTags() {}

    public static final String[] TRADES_ITEMS = {
        "wool_carder", "fulling_mill", "knitting_frame", "dye_trough", "sailmakers_bench", "net_maker", "saddlers_bench",
        "hide_scraper", "basket_weavers_bench", "brush_maker", "wheelwrights_bench", "lampwrights_bench", "potters_wheel",
        "glaze_mill", "brick_press", "cob_mixer", "mosaic_tile_cutter", "stone_carver", "bone_mill", "horners_bench",
        "thresher", "chaff_cutter", "hay_baler", "bronze_rendering_vat", "cane_crusher", "silage_clamp", "sap_boiler",
        "dovecote", "flour_bolter", "fish_weir", "candle_dipper", "wax_press", "tincture_press", "toolwrights_bench",
        "scribes_desk", "watchmakers_bench", "boatwrights_bench", "lens_grinder", "luthiers_bench", "bookbinders_bench",
        "bell_foundry", "stamp_mill", "riveting_bench", "spinning_jenny", "jacquard_loom", "mortar_mixer", "icehouse",
        "calloy_wool_carder", "calloy_potters_wheel", "calloy_brick_press", "calloy_thresher", "calloy_hay_baler",
        "calloy_flour_bolter", "compressed_wool_carder", "supercompressed_wool_carder", "compressed_fulling_mill",
        "supercompressed_fulling_mill", "compressed_knitting_frame", "supercompressed_knitting_frame", "compressed_net_maker",
        "supercompressed_net_maker", "compressed_hide_scraper", "supercompressed_hide_scraper",
        "compressed_wheelwrights_bench", "supercompressed_wheelwrights_bench", "compressed_potters_wheel",
        "supercompressed_potters_wheel", "compressed_glaze_mill", "supercompressed_glaze_mill", "compressed_brick_press",
        "supercompressed_brick_press", "compressed_cob_mixer", "supercompressed_cob_mixer", "compressed_stone_carver",
        "supercompressed_stone_carver", "compressed_bone_mill", "supercompressed_bone_mill", "compressed_thresher",
        "supercompressed_thresher", "compressed_chaff_cutter", "supercompressed_chaff_cutter", "compressed_hay_baler",
        "supercompressed_hay_baler", "compressed_cane_crusher", "supercompressed_cane_crusher", "compressed_flour_bolter",
        "supercompressed_flour_bolter", "compressed_sap_boiler", "supercompressed_sap_boiler", "compressed_wax_press",
        "supercompressed_wax_press", "compressed_candle_dipper", "supercompressed_candle_dipper", "minecart_station",
        "archimedes_screw", "water_clock", "portcullis_winch", "portcullis_grille", "sand_filter_bed", "heliograph",
        "brass_mirror", "barrel_organ", "roll_punch", "blank_music_roll", "music_roll_march", "music_roll_waltz",
        "music_roll_lullaby", "music_roll_hymn", "music_roll_jig", "music_roll_ballad", "locksmiths_bench", "brass_key",
        "padlock", "locked_gate", "tree_feller", "carillon", "tally_counter", "telescope", "clockwork_timer",
    };

    public static void register(PonderTagRegistrationHelper<ResourceLocation> helper) {
        helper.registerTag(TRADES)
            .addToIndex()
            .item(BuiltInRegistries.ITEM.get(KineticPonder.id("thresher")), true, false)
            .title("Trades Workshop")
            .description("The powered trade benches and their tier twins, and the Trades machines: minecart loading, water lifting and clocks, gates, locks, signals and music")
            .register();

        var trades = helper.addToTag(TRADES);
        for (String item : TRADES_ITEMS)
            trades.add(KineticPonder.id(item));
    }
}
