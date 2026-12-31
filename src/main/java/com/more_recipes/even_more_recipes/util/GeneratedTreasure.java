package com.more_recipes.even_more_recipes.util;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.neoforged.neoforge.registries.DeferredItem;

/** Table lines written by tools/tables/gen_treasure.py: never edit them by hand, add an entry to tools/tables/treasure_table.py instead. */
public final class GeneratedTreasure {

    /** Every find, for the creative tab. */
    public static final List<DeferredItem<Item>> ITEMS = new ArrayList<>();

    private GeneratedTreasure() {}

    /** Registers everything; called once by the mod constructor. */
    public static void init() {
        // <table>
        find("ammonite_fossil", Rarity.UNCOMMON, 64);
        find("trilobite_fossil", Rarity.UNCOMMON, 64);
        find("fern_fossil", Rarity.COMMON, 64);
        find("raptor_bone", Rarity.RARE, 64);
        find("clay_idol", Rarity.UNCOMMON, 64);
        find("old_coin", Rarity.COMMON, 64);
        find("silver_coin", Rarity.UNCOMMON, 64);
        find("crown_coin", Rarity.RARE, 64);
        find("rune_tablet", Rarity.EPIC, 64);
        find("crusted_relic", Rarity.COMMON, 64);
        find("map_corner", Rarity.UNCOMMON, 64);
        find("everfrost_shard", Rarity.RARE, 64);
        find("rime_amber", Rarity.UNCOMMON, 64);
        TradeKit.buys("minecraft:cleric", 3, "createevenmorerecipes:rime_amber", 1, 5);
        find("frostbound_tablet", Rarity.EPIC, 64);
        TradeKit.buys("minecraft:librarian", 4, "createevenmorerecipes:frostbound_tablet", 1, 20);
        find("brine_pearl", Rarity.UNCOMMON, 64);
        find("village_deed", Rarity.UNCOMMON, 64);
        TradeKit.buys("minecraft:cartographer", 2, "createevenmorerecipes:village_deed", 1, 8);
        TradeKit.buys("minecraft:mason", 3, "createevenmorerecipes:village_deed", 1, 8);
        find("toll_coin", Rarity.COMMON, 64);
        TradeKit.buys("minecraft:toolsmith", 2, "createevenmorerecipes:toll_coin", 4, 3);
        TradeKit.buys("minecraft:cartographer", 2, "createevenmorerecipes:toll_coin", 3, 3);
        find("smugglers_ledger", Rarity.UNCOMMON, 64);
        TradeKit.buys("minecraft:cartographer", 3, "createevenmorerecipes:smugglers_ledger", 1, 6);
        TradeKit.buys("minecraft:librarian", 3, "createevenmorerecipes:smugglers_ledger", 1, 6);
        find("pit_token", Rarity.UNCOMMON, 64);
        TradeKit.buys("minecraft:weaponsmith", 2, "createevenmorerecipes:pit_token", 1, 3);
        TradeKit.buys("minecraft:butcher", 2, "createevenmorerecipes:pit_token", 2, 3);
        find("dread_splinter", Rarity.UNCOMMON, 64);
        TradeKit.buys("minecraft:cleric", 2, "createevenmorerecipes:dread_splinter", 2, 3);
        find("howler_horn", Rarity.RARE, 64);
        TradeKit.buys("minecraft:cartographer", 3, "createevenmorerecipes:howler_horn", 1, 6);
        find("hollow_idol", Rarity.EPIC, 64);
        TradeKit.buys("minecraft:librarian", 4, "createevenmorerecipes:hollow_idol", 1, 16);
        find("forge_ember", Rarity.UNCOMMON, 64);
        find("ember_idol", Rarity.RARE, 64);
        TradeKit.buys("minecraft:librarian", 4, "createevenmorerecipes:ember_idol", 1, 18);
        find("stoker_medal", Rarity.UNCOMMON, 64);
        TradeKit.buys("minecraft:cartographer", 3, "createevenmorerecipes:stoker_medal", 1, 7);
        find("salvaged_rotor", Rarity.COMMON, 64);
        find("salvaged_wingcloth", Rarity.COMMON, 64);
        find("salvaged_altimeter", Rarity.UNCOMMON, 64);
        find("usurpers_sigil", Rarity.EPIC, 64);
        TradeKit.buys("minecraft:weaponsmith", 3, "createevenmorerecipes:usurpers_sigil", 1, 20);
        TradeKit.sells("minecraft:toolsmith", 1, "create:shaft", 8, 1);
        TradeKit.sells("wanderer", 1, "create:shaft", 6, 1);
        TradeKit.sells("minecraft:toolsmith", 2, "create:cogwheel", 6, 1);
        TradeKit.sells("wanderer", 1, "create:cogwheel", 4, 1);
        TradeKit.sells("minecraft:toolsmith", 3, "create:large_cogwheel", 4, 1);
        TradeKit.sells("minecraft:cleric", 3, "create:electron_tube", 1, 3);
        TradeKit.sells("wanderer", 2, "create:electron_tube", 2, 7);
        TradeKit.sells("minecraft:mason", 2, "create:andesite_alloy", 8, 2);
        TradeKit.sells("minecraft:leatherworker", 3, "create:belt_connector", 2, 2);
        TradeKit.sells("minecraft:cartographer", 3, "create:super_glue", 1, 4);
        TradeKit.sells("minecraft:toolsmith", 3, "create:propeller", 1, 3);
        TradeKit.sells("minecraft:butcher", 3, "create:whisk", 1, 3);
        TradeKit.sells("minecraft:toolsmith", 4, "create:brass_hand", 1, 6);
        TradeKit.sells("minecraft:cleric", 4, "createevenmorerecipes:rally_flask", 1, 8);
        TradeKit.sells("minecraft:leatherworker", 3, "createevenmorerecipes:field_dressing", 2, 6);
        TradeKit.sells("minecraft:cartographer", 4, "createevenmorerecipes:peace_banner", 1, 16);
        TradeKit.sells("minecraft:mason", 2, "createevenmorerecipes:hamlet_bunting", 4, 3);
        TradeKit.sells("minecraft:cartographer", 3, "createevenmorerecipes:gatehouse_chart", 1, 8);
        TradeKit.sells("wanderer", 2, "createevenmorerecipes:gatehouse_chart", 1, 10);
        TradeKit.sells("minecraft:cartographer", 2, "createevenmorerecipes:incursion_chart", 1, 6);
        TradeKit.sells("minecraft:cartographer", 4, "createevenmorerecipes:bastion_chart", 1, 14);
        TradeKit.sells("wanderer", 2, "createevenmorerecipes:bastion_chart", 1, 18);
        // </table>
    }

    private static void find(String id, Rarity rarity, int stack) {
        ITEMS.add(CreateEvenMoreRecipes.ITEMS.registerItem(id, Item::new, new Item.Properties().rarity(rarity).stacksTo(stack)));
    }
}
