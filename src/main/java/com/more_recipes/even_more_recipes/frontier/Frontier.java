package com.more_recipes.even_more_recipes.frontier;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.frontier.weathering.Weathering;

import com.more_recipes.even_more_recipes.frontier.kiln.PotteryKilns;

import com.more_recipes.even_more_recipes.frontier.still.PotStills;

import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/**
 * The Frontier update: the pre-Bronze tiers (Andesite, Copper, Zinc / Galvanized Iron, Brass) between the Workshop
 * machines and the Thermal gate. See {@code guide/systems/frontier.md}.
 *
 * Every stage has its own sub-package and sub-holder, hooked in with ONE line per method below, in its own commented
 * block, so parallel branches only add lines. A stage never reads another stage's Java fields: it refers to the other
 * stage's blocks, items and fluids by id or tag (see the guide's "Fixed ids" section). FR12 (the Galvanized fluid
 * tier) lives in {@code tiered_fluids/} and has no hooks here.
 */
public final class Frontier {

    private Frontier() {}

    /** Called from the mod constructor: loading the holders adds their fluids, blocks, items and block entities. */
    public static void init() {
        FrontierFluids.init();
        // FR1 Materials
        com.more_recipes.even_more_recipes.frontier.materials.FrontierMaterials.init();
        // FR2 Jaw Crusher
        com.more_recipes.even_more_recipes.frontier.jaw_crusher.JawCrushers.init();
        // FR3 Debarker, Tanning Vat
        com.more_recipes.even_more_recipes.frontier.tanning.Tanning.init();
        // FR4 Pottery Kiln
        PotteryKilns.init();
        // FR5 Horse Gin
        com.more_recipes.even_more_recipes.frontier.horse_gin.HorseGins.init();
        // FR6 Copper Kettle
        com.more_recipes.even_more_recipes.frontier.kettle.CopperKettles.init();
        // FR7 Pot Still
        PotStills.init();
        // FR8 Bulk Weathering
        // FR9 Irrigation Sprinkler
        com.more_recipes.even_more_recipes.frontier.sprinkler.Sprinklers.init();
        // FR10 Galvanizing Vat
        com.more_recipes.even_more_recipes.frontier.galvanizing.GalvanizingVats.init();
        // FR11 Galvanized Casing and Decor
        com.more_recipes.even_more_recipes.frontier.galvanized.GalvanizedDecor.init();
        // FR13 Brass Crafting Bench
        com.more_recipes.even_more_recipes.frontier.bench.CraftingBenches.init();
        // FR14 Glassworks
        com.more_recipes.even_more_recipes.frontier.glassworks.Glassworks.init();
        // FR15 Brass Lathe
        com.more_recipes.even_more_recipes.frontier.lathe.Lathes.init();
        // FR16 Storm Collector
        com.more_recipes.even_more_recipes.frontier.storm.StormCollectors.init();
        // FR17 Catwalks
        com.more_recipes.even_more_recipes.frontier.catwalk.Catwalks.init();
        // FR18 Andesite Alloy Decor
        com.more_recipes.even_more_recipes.frontier.andesite_decor.AndesiteDecor.init();
        // FR19 Copper Tools
        com.more_recipes.even_more_recipes.frontier.copper_tools.CopperTools.init();
        // FR20 Galvanized Item Vacuum
        // FR21 Ponder and Advancements
        // FR22 Calloy Materials
        com.more_recipes.even_more_recipes.frontier.calloy.CalloyMaterials.init();
        // FR23 Alloy Crucible
        com.more_recipes.even_more_recipes.frontier.crucible.AlloyCrucibles.init();
        // FR25 Calloy Machines
        com.more_recipes.even_more_recipes.frontier.calloy_machines.CalloyMachines.init();
        // FR26 Calloy Tools & Armor
        com.more_recipes.even_more_recipes.frontier.calloy_tools.CalloyTools.init();
        // FR27 Calloy Decor
        com.more_recipes.even_more_recipes.frontier.calloy_decor.CalloyDecor.init();
        // Frontier + Workshop expansion (frontier2/)
        com.more_recipes.even_more_recipes.frontier2.Frontier2.init();
        // Trades update (trades/)
        com.more_recipes.even_more_recipes.trades.Trades.init();
        // Pyro (pyro/)
        com.more_recipes.even_more_recipes.pyro.Pyro.init();
    }

    /** Called from the mod constructor: our own registers (recipe types and serializers, Display Sources, ...). */
    public static void register(IEventBus modEventBus) {
        FrontierAdvancements.register(modEventBus);
        // FR1 Materials
        // FR2 Jaw Crusher
        // FR3 Debarker, Tanning Vat
        // FR4 Pottery Kiln
        PotteryKilns.register(modEventBus);
        // FR5 Horse Gin
        // FR6 Copper Kettle
        // FR7 Pot Still
        PotStills.register(modEventBus);
        // FR8 Bulk Weathering
        Weathering.register(modEventBus);
        // FR9 Irrigation Sprinkler
        // FR10 Galvanizing Vat
        com.more_recipes.even_more_recipes.frontier.galvanizing.GalvanizingVats.register(modEventBus);
        // FR11 Galvanized Casing and Decor
        // FR13 Brass Crafting Bench
        com.more_recipes.even_more_recipes.frontier.bench.CraftingBenches.register(modEventBus);
        // FR14 Glassworks
        com.more_recipes.even_more_recipes.frontier.glassworks.Glassworks.register(modEventBus);
        // FR15 Brass Lathe
        // FR16 Storm Collector
        com.more_recipes.even_more_recipes.frontier.storm.StormCollectors.register(modEventBus);
        // FR17 Catwalks
        // FR18 Andesite Alloy Decor
        // FR19 Copper Tools
        com.more_recipes.even_more_recipes.frontier.copper_tools.CopperTools.register(modEventBus);
        // FR20 Galvanized Item Vacuum
        // FR21 Ponder and Advancements
        // FR23 Alloy Crucible
        com.more_recipes.even_more_recipes.frontier.crucible.AlloyCrucibles.register(modEventBus);
        // FR26 Calloy Tools & Armor
        com.more_recipes.even_more_recipes.frontier.calloy_tools.CalloyTools.register(modEventBus);
        // Frontier + Workshop expansion (frontier2/)
        com.more_recipes.even_more_recipes.frontier2.Frontier2.register(modEventBus);
        // Pyro (pyro/)
        com.more_recipes.even_more_recipes.pyro.Pyro.register(modEventBus);
    }

    /** Common setup, inside {@code enqueueWork}: stress values, fuels, Display Sources, arm points. */
    public static void commonSetup() {
        // FR1 Materials
        // FR2 Jaw Crusher
        com.more_recipes.even_more_recipes.frontier.jaw_crusher.JawCrushers.commonSetup();
        // FR3 Debarker, Tanning Vat
        com.more_recipes.even_more_recipes.frontier.tanning.Tanning.commonSetup();
        // FR4 Pottery Kiln
        PotteryKilns.commonSetup();
        // FR5 Horse Gin
        com.more_recipes.even_more_recipes.frontier.horse_gin.HorseGins.commonSetup();
        // FR6 Copper Kettle
        com.more_recipes.even_more_recipes.frontier.kettle.CopperKettles.commonSetup();
        // FR7 Pot Still
        PotStills.commonSetup();
        // FR8 Bulk Weathering
        // FR9 Irrigation Sprinkler
        com.more_recipes.even_more_recipes.frontier.sprinkler.Sprinklers.commonSetup();
        // FR10 Galvanizing Vat
        // FR11 Galvanized Casing and Decor
        com.more_recipes.even_more_recipes.frontier.galvanized.GalvanizedDecor.commonSetup();
        // FR13 Brass Crafting Bench
        com.more_recipes.even_more_recipes.frontier.bench.CraftingBenches.commonSetup();
        // FR14 Glassworks
        com.more_recipes.even_more_recipes.frontier.glassworks.Glassworks.commonSetup();
        // FR15 Brass Lathe
        com.more_recipes.even_more_recipes.frontier.lathe.Lathes.commonSetup();
        // FR16 Storm Collector
        // FR17 Catwalks
        // FR18 Andesite Alloy Decor
        // FR19 Copper Tools
        // FR20 Galvanized Item Vacuum
        // FR21 Ponder and Advancements
        // FR22 Calloy Materials
        com.more_recipes.even_more_recipes.frontier.calloy.CalloyMaterials.commonSetup();
        // FR23 Alloy Crucible
        com.more_recipes.even_more_recipes.frontier.crucible.AlloyCrucibles.commonSetup();
        // FR25 Calloy Machines
        com.more_recipes.even_more_recipes.frontier.calloy_machines.CalloyMachines.commonSetup();
        // Frontier + Workshop expansion (frontier2/)
        com.more_recipes.even_more_recipes.frontier2.Frontier2.commonSetup();
        // Trades update (trades/)
        com.more_recipes.even_more_recipes.trades.Trades.commonSetup();
        // Pyro (pyro/)
        com.more_recipes.even_more_recipes.pyro.Pyro.commonSetup();
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        // FR1 Materials
        // FR2 Jaw Crusher
        com.more_recipes.even_more_recipes.frontier.jaw_crusher.JawCrushers.registerCapabilities(event);
        // FR3 Debarker, Tanning Vat
        com.more_recipes.even_more_recipes.frontier.tanning.Tanning.registerCapabilities(event);
        // FR4 Pottery Kiln
        PotteryKilns.registerCapabilities(event);
        // FR5 Horse Gin
        // FR6 Copper Kettle
        com.more_recipes.even_more_recipes.frontier.kettle.CopperKettles.registerCapabilities(event);
        // FR7 Pot Still
        PotStills.registerCapabilities(event);
        // FR8 Bulk Weathering
        // FR9 Irrigation Sprinkler
        com.more_recipes.even_more_recipes.frontier.sprinkler.Sprinklers.registerCapabilities(event);
        // FR10 Galvanizing Vat
        com.more_recipes.even_more_recipes.frontier.galvanizing.GalvanizingVats.registerCapabilities(event);
        // FR11 Galvanized Casing and Decor
        // FR13 Brass Crafting Bench
        com.more_recipes.even_more_recipes.frontier.bench.CraftingBenches.registerCapabilities(event);
        // FR14 Glassworks
        com.more_recipes.even_more_recipes.frontier.glassworks.Glassworks.registerCapabilities(event);
        // FR15 Brass Lathe
        com.more_recipes.even_more_recipes.frontier.lathe.Lathes.registerCapabilities(event);
        // FR16 Storm Collector
        com.more_recipes.even_more_recipes.frontier.storm.StormCollectors.registerCapabilities(event);
        // FR17 Catwalks
        // FR18 Andesite Alloy Decor
        // FR19 Copper Tools
        // FR20 Galvanized Item Vacuum
        // FR21 Ponder and Advancements
        // FR23 Alloy Crucible
        com.more_recipes.even_more_recipes.frontier.crucible.AlloyCrucibles.registerCapabilities(event);
        // FR25 Calloy Machines
        com.more_recipes.even_more_recipes.frontier.calloy_machines.CalloyMachines.registerCapabilities(event);
        // Frontier + Workshop expansion (frontier2/)
        com.more_recipes.even_more_recipes.frontier2.Frontier2.registerCapabilities(event);
        // Trades update (trades/)
        com.more_recipes.even_more_recipes.trades.Trades.registerCapabilities(event);
        // Pyro (pyro/)
        com.more_recipes.even_more_recipes.pyro.Pyro.registerCapabilities(event);
    }

    /** Creative tab entries (Create's base tab), in order. */
    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        // FR1 Materials
        items.addAll(com.more_recipes.even_more_recipes.frontier.materials.FrontierMaterials.tabItems());
        // FR2 Jaw Crusher
        items.addAll(com.more_recipes.even_more_recipes.frontier.jaw_crusher.JawCrushers.tabItems());
        // FR3 Debarker, Tanning Vat
        items.addAll(com.more_recipes.even_more_recipes.frontier.tanning.Tanning.tabItems());
        // FR4 Pottery Kiln
        items.addAll(PotteryKilns.tabItems());
        // FR5 Horse Gin
        items.addAll(com.more_recipes.even_more_recipes.frontier.horse_gin.HorseGins.tabItems());
        // FR6 Copper Kettle
        items.addAll(com.more_recipes.even_more_recipes.frontier.kettle.CopperKettles.tabItems());
        // FR7 Pot Still
        items.addAll(PotStills.tabItems());
        // FR8 Bulk Weathering
        // FR9 Irrigation Sprinkler
        items.addAll(com.more_recipes.even_more_recipes.frontier.sprinkler.Sprinklers.tabItems());
        // FR10 Galvanizing Vat
        items.addAll(com.more_recipes.even_more_recipes.frontier.galvanizing.GalvanizingVats.tabItems());
        // FR11 Galvanized Casing and Decor
        items.addAll(com.more_recipes.even_more_recipes.frontier.galvanized.GalvanizedDecor.tabItems());
        // FR13 Brass Crafting Bench
        items.addAll(com.more_recipes.even_more_recipes.frontier.bench.CraftingBenches.tabItems());
        // FR14 Glassworks
        items.addAll(com.more_recipes.even_more_recipes.frontier.glassworks.Glassworks.tabItems());
        // FR15 Brass Lathe
        items.addAll(com.more_recipes.even_more_recipes.frontier.lathe.Lathes.tabItems());
        // FR16 Storm Collector
        items.addAll(com.more_recipes.even_more_recipes.frontier.storm.StormCollectors.tabItems());
        // FR17 Catwalks
        items.addAll(com.more_recipes.even_more_recipes.frontier.catwalk.Catwalks.tabItems());
        // FR18 Andesite Alloy Decor
        items.addAll(com.more_recipes.even_more_recipes.frontier.andesite_decor.AndesiteDecor.tabItems());
        // FR19 Copper Tools
        items.addAll(com.more_recipes.even_more_recipes.frontier.copper_tools.CopperTools.tabItems());
        // FR20 Galvanized Item Vacuum
        // FR21 Ponder and Advancements
        // FR22 Calloy Materials
        items.addAll(com.more_recipes.even_more_recipes.frontier.calloy.CalloyMaterials.tabItems());
        // FR23 Alloy Crucible
        items.addAll(com.more_recipes.even_more_recipes.frontier.crucible.AlloyCrucibles.tabItems());
        // FR25 Calloy Machines
        items.addAll(com.more_recipes.even_more_recipes.frontier.calloy_machines.CalloyMachines.tabItems());
        // FR26 Calloy Tools & Armor
        items.addAll(com.more_recipes.even_more_recipes.frontier.calloy_tools.CalloyTools.tabItems());
        // FR27 Calloy Decor
        items.addAll(com.more_recipes.even_more_recipes.frontier.calloy_decor.CalloyDecor.tabItems());
        // Frontier + Workshop expansion (frontier2/)
        items.addAll(com.more_recipes.even_more_recipes.frontier2.Frontier2.tabItems());
        // Trades update (trades/)
        items.addAll(com.more_recipes.even_more_recipes.trades.Trades.tabItems());
        // Pyro (pyro/)
        items.addAll(com.more_recipes.even_more_recipes.pyro.Pyro.tabItems());
        return items;
    }
}
