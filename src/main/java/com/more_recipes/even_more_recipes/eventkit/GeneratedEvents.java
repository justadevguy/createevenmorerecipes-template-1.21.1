package com.more_recipes.even_more_recipes.eventkit;

import com.more_recipes.even_more_recipes.acts.Act;
import net.minecraft.world.BossEvent;
import java.util.List;

/** Written by tools/tables/gen_events.py from events_table.py; do not edit. */
final class GeneratedEvents {
    record Entry(EventSpec spec, boolean breakable, double[] box) {
    }

    static final List<Entry> EVENTS = List.of(
        new Entry(new EventSpec("rift_tear", BossEvent.BossBarColor.PURPLE, 32, 6, 12, 54000L, 60, "", false,
            List.of(List.of(new EventSpec.Squad("createevenmorerecipes:dread_hound", 2), new EventSpec.Squad("createevenmorerecipes:dread_sapper", 1)), List.of(new EventSpec.Squad("createevenmorerecipes:dread_howler", 1), new EventSpec.Squad("createevenmorerecipes:dread_hound", 3)), List.of(new EventSpec.Squad("createevenmorerecipes:dread_priest", 1), new EventSpec.Squad("createevenmorerecipes:dread_sapper", 2), new EventSpec.Squad("minecraft:husk", 2))), 0.4D, 1800, 0, false,
            List.of(), 0, new EventSpec.Champion(0, 1.0D, 1.0D), 0, "",
            "createevenmorerecipes:event/rift_tear", List.of(),
            List.of(Act.a("say", "createevenmorerecipes.event.rift_tear.start.say0"), Act.a("sound", "minecraft:entity.wither.spawn", 0.8D, 0.7D), Act.a("particles", "minecraft:witch", 80)), List.of(),
            List.of(Act.a("say", "createevenmorerecipes.event.rift_tear.win.say0"), Act.a("advancement", "dread/tear")), List.of(), EventSpec.Wards.NONE, false),
            false, new double[] {3, 0, 3, 13, 14, 13}),
        new Entry(new EventSpec("dread_beacon", BossEvent.BossBarColor.RED, 32, 10, 18, 36000L, 60, "", false,
            List.of(List.of(new EventSpec.Squad("createevenmorerecipes:dread_hound", 3), new EventSpec.Squad("minecraft:husk", 2)), List.of(new EventSpec.Squad("createevenmorerecipes:dread_sapper", 2), new EventSpec.Squad("createevenmorerecipes:dread_howler", 1), new EventSpec.Squad("minecraft:skeleton", 2)), List.of(new EventSpec.Squad("createevenmorerecipes:dread_priest", 2), new EventSpec.Squad("createevenmorerecipes:dread_hound", 3), new EventSpec.Squad("createevenmorerecipes:dread_brute", 1)), List.of(new EventSpec.Squad("createevenmorerecipes:dread_siege_brute", 1), new EventSpec.Squad("createevenmorerecipes:dread_howler", 2))), 0.4D, 0, 90, false,
            List.of(), 0, new EventSpec.Champion(0, 1.0D, 1.0D), 0, "",
            "createevenmorerecipes:event/dread_beacon", List.of(),
            List.of(Act.a("say", "createevenmorerecipes.event.dread_beacon.start.say0"), Act.a("sound", "minecraft:entity.wither.spawn", 0.8D, 0.5D)), List.of(),
            List.of(Act.a("say", "createevenmorerecipes.event.dread_beacon.win.say0"), Act.a("advancement", "dread/beacon")), List.of(Act.a("say", "createevenmorerecipes.event.dread_beacon.lose.say0")), EventSpec.Wards.NONE, false),
            true, new double[] {2, 0, 2, 14, 15, 14}),
        new Entry(new EventSpec("hamlet_banner", BossEvent.BossBarColor.GREEN, 32, 9, 15, 72000L, 60, "", false,
            List.of(List.of(new EventSpec.Squad("minecraft:pillager", 4), new EventSpec.Squad("createevenmorerecipes:warband_skirmisher", 1)), List.of(new EventSpec.Squad("createevenmorerecipes:warband_torchbearer", 2), new EventSpec.Squad("minecraft:vindicator", 2), new EventSpec.Squad("createevenmorerecipes:warband_hound", 2)), List.of(new EventSpec.Squad("createevenmorerecipes:warband_sergeant", 1), new EventSpec.Squad("createevenmorerecipes:warband_shield_bearer", 2), new EventSpec.Squad("minecraft:pillager", 3))), 0.0D, 0, 0, false,
            List.of(), 0, new EventSpec.Champion(0, 1.0D, 1.0D), 0, "",
            "createevenmorerecipes:event/hamlet_banner", List.of(),
            List.of(), List.of(),
            List.of(Act.a("advancement", "village_siege/hamlet_freed"), Act.a("sound", "minecraft:block.bell.use", 3.0D, 1.0D)), List.of(), new EventSpec.Wards("minecraft:villager", 3, 0, 3.0D), false),
            false, new double[] {3, 0, 6, 13, 16, 10}),
        new Entry(new EventSpec("supply_caravan", BossEvent.BossBarColor.YELLOW, 32, 8, 14, 54000L, 60, "", false,
            List.of(List.of(new EventSpec.Squad("minecraft:pillager", 3)), List.of(new EventSpec.Squad("createevenmorerecipes:warband_skirmisher", 2), new EventSpec.Squad("createevenmorerecipes:warband_hound", 2)), List.of(new EventSpec.Squad("createevenmorerecipes:warband_torchbearer", 1), new EventSpec.Squad("minecraft:vindicator", 2))), 0.0D, 0, 0, false,
            List.of(), 0, new EventSpec.Champion(0, 1.0D, 1.0D), 0, "",
            "createevenmorerecipes:event/supply_caravan", List.of(),
            List.of(), List.of(),
            List.of(Act.a("advancement", "village_siege/safe_passage")), List.of(), new EventSpec.Wards("minecraft:wandering_trader", 1, 48, 4.0D), false),
            true, new double[] {1, 0, 2, 15, 12, 14}),
        new Entry(new EventSpec("baggage_train", BossEvent.BossBarColor.RED, 32, 7, 13, 54000L, 60, "", false,
            List.of(List.of(new EventSpec.Squad("createevenmorerecipes:warband_skirmisher", 2), new EventSpec.Squad("minecraft:pillager", 3)), List.of(new EventSpec.Squad("createevenmorerecipes:warband_sergeant", 1), new EventSpec.Squad("createevenmorerecipes:warband_shield_bearer", 2), new EventSpec.Squad("createevenmorerecipes:warband_torchbearer", 1))), 0.0D, 0, 0, false,
            List.of(), 0, new EventSpec.Champion(0, 1.0D, 1.0D), 0, "",
            "createevenmorerecipes:event/baggage_train", List.of(),
            List.of(), List.of(),
            List.of(), List.of(), EventSpec.Wards.NONE, false),
            true, new double[] {2, 0, 2, 14, 16, 14}),
        new Entry(new EventSpec("overheat_boiler", BossEvent.BossBarColor.RED, 24, 3, 8, 36000L, 60, "", true,
            List.of(List.of(new EventSpec.Squad("createevenmorerecipes:cinder_husk", 3)), List.of(new EventSpec.Squad("createevenmorerecipes:soot_weaver", 2), new EventSpec.Squad("minecraft:blaze", 1)), List.of(new EventSpec.Squad("createevenmorerecipes:forge_sentry", 2), new EventSpec.Squad("createevenmorerecipes:ember_breeze", 1))), 0.0D, 1800, 0, false,
            List.of(), 0, new EventSpec.Champion(0, 1.0D, 1.0D), 0, "",
            "createevenmorerecipes:event/overheat_boiler", List.of(),
            List.of(Act.a("say", "createevenmorerecipes.event.overheat_boiler.start.say0"), Act.a("sound", "minecraft:block.blastfurnace.fire_crackle", 2.0D, 0.6D), Act.a("blocks", "minecraft:gilded_blackstone", "minecraft:magma_block", 9)), List.of(Act.a("damage", 2.0D), Act.a("say", "createevenmorerecipes.event.overheat_boiler.wave.say0"), Act.a("sound", "minecraft:item.firecharge.use", 1.5D, 0.6D), Act.a("particles", "minecraft:flame", 20)),
            List.of(Act.a("say", "createevenmorerecipes.event.overheat_boiler.win.say0"), Act.a("sound", "minecraft:block.fire.extinguish", 2.0D, 0.8D), Act.a("blocks", "minecraft:magma_block", "minecraft:gilded_blackstone", 9)), List.of(Act.a("blocks", "minecraft:magma_block", "minecraft:gilded_blackstone", 9)), EventSpec.Wards.NONE, false),
            false, new double[] {2, 0, 2, 14, 16, 14}),
        new Entry(new EventSpec("pit_gate", BossEvent.BossBarColor.RED, 32, 7, 11, 72000L, 60, "", false,
            List.of(List.of(new EventSpec.Squad("createevenmorerecipes:warband_hound", 3), new EventSpec.Squad("minecraft:vindicator", 1)), List.of(new EventSpec.Squad("createevenmorerecipes:warband_shield_bearer", 2), new EventSpec.Squad("createevenmorerecipes:warband_skirmisher", 3)), List.of(new EventSpec.Squad("minecraft:vindicator", 1), new EventSpec.Squad("createevenmorerecipes:warband_torchbearer", 2), new EventSpec.Squad("createevenmorerecipes:warband_sergeant", 1))), 0.0D, 0, 0, false,
            List.of(), 0, new EventSpec.Champion(3, 3.0D, 1.4D), 0, "",
            "createevenmorerecipes:event/pit_gate", List.of(),
            List.of(), List.of(),
            List.of(Act.a("advancement", "village_siege/pit_cleared"), Act.a("sound", "minecraft:block.bell.use", 3.0D, 0.8D)), List.of(), new EventSpec.Wards("minecraft:villager", 3, 0, 3.0D), false),
            false, new double[] {1, 0, 7, 15, 16, 9}),
        new Entry(new EventSpec("counter_siege_post", BossEvent.BossBarColor.RED, 40, 10, 16, 54000L, 60, "", false,
            List.of(List.of(new EventSpec.Squad("minecraft:pillager", 3), new EventSpec.Squad("createevenmorerecipes:warband_skirmisher", 2)), List.of(new EventSpec.Squad("createevenmorerecipes:warband_hound", 2), new EventSpec.Squad("minecraft:vindicator", 2), new EventSpec.Squad("createevenmorerecipes:warband_torchbearer", 1)), List.of(new EventSpec.Squad("createevenmorerecipes:warband_shield_bearer", 2), new EventSpec.Squad("createevenmorerecipes:warband_sergeant", 1), new EventSpec.Squad("minecraft:pillager", 3))), 0.0D, 0, 0, true,
            List.of(), 0, new EventSpec.Champion(0, 1.0D, 1.0D), 3, "createevenmorerecipes:event/counter_siege_post_milestone",
            "createevenmorerecipes:event/counter_siege_post", List.of(),
            List.of(), List.of(),
            List.of(), List.of(), EventSpec.Wards.NONE, false),
            true, new double[] {2, 0, 3, 14, 14, 13}),
        new Entry(new EventSpec("usurpers_banner", BossEvent.BossBarColor.RED, 40, 7, 11, 108000L, 60, "createevenmorerecipes:usurpers_writ", false,
            List.of(List.of(new EventSpec.Squad("minecraft:pillager", 4), new EventSpec.Squad("createevenmorerecipes:warband_skirmisher", 2)), List.of(new EventSpec.Squad("createevenmorerecipes:warband_shield_bearer", 2), new EventSpec.Squad("createevenmorerecipes:warband_hound", 3), new EventSpec.Squad("createevenmorerecipes:warband_torchbearer", 1)), List.of(new EventSpec.Squad("createevenmorerecipes:warband_sergeant", 2), new EventSpec.Squad("minecraft:vindicator", 3), new EventSpec.Squad("createevenmorerecipes:warband_brute", 1)), List.of(new EventSpec.Squad("createevenmorerecipes:usurper", 1))), 0.4D, 0, 0, false,
            List.of("minecraft:resistance", "minecraft:speed", "minecraft:strength"), 2, new EventSpec.Champion(2, 2.5D, 1.3D), 0, "",
            "createevenmorerecipes:event/usurpers_banner", List.of(new EventSpec.Pact("createevenmorerecipes:toll_coin", 1, 0.5D, 0.0D, List.of(Act.a("effect", "minecraft:slowness", 4, 0))), new EventSpec.Pact("createevenmorerecipes:pit_token", 1, 0.0D, 0.3D, List.of(Act.a("damage", 3.0D, "magic")))),
            List.of(Act.a("say", "createevenmorerecipes.event.usurpers_banner.start.say0"), Act.a("sound", "minecraft:item.goat_horn.sound.2", 3.0D, 0.7D)), List.of(),
            List.of(Act.a("say", "createevenmorerecipes.event.usurpers_banner.win.say0"), Act.a("sound", "minecraft:block.bell.use", 3.0D, 1.0D), Act.a("advancement", "village_siege/peace")), List.of(), EventSpec.Wards.NONE, false),
            false, new double[] {3, 0, 5, 13, 16, 11}),
        new Entry(new EventSpec("bastion_siege", BossEvent.BossBarColor.PURPLE, 40, 10, 18, 36000L, 60, "", false,
            List.of(List.of(new EventSpec.Squad("createevenmorerecipes:dread_hound", 3), new EventSpec.Squad("createevenmorerecipes:dread_stalker", 2)), List.of(new EventSpec.Squad("createevenmorerecipes:dread_sapper", 2), new EventSpec.Squad("createevenmorerecipes:dread_arbalist", 2), new EventSpec.Squad("createevenmorerecipes:dread_howler", 1)), List.of(new EventSpec.Squad("createevenmorerecipes:dread_priest", 2), new EventSpec.Squad("createevenmorerecipes:dread_brute", 2)), List.of(new EventSpec.Squad("createevenmorerecipes:dread_siege_brute", 1), new EventSpec.Squad("createevenmorerecipes:dread_howler", 1), new EventSpec.Squad("createevenmorerecipes:dread_stalker", 2))), 0.0D, 0, 0, true,
            List.of("minecraft:speed", "minecraft:resistance", "minecraft:strength"), 4, new EventSpec.Champion(0, 1.0D, 1.0D), 5, "createevenmorerecipes:event/bastion_siege_milestone",
            "createevenmorerecipes:event/bastion_siege", List.of(new EventSpec.Pact("createevenmorerecipes:howler_horn", 1, 0.0D, 0.3D, List.of(Act.a("effect", "minecraft:weakness", 6, 0))), new EventSpec.Pact("createevenmorerecipes:hollow_idol", 1, 0.5D, 0.0D, List.of()), new EventSpec.Pact("createevenmorerecipes:dread_splinter", 1, 0.0D, 0.0D, List.of(Act.a("summon", "createevenmorerecipes:dread_sapper", 1)))),
            List.of(), List.of(),
            List.of(), List.of(), EventSpec.Wards.NONE, true),
            false, new double[] {2, 0, 2, 14, 16, 14}));

    private GeneratedEvents() {
    }
}
