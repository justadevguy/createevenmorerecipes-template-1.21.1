package com.more_recipes.even_more_recipes.gear;

/** Table lines written by tools/tables/gen_armor_sets.py: never edit them by hand, add an entry to tools/tables/armor_sets_table.py instead. */
public final class GeneratedArmorSets {

    private GeneratedArmorSets() {}

    /** Registers everything; called once by {@link ArmorSetKit#init}. */
    static void init() {
        // <table>
        ArmorSetKit.set("armour_steel", ArmorSetSpec.of(3, 8, 6, 3, 34, "#createevenmorerecipes:gated/plates/armour_steel").tough(2.5f, 0.1f)
            .resists("#minecraft:is_explosion", 0.6f)
            .resists("#minecraft:is_projectile", 0.3f));
        ArmorSetKit.set("welder", ArmorSetSpec.of(2, 6, 5, 2, 26, "#createevenmorerecipes:gated/plates/steel").tough(1.0f, 0f)
            .resists("#minecraft:is_fire", 0.6f)
            .blocks("minecraft:blindness")
            .blocks("minecraft:darkness"));
        ArmorSetKit.set("rigger", ArmorSetSpec.of(2, 5, 4, 3, 24, "#createevenmorerecipes:gated/plates/steel").tough(0f, 0.15f)
            .resists("#minecraft:is_fall", 0.8f)
                .does(GearAction.effect("minecraft:jump_boost", 15, 0)));
        ArmorSetKit.set("carbon_composite", ArmorSetSpec.of(3, 8, 6, 3, 38, "createevenmorerecipes:carbon_composite_sheet").tough(3.0f, 0.05f)
            .resists("#minecraft:is_projectile", 0.5f)
            .resists("#minecraft:is_fall", 0.4f));
        ArmorSetKit.set("dreadite", ArmorSetSpec.of(3, 8, 6, 3, 40, "#createevenmorerecipes:gated/ingots/dreadite").tough(3.0f, 0.1f).enchant(18)
            .resists("#minecraft:witch_resistant_to", 0.6f)
            .blocks("minecraft:wither")
            .blocks("minecraft:darkness"));
        ArmorSetKit.set("warforged", ArmorSetSpec.of(3, 8, 6, 3, 36, "createevenmorerecipes:warforged_plate").tough(2.5f, 0.1f)
            .resists("#minecraft:is_projectile", 0.5f)
            .resists("#minecraft:is_explosion", 0.5f)
            .blocks("minecraft:weakness")
                .does(GearAction.effect("minecraft:strength", 15, 0)));
        ArmorSetKit.set("legion_officer", ArmorSetSpec.of(3, 7, 6, 3, 34, "createevenmorerecipes:legion_insignia").tough(2.0f, 0.05f)
            .resists("#minecraft:is_fire", 0.4f)
            .resists("#minecraft:is_fall", 0.5f)
            .blocks("minecraft:slowness")
                .does(GearAction.effect("minecraft:speed", 15, 0)));
        ArmorSetKit.set("rime", ArmorSetSpec.of(3, 7, 5, 3, 26, "createevenmorerecipes:everfrost_shard").tough(1.0f, 0f).enchant(12)
            .resists("#minecraft:is_freezing", 0.6f)
                .does(GearAction.warm()));
        ArmorSetKit.set("court", ArmorSetSpec.of(2, 6, 5, 2, 28, "createevenmorerecipes:court_shard").tough(1.0f, 0f).enchant(20)
            .resists("#minecraft:witch_resistant_to", 0.6f));
        ArmorSetKit.set("exosuit", ArmorSetSpec.of(3, 8, 6, 3, 40, "createevenmorerecipes:war_drive").tough(3.0f, 0.1f)
            .resists("#minecraft:is_fall", 0.9f)
            .resists("#minecraft:is_projectile", 0.4f)
                .does(GearAction.effect("minecraft:speed", 15, -1))
                .does(GearAction.effect("minecraft:jump_boost", 15, 0))
                .does(GearAction.effect("minecraft:haste", 15, -1)));
        ArmorSetKit.set("tidewrought", ArmorSetSpec.of(3, 7, 5, 3, 28, "createevenmorerecipes:brine_pearl").tough(1.0f, 0f).enchant(14)
                .does(GearAction.effect("minecraft:conduit_power", 15, 0)));
        ArmorSetKit.set("town_watch", ArmorSetSpec.of(2, 6, 5, 2, 26, "#createevenmorerecipes:gated/plates/bronze").tough(1.0f, 0.05f)
            .resists("#minecraft:is_projectile", 0.4f));
        ArmorSetKit.set("deepguard", ArmorSetSpec.of(3, 8, 6, 3, 38, "createevenmorerecipes:borer_scale").tough(2.5f, 0.1f)
            .resists("#minecraft:is_explosion", 0.7f)
            .resists("#minecraft:is_fire", 0.3f)
            .blocks("minecraft:poison")
            .blocks("minecraft:nausea")
            .blocks("minecraft:wither"));
        ArmorSetKit.set("foundry", ArmorSetSpec.of(3, 8, 5, 3, 30, "createevenmorerecipes:forge_ember").tough(1.0f, 0.05f).enchant(10)
            .resists("#minecraft:is_fire", 0.8f));
        ArmorSetKit.set("liberator", ArmorSetSpec.of(2, 6, 5, 2, 28, "create:brass_sheet").tough(1.0f, 0f)
            .resists("#minecraft:is_projectile", 0.35f)
                .does(GearAction.effect("minecraft:hero_of_the_village", 15, 0)));
        ArmorSetKit.set("nightveil", ArmorSetSpec.of(3, 6, 5, 3, 34, "createevenmorerecipes:dreadite_shard").tough(1.5f, 0f).enchant(18)
            .resists("#minecraft:is_fall", 0.7f)
            .resists("#minecraft:is_projectile", 0.3f)
            .blocks("minecraft:slowness")
                .does(GearAction.effect("minecraft:speed", 15, 0))
                .does(GearAction.effect("minecraft:night_vision", 16, 0)));
        ArmorSetKit.set("aviator", ArmorSetSpec.of(2, 6, 5, 3, 28, "createevenmorerecipes:salvaged_wingcloth").tough(1.0f, 0f).enchant(14)
            .resists("#minecraft:is_fall", 0.8f)
            .resists("#minecraft:is_explosion", 0.6f));
        // </table>
    }
}
