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
            List.of(Act.a("say", "createevenmorerecipes.event.rift_tear.win.say0"), Act.a("advancement", "dread/tear")), List.of()),
            false, new double[] {3, 0, 3, 13, 14, 13}),
        new Entry(new EventSpec("dread_beacon", BossEvent.BossBarColor.RED, 32, 10, 18, 36000L, 60, "", false,
            List.of(List.of(new EventSpec.Squad("createevenmorerecipes:dread_hound", 3), new EventSpec.Squad("minecraft:husk", 2)), List.of(new EventSpec.Squad("createevenmorerecipes:dread_sapper", 2), new EventSpec.Squad("createevenmorerecipes:dread_howler", 1), new EventSpec.Squad("minecraft:skeleton", 2)), List.of(new EventSpec.Squad("createevenmorerecipes:dread_priest", 2), new EventSpec.Squad("createevenmorerecipes:dread_hound", 3), new EventSpec.Squad("createevenmorerecipes:dread_brute", 1)), List.of(new EventSpec.Squad("createevenmorerecipes:dread_siege_brute", 1), new EventSpec.Squad("createevenmorerecipes:dread_howler", 2))), 0.4D, 0, 90, false,
            List.of(), 0, new EventSpec.Champion(0, 1.0D, 1.0D), 0, "",
            "createevenmorerecipes:event/dread_beacon", List.of(),
            List.of(Act.a("say", "createevenmorerecipes.event.dread_beacon.start.say0"), Act.a("sound", "minecraft:entity.wither.spawn", 0.8D, 0.5D)), List.of(),
            List.of(Act.a("say", "createevenmorerecipes.event.dread_beacon.win.say0"), Act.a("advancement", "dread/beacon")), List.of(Act.a("say", "createevenmorerecipes.event.dread_beacon.lose.say0"))),
            true, new double[] {2, 0, 2, 14, 15, 14}));

    private GeneratedEvents() {
    }
}
