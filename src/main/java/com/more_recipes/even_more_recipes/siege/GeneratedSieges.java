package com.more_recipes.even_more_recipes.siege;

import java.util.List;
import net.minecraft.world.BossEvent;

/** Written by tools/tables/gen_sieges.py from sieges_table.py; do not edit. */
public final class GeneratedSieges {
    public static final List<SiegeSpec> SIEGES = List.of(
        new SiegeSpec("warband_horn", BossEvent.BossBarColor.YELLOW, 400, 72000, List.of(
            List.of(new SiegeSpec.Squad("minecraft:pillager", 3), new SiegeSpec.Squad("createevenmorerecipes:warband_skirmisher", 2)),
            List.of(new SiegeSpec.Squad("minecraft:vindicator", 2), new SiegeSpec.Squad("createevenmorerecipes:warband_shield_bearer", 2), new SiegeSpec.Squad("minecraft:pillager", 2)),
            List.of(new SiegeSpec.Squad("createevenmorerecipes:warband_houndmaster", 1), new SiegeSpec.Squad("createevenmorerecipes:warband_hound", 4), new SiegeSpec.Squad("createevenmorerecipes:warband_brute", 1), new SiegeSpec.Squad("createevenmorerecipes:warband_skirmisher", 2)),
            List.of(new SiegeSpec.Squad("createevenmorerecipes:war_drummer", 1), new SiegeSpec.Squad("createevenmorerecipes:warband_shield_bearer", 2), new SiegeSpec.Squad("createevenmorerecipes:warband_brute", 2), new SiegeSpec.Squad("createevenmorerecipes:warband_skirmisher", 3), new SiegeSpec.Squad("minecraft:vindicator", 2)))),
        new SiegeSpec("warband_war_banner", BossEvent.BossBarColor.RED, 400, 72000, List.of(
            List.of(new SiegeSpec.Squad("createevenmorerecipes:warband_skirmisher", 3), new SiegeSpec.Squad("minecraft:pillager", 3)),
            List.of(new SiegeSpec.Squad("createevenmorerecipes:warband_shield_bearer", 3), new SiegeSpec.Squad("minecraft:vindicator", 3)),
            List.of(new SiegeSpec.Squad("createevenmorerecipes:warband_houndmaster", 2), new SiegeSpec.Squad("createevenmorerecipes:warband_hound", 4), new SiegeSpec.Squad("createevenmorerecipes:warband_skirmisher", 2)),
            List.of(new SiegeSpec.Squad("createevenmorerecipes:warband_brute", 3), new SiegeSpec.Squad("createevenmorerecipes:warband_shield_bearer", 2), new SiegeSpec.Squad("createevenmorerecipes:war_drummer", 1)),
            List.of(new SiegeSpec.Squad("createevenmorerecipes:war_drummer", 2), new SiegeSpec.Squad("createevenmorerecipes:warband_brute", 2), new SiegeSpec.Squad("createevenmorerecipes:warband_shield_bearer", 3), new SiegeSpec.Squad("createevenmorerecipes:warband_skirmisher", 3), new SiegeSpec.Squad("minecraft:ravager", 1)))),
        new SiegeSpec("warband_great_horn", BossEvent.BossBarColor.PURPLE, 600, 108000, List.of(
            List.of(new SiegeSpec.Squad("createevenmorerecipes:warband_skirmisher", 4), new SiegeSpec.Squad("createevenmorerecipes:warband_shield_bearer", 2), new SiegeSpec.Squad("minecraft:pillager", 3)),
            List.of(new SiegeSpec.Squad("createevenmorerecipes:siege_ram", 1), new SiegeSpec.Squad("createevenmorerecipes:warband_brute", 2), new SiegeSpec.Squad("minecraft:vindicator", 3)),
            List.of(new SiegeSpec.Squad("createevenmorerecipes:warband_houndmaster", 2), new SiegeSpec.Squad("createevenmorerecipes:warband_hound", 6), new SiegeSpec.Squad("createevenmorerecipes:war_drummer", 1)),
            List.of(new SiegeSpec.Squad("createevenmorerecipes:field_catapult", 2), new SiegeSpec.Squad("createevenmorerecipes:warband_shield_bearer", 3), new SiegeSpec.Squad("createevenmorerecipes:warband_skirmisher", 3)),
            List.of(new SiegeSpec.Squad("createevenmorerecipes:siege_ram", 2), new SiegeSpec.Squad("createevenmorerecipes:warband_brute", 3), new SiegeSpec.Squad("createevenmorerecipes:war_drummer", 2), new SiegeSpec.Squad("minecraft:ravager", 1)),
            List.of(new SiegeSpec.Squad("createevenmorerecipes:siege_ram", 1), new SiegeSpec.Squad("createevenmorerecipes:field_catapult", 2), new SiegeSpec.Squad("createevenmorerecipes:warband_captain", 1), new SiegeSpec.Squad("createevenmorerecipes:warband_shield_bearer", 3), new SiegeSpec.Squad("createevenmorerecipes:warband_skirmisher", 4)))),
        new SiegeSpec("dread_siege_horn", BossEvent.BossBarColor.PURPLE, 500, 108000, List.of(
            List.of(new SiegeSpec.Squad("createevenmorerecipes:dread_hound", 4), new SiegeSpec.Squad("createevenmorerecipes:dread_stalker", 3)),
            List.of(new SiegeSpec.Squad("createevenmorerecipes:dread_sapper", 3), new SiegeSpec.Squad("createevenmorerecipes:dread_arbalist", 3), new SiegeSpec.Squad("createevenmorerecipes:dread_stalker", 2)),
            List.of(new SiegeSpec.Squad("createevenmorerecipes:dread_howler", 2), new SiegeSpec.Squad("createevenmorerecipes:dread_hound", 5), new SiegeSpec.Squad("createevenmorerecipes:dread_brute", 1)),
            List.of(new SiegeSpec.Squad("createevenmorerecipes:dread_priest", 2), new SiegeSpec.Squad("createevenmorerecipes:dread_brute", 2), new SiegeSpec.Squad("createevenmorerecipes:dread_sapper", 3), new SiegeSpec.Squad("createevenmorerecipes:dread_arbalist", 2)),
            List.of(new SiegeSpec.Squad("createevenmorerecipes:dread_siege_brute", 1), new SiegeSpec.Squad("createevenmorerecipes:dread_priest", 2), new SiegeSpec.Squad("createevenmorerecipes:dread_howler", 2), new SiegeSpec.Squad("createevenmorerecipes:dread_hound", 4)))));

    private GeneratedSieges() {
    }
}
