package com.more_recipes.even_more_recipes.weaponkit;

import java.util.List;

/** Written by tools/tables/gen_weapons.py from weapons_table.py; do not edit. */
final class GeneratedWeapons {
    static final List<WeaponSpec> SETS = List.of(
        new WeaponSpec("warlord", "createevenmorerecipes:warlord_sigil", 1800, 7.0F, 5.0F, 16, "diamond", false,
            List.of("hammer"),
            List.of(WeaponSpec.h("lifesteal", 2), WeaponSpec.h("knockback", 0.8))),
        new WeaponSpec("gale", "createevenmorerecipes:overseer_core", 900, 6.0F, 3.0F, 14, "diamond", false,
            List.of("hammer"),
            List.of(WeaponSpec.h("knockback", 1.6))),
        new WeaponSpec("copper", "#c:ingots/copper", 500, 1.0F, 0.0F, 14, "diamond", false,
            List.of("shield"),
            List.of()),
        new WeaponSpec("pavise", "#createevenmorerecipes:gated/plates/bronze", 900, 1.0F, 0.0F, 10, "diamond", false,
            List.of("shield"),
            List.of()),
        new WeaponSpec("rimebreaker", "createevenmorerecipes:everfrost_shard", 1100, 6.0F, 3.5F, 14, "diamond", false,
            List.of("hammer"),
            List.of(WeaponSpec.h("chill", 5), WeaponSpec.h("bonus", "#minecraft:freeze_hurts_extra_types", 5.0))),
        new WeaponSpec("hexbane", "createevenmorerecipes:court_shard", 900, 7.0F, 2.0F, 16, "diamond", false,
            List.of("sword"),
            List.of(WeaponSpec.h("bonus", "#createevenmorerecipes:hexbane", 7.0))),
        new WeaponSpec("anchor", "createevenmorerecipes:brine_pearl", 900, 6.0F, 3.0F, 14, "diamond", false,
            List.of("flail"),
            List.of(WeaponSpec.h("effect", "minecraft:slowness", 4, 2))),
        new WeaponSpec("arc", "createevenmorerecipes:arc_coil", 1400, 6.0F, 3.0F, 16, "diamond", false,
            List.of("sword", "dagger", "hammer"),
            List.of()),
        new WeaponSpec("pneumatic", "createevenmorerecipes:war_drill", 1500, 11.0F, 3.0F, 14, "netherite", false,
            List.of("pickaxe"),
            List.of()),
        new WeaponSpec("borer", "createevenmorerecipes:borer_drill_bit", 2600, 16.0F, 6.0F, 16, "netherite", true,
            List.of("pickaxe"),
            List.of()),
        new WeaponSpec("dread", "#createevenmorerecipes:gated/ingots/dreadite", 2200, 8.0F, 4.0F, 18, "netherite", true,
            List.of("scythe", "shield"),
            List.of(WeaponSpec.h("effect", "minecraft:wither", 3, 1), WeaponSpec.h("lifesteal", 1))),
        new WeaponSpec("warchief", "createevenmorerecipes:warband_pennant", 1200, 7.0F, 3.0F, 16, "diamond", false,
            List.of("hammer"),
            List.of(WeaponSpec.h("knockback", 1.0))),
        new WeaponSpec("slag", "createevenmorerecipes:forge_ember", 1100, 6.0F, 3.5F, 14, "diamond", true,
            List.of("hammer"),
            List.of(WeaponSpec.h("fire", 5))),
        new WeaponSpec("militia", "#createevenmorerecipes:gated/plates/steel", 1100, 5.0F, 2.5F, 12, "diamond", false,
            List.of("halberd:cleaver", "flail"),
            List.of(WeaponSpec.h("knockback", 0.8))),
        new WeaponSpec("gloam", "#createevenmorerecipes:gated/ingots/dreadite", 2000, 7.0F, 4.0F, 18, "diamond", true,
            List.of("glaive:sword", "flail"),
            List.of(WeaponSpec.h("effect", "minecraft:slowness", 3, 1))),
        new WeaponSpec("sky", "#createevenmorerecipes:gated/plates/bronze", 1200, 5.0F, 3.0F, 14, "diamond", false,
            List.of("lance:sword"),
            List.of(WeaponSpec.h("bonus", "#createevenmorerecipes:flyers", 8), WeaponSpec.h("knockback", 0.6))),
        new WeaponSpec("boarding", "#createevenmorerecipes:gated/plates/steel", 1400, 6.0F, 3.5F, 12, "diamond", false,
            List.of("axe:cleaver"),
            List.of(WeaponSpec.h("bonus", "#createevenmorerecipes:war_machines", 6))));

    private GeneratedWeapons() {
    }
}
