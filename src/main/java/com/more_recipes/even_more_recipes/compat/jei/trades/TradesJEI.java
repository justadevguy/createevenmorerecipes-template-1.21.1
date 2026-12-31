package com.more_recipes.even_more_recipes.compat.jei.trades;

import java.util.List;

import com.more_recipes.even_more_recipes.compat.jei.frontier2.GridCategory;
import com.more_recipes.even_more_recipes.trades.bronze.Bronzeworks;
import com.more_recipes.even_more_recipes.trades.late.Latecraft;
import com.more_recipes.even_more_recipes.trades.clay.Claycraft;
import com.more_recipes.even_more_recipes.trades.crafts.Handicrafts;
import com.more_recipes.even_more_recipes.trades.farm.Farmcraft;
import com.more_recipes.even_more_recipes.trades.fine.Finecraft;
import com.more_recipes.even_more_recipes.trades.fibre.Fibrecraft;
import com.more_recipes.even_more_recipes.trades.forage.Foragecraft;
import com.more_recipes.even_more_recipes.trades.leather.Leathercraft;
import com.more_recipes.even_more_recipes.trades.tiers.TradeTiers;
import com.more_recipes.even_more_recipes.trades.water.Waterworks;
import com.more_recipes.even_more_recipes.compressed_kinetics.CompressionTier;
import com.simibubi.create.compat.jei.category.CreateRecipeCategory;

import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;

/**
 * JEI of the Trades update: one generic grid category per machine ({@link GridCategory}, title key
 * {@code createevenmorerecipes.recipe.<name>}) and the info pages ({@code createevenmorerecipes.info.trades.<id>}). Hooked from
 * {@code FrontierJEI}; every chat adds one block per method.
 */
public final class TradesJEI {

    private static final String KEY = "createevenmorerecipes.info.trades.";

    private TradesJEI() {}

    public static void addCategories(List<CreateRecipeCategory<?>> categories) {
        // chat 1: fibre
        categories.add(GridCategory.create(Fibrecraft.Carding.class, Fibrecraft.CARDING, Fibrecraft.WOOL_CARDER.block()::get, "carding"));
        categories.add(GridCategory.create(Fibrecraft.Fulling.class, Fibrecraft.FULLING, Fibrecraft.FULLING_MILL.block()::get, "fulling"));
        categories.add(GridCategory.create(Fibrecraft.Knitting.class, Fibrecraft.KNITTING, Fibrecraft.KNITTING_FRAME.block()::get, "knitting"));
        categories.add(GridCategory.create(Fibrecraft.Dyeing.class, Fibrecraft.DYEING, Fibrecraft.DYE_TROUGH.block()::get, "dyeing"));
        categories.add(GridCategory.create(Fibrecraft.Sailmaking.class, Fibrecraft.SAILMAKING, Fibrecraft.SAILMAKERS_BENCH.block()::get, "sailmaking"));
        categories.add(GridCategory.create(Fibrecraft.NetMaking.class, Fibrecraft.NET_MAKING, Fibrecraft.NET_MAKER.block()::get, "net_making"));
        // chat 2: leather and woodcraft
        categories.add(GridCategory.create(Leathercraft.Saddlery.class, Leathercraft.SADDLERY, Leathercraft.SADDLERS_BENCH.block()::get, "saddlery"));
        categories.add(GridCategory.create(Leathercraft.Fleshing.class, Leathercraft.FLESHING, Leathercraft.HIDE_SCRAPER.block()::get, "fleshing"));
        categories.add(GridCategory.create(Leathercraft.BasketWeaving.class, Leathercraft.BASKET_WEAVING, Leathercraft.BASKET_WEAVERS_BENCH.block()::get, "basket_weaving"));
        categories.add(GridCategory.create(Leathercraft.BrushMaking.class, Leathercraft.BRUSH_MAKING, Leathercraft.BRUSH_MAKER.block()::get, "brush_making"));
        categories.add(GridCategory.create(Leathercraft.Wheelwrighting.class, Leathercraft.WHEELWRIGHTING, Leathercraft.WHEELWRIGHTS_BENCH.block()::get, "wheelwrighting"));
        categories.add(GridCategory.create(Leathercraft.Lampwrighting.class, Leathercraft.LAMPWRIGHTING, Leathercraft.LAMPWRIGHTS_BENCH.block()::get, "lampwrighting"));
        // chat 3: clay and stone
        categories.add(GridCategory.create(Claycraft.Potting.class, Claycraft.POTTING, Claycraft.POTTERS_WHEEL.block()::get, "potting"));
        categories.add(GridCategory.create(Claycraft.GlazeMilling.class, Claycraft.GLAZE_MILLING, Claycraft.GLAZE_MILL.block()::get, "glaze_milling"));
        categories.add(GridCategory.create(Claycraft.BrickPressing.class, Claycraft.BRICK_PRESSING, Claycraft.BRICK_PRESS.block()::get, "brick_pressing"));
        categories.add(GridCategory.create(Claycraft.CobMixing.class, Claycraft.COB_MIXING, Claycraft.COB_MIXER.block()::get, "cob_mixing"));
        categories.add(GridCategory.create(Claycraft.MosaicCutting.class, Claycraft.MOSAIC_CUTTING, Claycraft.MOSAIC_TILE_CUTTER.block()::get, "mosaic_cutting"));
        categories.add(GridCategory.create(Claycraft.StoneCarving.class, Claycraft.STONE_CARVING, Claycraft.STONE_CARVER.block()::get, "stone_carving"));
        // chat 4: bone and farm
        categories.add(GridCategory.create(Farmcraft.BoneMilling.class, Farmcraft.BONE_MILLING, Farmcraft.BONE_MILL.block()::get, "bone_milling"));
        categories.add(GridCategory.create(Farmcraft.HornWorking.class, Farmcraft.HORN_WORKING, Farmcraft.HORNERS_BENCH.block()::get, "horn_working"));
        categories.add(GridCategory.create(Farmcraft.Threshing.class, Farmcraft.THRESHING, Farmcraft.THRESHER.block()::get, "threshing"));
        categories.add(GridCategory.create(Farmcraft.ChaffCutting.class, Farmcraft.CHAFF_CUTTING, Farmcraft.CHAFF_CUTTER.block()::get, "chaff_cutting"));
        categories.add(GridCategory.create(Farmcraft.HayBaling.class, Farmcraft.HAY_BALING, Farmcraft.HAY_BALER.block()::get, "hay_baling"));
        categories.add(GridCategory.create(Farmcraft.BronzeRendering.class, Farmcraft.BRONZE_RENDERING, Farmcraft.BRONZE_RENDERING_VAT.block()::get, "bronze_rendering"));
        // chat 5: food, forest and fowl
        categories.add(GridCategory.create(Foragecraft.CaneCrushing.class, Foragecraft.CANE_CRUSHING, Foragecraft.CANE_CRUSHER.block()::get, "cane_crushing"));
        categories.add(GridCategory.create(Foragecraft.Ensiling.class, Foragecraft.ENSILING, Foragecraft.SILAGE_CLAMP.block()::get, "ensiling"));
        categories.add(GridCategory.create(Foragecraft.SapBoiling.class, Foragecraft.SAP_BOILING, Foragecraft.SAP_BOILER.block()::get, "sap_boiling"));
        categories.add(GridCategory.create(Foragecraft.PigeonKeeping.class, Foragecraft.PIGEON_KEEPING, Foragecraft.DOVECOTE.block()::get, "pigeon_keeping"));
        categories.add(GridCategory.create(Foragecraft.Bolting.class, Foragecraft.BOLTING, Foragecraft.FLOUR_BOLTER.block()::get, "bolting"));
        categories.add(GridCategory.create(Foragecraft.Weiring.class, Foragecraft.WEIRING, Foragecraft.FISH_WEIR.block()::get, "weiring"));
        // chat 6: crafts
        categories.add(GridCategory.create(Handicrafts.CandleDipping.class, Handicrafts.CANDLE_DIPPING, Handicrafts.CANDLE_DIPPER.block()::get, "candle_dipping"));
        categories.add(GridCategory.create(Handicrafts.WaxPressing.class, Handicrafts.WAX_PRESSING, Handicrafts.WAX_PRESS.block()::get, "wax_pressing"));
        categories.add(GridCategory.create(Handicrafts.TincturePressing.class, Handicrafts.TINCTURE_PRESSING, Handicrafts.TINCTURE_PRESS.block()::get, "tincture_pressing"));
        categories.add(GridCategory.create(Handicrafts.Toolwrighting.class, Handicrafts.TOOLWRIGHTING, Handicrafts.TOOLWRIGHTS_BENCH.block()::get, "toolwrighting"));
        categories.add(GridCategory.create(Handicrafts.Scribing.class, Handicrafts.SCRIBING, Handicrafts.SCRIBES_DESK.block()::get, "scribing"));
        categories.add(GridCategory.create(Handicrafts.Watchmaking.class, Handicrafts.WATCHMAKING, Handicrafts.WATCHMAKERS_BENCH.block()::get, "watchmaking"));
        // chat 7: water and rails
        categories.add(GridCategory.create(Waterworks.Filtering.class, Waterworks.FILTERING, Waterworks.SAND_FILTER_BED.block()::get, "filtering"));
        categories.add(GridCategory.create(Waterworks.Boatbuilding.class, Waterworks.BOATBUILDING, Waterworks.BOATWRIGHTS_BENCH.block()::get, "boatbuilding"));
        // chat 8: precision and music
        categories.add(GridCategory.create(Finecraft.LensGrinding.class, Finecraft.LENS_GRINDING, Finecraft.LENS_GRINDER.block()::get, "lens_grinding"));
        categories.add(GridCategory.create(Finecraft.RollPunching.class, Finecraft.ROLL_PUNCHING, Finecraft.ROLL_PUNCH.block()::get, "roll_punching"));
        categories.add(GridCategory.create(Finecraft.Locksmithing.class, Finecraft.LOCKSMITHING, Finecraft.LOCKSMITHS_BENCH.block()::get, "locksmithing"));
        categories.add(GridCategory.create(Finecraft.Luthery.class, Finecraft.LUTHERY, Finecraft.LUTHIERS_BENCH.block()::get, "luthery"));
        categories.add(GridCategory.create(Finecraft.Bookbinding.class, Finecraft.BOOKBINDING, Finecraft.BOOKBINDERS_BENCH.block()::get, "bookbinding"));
        // chat 9: bronze works
        categories.add(GridCategory.create(Bronzeworks.BellFounding.class, Bronzeworks.BELL_FOUNDING, Bronzeworks.BELL_FOUNDRY.block()::get, "bell_founding"));
        categories.add(GridCategory.create(Bronzeworks.StampMilling.class, Bronzeworks.STAMP_MILLING, Bronzeworks.STAMP_MILL.block()::get, "stamp_milling"));
        categories.add(GridCategory.create(Bronzeworks.Riveting.class, Bronzeworks.RIVETING, Bronzeworks.RIVETING_BENCH.block()::get, "bronze_riveting"));
        categories.add(GridCategory.create(Bronzeworks.JennySpinning.class, Bronzeworks.JENNY_SPINNING, Bronzeworks.SPINNING_JENNY.block()::get, "jenny_spinning"));
        // chat 10: late set
        categories.add(GridCategory.create(Latecraft.JacquardWeaving.class, Latecraft.JACQUARD_WEAVING, Latecraft.JACQUARD_LOOM.block()::get, "jacquard_weaving"));
        categories.add(GridCategory.create(Latecraft.MortarMixing.class, Latecraft.MORTAR_MIXING, Latecraft.MORTAR_MIXER.block()::get, "mortar_mixing"));
        categories.add(GridCategory.create(Latecraft.IcePacking.class, Latecraft.ICE_PACKING, Latecraft.ICEHOUSE.block()::get, "ice_packing"));
        // Oil Expansion chat 6
        categories.add(GridCategory.create(com.more_recipes.even_more_recipes.fluids.lube.AsphaltBatching.class, com.more_recipes.even_more_recipes.fluids.lube.LubeWorks.ASPHALT_BATCHING,
            com.more_recipes.even_more_recipes.fluids.lube.LubeWorks.BATCH_PLANT.block()::get, "asphalt_batching"));
        // Oil Expansion chat 7
        categories.add(GridCategory.create(com.more_recipes.even_more_recipes.fluids.rubber.BanburyMixing.class, com.more_recipes.even_more_recipes.fluids.rubber.RubberWorks.BANBURY_MIXING,
            com.more_recipes.even_more_recipes.fluids.rubber.RubberWorks.BANBURY.block()::get, "banbury_mixing"));
        categories.add(GridCategory.create(com.more_recipes.even_more_recipes.fluids.rubber.Calendering.class, com.more_recipes.even_more_recipes.fluids.rubber.RubberWorks.CALENDERING,
            com.more_recipes.even_more_recipes.fluids.rubber.RubberWorks.CALENDER.block()::get, "calendering"));
        categories.add(GridCategory.create(com.more_recipes.even_more_recipes.fluids.rubber.TyrePressing.class, com.more_recipes.even_more_recipes.fluids.rubber.RubberWorks.TYRE_PRESSING,
            com.more_recipes.even_more_recipes.fluids.rubber.RubberWorks.TYRE_PRESS.block()::get, "tyre_pressing"));
        categories.add(GridCategory.create(com.more_recipes.even_more_recipes.fluids.rubber.TyreShredding.class, com.more_recipes.even_more_recipes.fluids.rubber.RubberWorks.TYRE_SHREDDING,
            com.more_recipes.even_more_recipes.fluids.rubber.RubberWorks.SHREDDER.block()::get, "tyre_shredding"));
        // Oil Expansion chat 8
        categories.add(GridCategory.create(com.more_recipes.even_more_recipes.fluids.plastics.BlowMoulding.class, com.more_recipes.even_more_recipes.fluids.plastics.PlasticWorks.BLOW_MOULDING,
            com.more_recipes.even_more_recipes.fluids.plastics.PlasticWorks.BLOW_MOULDER.block()::get, "blow_moulding"));
        categories.add(GridCategory.create(com.more_recipes.even_more_recipes.fluids.plastics.FilmBlowing.class, com.more_recipes.even_more_recipes.fluids.plastics.PlasticWorks.FILM_BLOWING,
            com.more_recipes.even_more_recipes.fluids.plastics.PlasticWorks.FILM_BLOWER.block()::get, "film_blowing"));
        categories.add(GridCategory.create(com.more_recipes.even_more_recipes.fluids.plastics.Thermoforming.class, com.more_recipes.even_more_recipes.fluids.plastics.PlasticWorks.THERMOFORMING,
            com.more_recipes.even_more_recipes.fluids.plastics.PlasticWorks.THERMOFORMER.block()::get, "thermoforming"));
        categories.add(GridCategory.create(com.more_recipes.even_more_recipes.fluids.plastics.PlasticsRecycling.class, com.more_recipes.even_more_recipes.fluids.plastics.PlasticWorks.RECYCLING,
            com.more_recipes.even_more_recipes.fluids.plastics.PlasticWorks.RECYCLER.block()::get, "plastics_recycling"));
    }

    public static void registerRecipes(IRecipeRegistration registration) {
        // chat 1: fibre
        info(registration, Fibrecraft.WOOL_CARDER.stack(), "wool_carder");
        info(registration, Fibrecraft.FULLING_MILL.stack(), "fulling_mill");
        info(registration, Fibrecraft.KNITTING_FRAME.stack(), "knitting_frame");
        info(registration, Fibrecraft.DYE_TROUGH.stack(), "dye_trough");
        info(registration, Fibrecraft.SAILMAKERS_BENCH.stack(), "sailmakers_bench");
        info(registration, Fibrecraft.NET_MAKER.stack(), "net_maker");
        info(registration, Fibrecraft.WOOL_ROVING.toStack(), "wool_roving");
        info(registration, Fibrecraft.FELT.toStack(), "felt");
        info(registration, Fibrecraft.FELT_BLOCKS.get(DyeColor.WHITE).get().asItem().getDefaultInstance(), "felt_blocks");
        for (var knit : List.of(Fibrecraft.KNIT_CAP, Fibrecraft.SCARF, Fibrecraft.KNIT_SOCKS))
            info(registration, knit.toStack(), "knitwear");
        info(registration, Fibrecraft.FISHING_NET.toStack(), "fishing_net");
        info(registration, Fibrecraft.CANVAS_TARP.get().asItem().getDefaultInstance(), "canvas_tarp");
        info(registration, Fibrecraft.CARGO_NET.get().asItem().getDefaultInstance(), "cargo_net");
        info(registration, Fibrecraft.SAFETY_NET.get().asItem().getDefaultInstance(), "safety_net");
        // chat 2: leather and woodcraft
        info(registration, Leathercraft.SADDLERS_BENCH.stack(), "saddlers_bench");
        info(registration, Leathercraft.HIDE_SCRAPER.stack(), "hide_scraper");
        info(registration, Leathercraft.BASKET_WEAVERS_BENCH.stack(), "basket_weavers_bench");
        info(registration, Leathercraft.BRUSH_MAKER.stack(), "brush_maker");
        info(registration, Leathercraft.WHEELWRIGHTS_BENCH.stack(), "wheelwrights_bench");
        info(registration, Leathercraft.LAMPWRIGHTS_BENCH.stack(), "lampwrights_bench");
        info(registration, Leathercraft.SCRAPED_HIDE.toStack(), "scraped_hide");
        info(registration, Leathercraft.FAT_SCRAP.toStack(), "fat_scrap");
        info(registration, Leathercraft.WICKER_STRIP.toStack(), "wicker_strip");
        info(registration, Leathercraft.BRISTLE_TUFT.toStack(), "bristle_tuft");
        info(registration, Leathercraft.WOODEN_WHEEL.toStack(), "wooden_wheel");
        info(registration, Leathercraft.SHOD_WHEEL.toStack(), "shod_wheel");
        info(registration, Leathercraft.PAPER_LANTERN.get().asItem().getDefaultInstance(), "paper_lanterns");
        info(registration, Leathercraft.CANDLE_LANTERN.get().asItem().getDefaultInstance(), "paper_lanterns");
        // chat 3: clay and stone
        info(registration, Claycraft.POTTERS_WHEEL.stack(), "potters_wheel");
        info(registration, Claycraft.GLAZE_MILL.stack(), "glaze_mill");
        info(registration, Claycraft.BRICK_PRESS.stack(), "brick_press");
        info(registration, Claycraft.COB_MIXER.stack(), "cob_mixer");
        info(registration, Claycraft.MOSAIC_TILE_CUTTER.stack(), "mosaic_tile_cutter");
        info(registration, Claycraft.STONE_CARVER.stack(), "stone_carver");
        for (var ware : List.of(Claycraft.UNFIRED_POT, Claycraft.UNFIRED_URN, Claycraft.UNFIRED_JUG))
            info(registration, ware.toStack(), "unfired_ware");
        info(registration, Claycraft.CLAY_SLIP.toStack(), "clay_slip");
        info(registration, Claycraft.GLASS_FRIT.toStack(), "glass_frit");
        for (var glaze : List.of(Claycraft.GLAZE_CELADON, Claycraft.GLAZE_COBALT, Claycraft.GLAZE_ASH))
            info(registration, glaze.toStack(), "special_glazes");
        for (var green : List.of(Claycraft.GREEN_BRICK, Claycraft.GREEN_FIREBRICK, Claycraft.GREEN_ROOF_TILE))
            info(registration, green.toStack(), "green_bricks");
        info(registration, Claycraft.ROOF_TILE.toStack(), "roof_tile");
        info(registration, Claycraft.COB_LUMP.toStack(), "cob_lump");
        for (var tess : List.of(Claycraft.TERRACOTTA_TESSERAE, Claycraft.CERAMIC_TESSERAE, Claycraft.SMALTI))
            info(registration, tess.toStack(), "tesserae");
        info(registration, Claycraft.WARE.get("clay_pot").get().asItem().getDefaultInstance(), "clay_ware");
        info(registration, Claycraft.COB.get().asItem().getDefaultInstance(), "cob_blocks");
        info(registration, Claycraft.WATTLE_AND_DAUB.get().asItem().getDefaultInstance(), "cob_blocks");
        info(registration, Claycraft.HARLEQUIN_MOSAIC.get().asItem().getDefaultInstance(), "mosaics");
        // chat 4: bone and farm
        info(registration, Farmcraft.BONE_MILL.stack(), "bone_mill");
        info(registration, Farmcraft.HORNERS_BENCH.stack(), "horners_bench");
        info(registration, Farmcraft.THRESHER.stack(), "thresher");
        info(registration, Farmcraft.CHAFF_CUTTER.stack(), "chaff_cutter");
        info(registration, Farmcraft.HAY_BALER.stack(), "hay_baler");
        info(registration, Farmcraft.BRONZE_RENDERING_VAT.stack(), "bronze_rendering_vat");
        info(registration, Farmcraft.BONE_CHAR.toStack(), "bone_char");
        info(registration, Farmcraft.BONE_GLUE.toStack(), "bone_glue");
        for (var fitting : List.of(Farmcraft.BONE_BUTTON, Farmcraft.BONE_HOOK, Farmcraft.BONE_COMB))
            info(registration, fitting.toStack(), "bone_fittings");
        info(registration, Farmcraft.STRAW.toStack(), "straw");
        info(registration, Farmcraft.CHAFF.toStack(), "chaff");
        info(registration, Farmcraft.FODDER.toStack(), "fodder");
        info(registration, Farmcraft.STRAW_BALE.get().asItem().getDefaultInstance(), "bales");
        info(registration, Farmcraft.FODDER_BALE.get().asItem().getDefaultInstance(), "bales");
        // chat 5: food, forest and fowl
        info(registration, Foragecraft.CANE_CRUSHER.stack(), "cane_crusher");
        info(registration, Foragecraft.SILAGE_CLAMP.stack(), "silage_clamp");
        info(registration, Foragecraft.SAP_BOILER.stack(), "sap_boiler");
        info(registration, Foragecraft.DOVECOTE.stack(), "dovecote");
        info(registration, Foragecraft.FLOUR_BOLTER.stack(), "flour_bolter");
        info(registration, Foragecraft.FISH_WEIR.stack(), "fish_weir");
        info(registration, Foragecraft.BAGASSE.toStack(), "bagasse");
        info(registration, Foragecraft.MAPLE_SUGAR.toStack(), "maple_sugar");
        info(registration, Foragecraft.SILAGE.toStack(), "silage");
        info(registration, Foragecraft.WHITE_FLOUR.toStack(), "white_flour");
        info(registration, Foragecraft.BRAN.toStack(), "bran");
        info(registration, Foragecraft.PIGEON_DROPPINGS.toStack(), "pigeon_droppings");
        info(registration, Foragecraft.SILAGE_BALE.get().asItem().getDefaultInstance(), "forage_decor");
        info(registration, Foragecraft.BAGASSE_BLOCK.get().asItem().getDefaultInstance(), "forage_decor");
        // chat 6: crafts
        info(registration, Handicrafts.CANDLE_DIPPER.stack(), "candle_dipper");
        info(registration, Handicrafts.WAX_PRESS.stack(), "wax_press");
        info(registration, Handicrafts.TINCTURE_PRESS.stack(), "tincture_press");
        info(registration, Handicrafts.TOOLWRIGHTS_BENCH.stack(), "toolwrights_bench");
        info(registration, Handicrafts.SCRIBES_DESK.stack(), "scribes_desk");
        info(registration, Handicrafts.WATCHMAKERS_BENCH.stack(), "watchmakers_bench");
        info(registration, Handicrafts.BEESWAX.toStack(), "beeswax");
        info(registration, Handicrafts.HERBAL_TINCTURE.toStack(), "herbal_tincture");
        info(registration, Handicrafts.PARCHMENT.toStack(), "parchment");
        info(registration, Handicrafts.QUILL.toStack(), "quill");
        info(registration, Handicrafts.INK_POT.toStack(), "ink_pot");
        info(registration, Handicrafts.SCROLL.toStack(), "scroll");
        info(registration, Handicrafts.WATCH_MOVEMENT.toStack(), "watch_movement");
        info(registration, Handicrafts.POCKET_WATCH.toStack(), "pocket_watch");
        info(registration, Handicrafts.SCYTHE.toStack(), "scythe");
        info(registration, Handicrafts.BILLHOOK.toStack(), "billhook");
        info(registration, Handicrafts.PITCHFORK.toStack(), "pitchfork");
        info(registration, Handicrafts.CLOCKWORK_TIMER.get().asItem().getDefaultInstance(), "clockwork_timer");
        info(registration, Handicrafts.BEESWAX_BLOCK.get().asItem().getDefaultInstance(), "craft_decor");
        info(registration, Handicrafts.HANGING_SCROLL_BLOCK.get().asItem().getDefaultInstance(), "craft_decor");
        info(registration, Handicrafts.TOOL_RACK_BLOCK.get().asItem().getDefaultInstance(), "craft_decor");
        // chat 7: water and rails
        info(registration, Waterworks.SAND_FILTER_BED.stack(), "sand_filter_bed");
        info(registration, Waterworks.BOATWRIGHTS_BENCH.stack(), "boatwrights_bench");
        info(registration, Waterworks.MINECART_STATION.get().asItem().getDefaultInstance(), "minecart_station");
        info(registration, Waterworks.ARCHIMEDES_SCREW.get().asItem().getDefaultInstance(), "archimedes_screw");
        info(registration, Waterworks.WATER_CLOCK.get().asItem().getDefaultInstance(), "water_clock");
        info(registration, Waterworks.PORTCULLIS_WINCH.get().asItem().getDefaultInstance(), "portcullis_winch");
        info(registration, Waterworks.PORTCULLIS_GRILLE.get().asItem().getDefaultInstance(), "portcullis_winch");
        info(registration, Waterworks.SHIP_WHEEL_BLOCK.get().asItem().getDefaultInstance(), "water_decor");
        info(registration, Waterworks.LIFEBUOY_BLOCK.get().asItem().getDefaultInstance(), "water_decor");
        info(registration, Waterworks.SHIP_ANCHOR_BLOCK.get().asItem().getDefaultInstance(), "water_decor");
        // chat 8: precision and music
        info(registration, Finecraft.LENS_GRINDER.stack(), "lens_grinder");
        info(registration, Finecraft.ROLL_PUNCH.stack(), "roll_punch");
        info(registration, Finecraft.LOCKSMITHS_BENCH.stack(), "locksmiths_bench");
        info(registration, Finecraft.LUTHIERS_BENCH.stack(), "luthiers_bench");
        info(registration, Finecraft.BOOKBINDERS_BENCH.stack(), "bookbinders_bench");
        info(registration, Finecraft.BARREL_ORGAN.get().asItem().getDefaultInstance(), "barrel_organ");
        info(registration, Finecraft.HELIOGRAPH.get().asItem().getDefaultInstance(), "heliograph");
        info(registration, Finecraft.LOCKED_GATE.get().asItem().getDefaultInstance(), "locked_gate");
        info(registration, Finecraft.LOUPE.toStack(), "loupe");
        info(registration, Finecraft.BRASS_MIRROR.toStack(), "brass_mirror");
        info(registration, Finecraft.BLANK_MUSIC_ROLL.toStack(), "music_rolls");
        for (var roll : Finecraft.MUSIC_ROLLS)
            info(registration, roll.toStack(), "music_rolls");
        info(registration, Finecraft.BRASS_KEY.toStack(), "brass_key");
        info(registration, Finecraft.PADLOCK.toStack(), "padlock");
        for (var instrument : List.of(Finecraft.PANPIPES, Finecraft.LUTE, Finecraft.HAND_CHIMES))
            info(registration, instrument.toStack(), "instruments");
        info(registration, Finecraft.BOUND_JOURNAL.toStack(), "bound_journal");
        info(registration, Finecraft.ACCOUNT_LEDGER.toStack(), "account_ledger");
        // chat 9: bronze works
        info(registration, Bronzeworks.BELL_FOUNDRY.stack(), "bell_foundry");
        info(registration, Bronzeworks.STAMP_MILL.stack(), "stamp_mill");
        info(registration, Bronzeworks.RIVETING_BENCH.stack(), "riveting_bench");
        info(registration, Bronzeworks.SPINNING_JENNY.stack(), "spinning_jenny");
        info(registration, Bronzeworks.TREE_FELLER.get().asItem().getDefaultInstance(), "tree_feller");
        info(registration, Bronzeworks.HANDBELL.toStack(), "handbell");
        for (var chime : List.of(Bronzeworks.SHIP_BELL_BLOCK, Bronzeworks.CHURCH_BELL_BLOCK, Bronzeworks.GONG_BLOCK))
            info(registration, chime.get().asItem().getDefaultInstance(), "cast_bells");
        for (var plate : List.of(Bronzeworks.RIVETED_PLATE, Bronzeworks.BOILER_PLATE, Bronzeworks.RIVETED_PILLAR))
            info(registration, plate.get().asItem().getDefaultInstance(), "riveted_plates");
        // chat 10: late set
        info(registration, Latecraft.JACQUARD_LOOM.stack(), "jacquard_loom");
        info(registration, Latecraft.MORTAR_MIXER.stack(), "mortar_mixer");
        info(registration, Latecraft.ICEHOUSE.stack(), "icehouse");
        info(registration, Latecraft.CARILLON_BLOCK.get().asItem().getDefaultInstance(), "carillon");
        info(registration, Latecraft.TALLY_COUNTER.get().asItem().getDefaultInstance(), "tally_counter");
        info(registration, Latecraft.TELESCOPE_BLOCK.get().asItem().getDefaultInstance(), "telescope");
        for (var cloth : List.of(Latecraft.DAMASK_CLOTH, Latecraft.BROCADE_CLOTH, Latecraft.TARTAN_CLOTH))
            info(registration, cloth.toStack(), "patterned_cloth");
        info(registration, Latecraft.LIME_MORTAR.toStack(), "lime_mortar");
        for (var rug : List.of(Latecraft.DAMASK_RUG, Latecraft.BROCADE_RUG, Latecraft.TARTAN_RUG))
            info(registration, rug.get().asItem().getDefaultInstance(), "rugs");
        for (var m : List.of(Latecraft.MORTARED_BRICKS, Latecraft.MORTARED_STONE))
            info(registration, m.get().asItem().getDefaultInstance(), "mortared_masonry");
        // chat 11: the tier twins
        for (TradeTiers.Twin twin : TradeTiers.TWINS)
            info(registration, twin.machine().stack(), twin.tier() == CompressionTier.CALLOY ? "tier_calloy" : "tier_compressed");
    }

    /** Chat 11: every tier twin is a catalyst of the plain bench's category ({@code createevenmorerecipes:<category>}). */
    public static void registerCatalysts(IRecipeCatalystRegistration registration) {
        registration.getJeiHelpers()
            .getRecipeType(ResourceLocation.fromNamespaceAndPath("createevenmorerecipes", "asphalt_batching"))
            .ifPresent(type -> registration.addRecipeCatalysts(type,
                com.more_recipes.even_more_recipes.fluids.lube.LubeWorks.COMPRESSED_BATCH_PLANT.block().get()));
        registration.getJeiHelpers()
            .getRecipeType(ResourceLocation.fromNamespaceAndPath("createevenmorerecipes", "banbury_mixing"))
            .ifPresent(type -> registration.addRecipeCatalysts(type,
                com.more_recipes.even_more_recipes.fluids.rubber.RubberWorks.COMPRESSED_BANBURY.block().get()));
        registration.getJeiHelpers()
            .getRecipeType(ResourceLocation.fromNamespaceAndPath("createevenmorerecipes", "calendering"))
            .ifPresent(type -> registration.addRecipeCatalysts(type,
                com.more_recipes.even_more_recipes.fluids.rubber.RubberWorks.COMPRESSED_CALENDER.block().get()));
        registration.getJeiHelpers()
            .getRecipeType(ResourceLocation.fromNamespaceAndPath("createevenmorerecipes", "tyre_pressing"))
            .ifPresent(type -> registration.addRecipeCatalysts(type,
                com.more_recipes.even_more_recipes.fluids.rubber.RubberWorks.COMPRESSED_TYRE_PRESS.block().get()));
        registration.getJeiHelpers()
            .getRecipeType(ResourceLocation.fromNamespaceAndPath("createevenmorerecipes", "tyre_shredding"))
            .ifPresent(type -> registration.addRecipeCatalysts(type,
                com.more_recipes.even_more_recipes.fluids.rubber.RubberWorks.COMPRESSED_SHREDDER.block().get()));
        registration.getJeiHelpers()
            .getRecipeType(ResourceLocation.fromNamespaceAndPath("createevenmorerecipes", "blow_moulding"))
            .ifPresent(type -> registration.addRecipeCatalysts(type,
                com.more_recipes.even_more_recipes.fluids.plastics.PlasticWorks.COMPRESSED_BLOW_MOULDER.block().get()));
        registration.getJeiHelpers()
            .getRecipeType(ResourceLocation.fromNamespaceAndPath("createevenmorerecipes", "film_blowing"))
            .ifPresent(type -> registration.addRecipeCatalysts(type,
                com.more_recipes.even_more_recipes.fluids.plastics.PlasticWorks.COMPRESSED_FILM_BLOWER.block().get()));
        registration.getJeiHelpers()
            .getRecipeType(ResourceLocation.fromNamespaceAndPath("createevenmorerecipes", "thermoforming"))
            .ifPresent(type -> registration.addRecipeCatalysts(type,
                com.more_recipes.even_more_recipes.fluids.plastics.PlasticWorks.COMPRESSED_THERMOFORMER.block().get()));
        registration.getJeiHelpers()
            .getRecipeType(ResourceLocation.fromNamespaceAndPath("createevenmorerecipes", "plastics_recycling"))
            .ifPresent(type -> registration.addRecipeCatalysts(type,
                com.more_recipes.even_more_recipes.fluids.plastics.PlasticWorks.COMPRESSED_RECYCLER.block().get()));
        for (TradeTiers.Twin twin : TradeTiers.TWINS)
            registration.getJeiHelpers()
                .getRecipeType(ResourceLocation.fromNamespaceAndPath("createevenmorerecipes", twin.category()))
                .ifPresent(type -> registration.addRecipeCatalysts(type, twin.machine().block().get()));
    }

    private static void info(IRecipeRegistration registration, ItemStack stack, String page) {
        registration.addItemStackInfo(stack, Component.translatable(KEY + page));
    }
}
