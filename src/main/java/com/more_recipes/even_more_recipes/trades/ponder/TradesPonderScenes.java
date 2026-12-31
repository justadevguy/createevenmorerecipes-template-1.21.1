package com.more_recipes.even_more_recipes.trades.ponder;

import static com.more_recipes.even_more_recipes.kinetic.ponder.KineticPonder.id;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.trades.ponder.scenes.TradesScenes;

import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.minecraft.resources.ResourceLocation;

/**
 * Registers the Trades scenes. Called from {@code KineticPonderScenes.register}: structures are written by
 * {@code tools/ponder/trades.py} ({@code ponder/trades/<name>.nbt}), text is read by {@code tools/gen_ponder_lang.py} from
 * {@code trades/ponder}. Scene ids are prefixed {@code trades/}.
 */
public final class TradesPonderScenes {

    private TradesPonderScenes() {}

    /** Benches with the generic powered-bench scene (the Sand Filter Bed, Roll Punch and Locksmith's Bench have their own). */
    private static final String[] BENCHES = {
        "wool_carder", "fulling_mill", "knitting_frame", "dye_trough", "sailmakers_bench", "net_maker", "saddlers_bench",
        "hide_scraper", "basket_weavers_bench", "brush_maker", "wheelwrights_bench", "lampwrights_bench", "potters_wheel",
        "glaze_mill", "brick_press", "cob_mixer", "mosaic_tile_cutter", "stone_carver", "bone_mill", "horners_bench",
        "thresher", "chaff_cutter", "hay_baler", "bronze_rendering_vat", "cane_crusher", "silage_clamp", "sap_boiler",
        "dovecote", "flour_bolter", "fish_weir", "candle_dipper", "wax_press", "tincture_press", "toolwrights_bench",
        "scribes_desk", "watchmakers_bench", "boatwrights_bench", "lens_grinder", "luthiers_bench", "bookbinders_bench",
        "bell_foundry", "stamp_mill", "riveting_bench", "spinning_jenny", "jacquard_loom", "mortar_mixer", "icehouse",
    };

    /** Their tier twins (see {@code TradeTiers}). */
    private static final String[] TWINS = {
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
        "supercompressed_wax_press", "compressed_candle_dipper", "supercompressed_candle_dipper",
    };

    private static List<ResourceLocation> plain(String... ids) {
        List<ResourceLocation> list = new ArrayList<>();
        for (String name : ids)
            list.add(id(name));
        return list;
    }

    public static void register(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        ResourceLocation tag = TradesPonderTags.TRADES;

        List<ResourceLocation> benches = plain(BENCHES);
        benches.addAll(plain(TWINS));
        helper.forComponents(benches)
            .addStoryBoard("trades/powered_bench", TradesScenes::poweredBench, tag);

        helper.forComponents(plain(
            "minecart_station"))
            .addStoryBoard("trades/minecart_station", TradesScenes::minecartStation, tag);

        helper.forComponents(plain(
            "archimedes_screw"))
            .addStoryBoard("trades/archimedes_screw", TradesScenes::archimedesScrew, tag);

        helper.forComponents(plain(
            "water_clock"))
            .addStoryBoard("trades/water_clock", TradesScenes::waterClock, tag);

        helper.forComponents(plain(
            "portcullis_winch", "portcullis_grille"))
            .addStoryBoard("trades/portcullis_winch", TradesScenes::portcullisWinch, tag);

        helper.forComponents(plain(
            "sand_filter_bed"))
            .addStoryBoard("trades/sand_filter", TradesScenes::sandFilter, tag);

        helper.forComponents(plain(
            "heliograph", "brass_mirror"))
            .addStoryBoard("trades/heliograph", TradesScenes::heliograph, tag);

        helper.forComponents(plain(
            "barrel_organ", "roll_punch", "blank_music_roll", "music_roll_march", "music_roll_waltz", "music_roll_lullaby",
            "music_roll_hymn", "music_roll_jig", "music_roll_ballad"))
            .addStoryBoard("trades/barrel_organ", TradesScenes::barrelOrgan, tag);

        helper.forComponents(plain(
            "locksmiths_bench", "brass_key", "padlock", "locked_gate"))
            .addStoryBoard("trades/locksmith", TradesScenes::locksmith, tag);

        helper.forComponents(plain(
            "tree_feller"))
            .addStoryBoard("trades/tree_feller", TradesScenes::treeFeller, tag);

        helper.forComponents(plain(
            "carillon"))
            .addStoryBoard("trades/carillon", TradesScenes::carillon, tag);

        helper.forComponents(plain(
            "tally_counter"))
            .addStoryBoard("trades/tally_counter", TradesScenes::tallyCounter, tag);

        helper.forComponents(plain(
            "telescope"))
            .addStoryBoard("trades/telescope", TradesScenes::telescope, tag);

        helper.forComponents(plain(
            "clockwork_timer"))
            .addStoryBoard("trades/clockwork_timer", TradesScenes::clockworkTimer, tag);
    }
}
