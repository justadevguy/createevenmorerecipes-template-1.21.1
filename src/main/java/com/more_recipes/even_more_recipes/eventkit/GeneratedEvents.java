package com.more_recipes.even_more_recipes.eventkit;

import com.more_recipes.even_more_recipes.acts.Act;
import net.minecraft.world.BossEvent;
import java.util.List;

/** Written by tools/tables/gen_events.py from events_table.py; do not edit. */
final class GeneratedEvents {
    record Entry(EventSpec spec, boolean breakable, double[] box) {
    }

    static final List<Entry> EVENTS = List.of(
        new Entry(new EventSpec("overheat_boiler", BossEvent.BossBarColor.RED, 24, 3, 8, 36000L, 60, "", true,
            List.of(List.of(new EventSpec.Squad("createevenmorerecipes:cinder_husk", 3)), List.of(new EventSpec.Squad("createevenmorerecipes:soot_weaver", 2), new EventSpec.Squad("minecraft:blaze", 1)), List.of(new EventSpec.Squad("createevenmorerecipes:forge_sentry", 2), new EventSpec.Squad("createevenmorerecipes:ember_breeze", 1))), 0.0D, 1800, 0, false,
            List.of(), 0, new EventSpec.Champion(0, 1.0D, 1.0D), 0, "",
            "createevenmorerecipes:event/overheat_boiler", List.of(),
            List.of(Act.a("say", "createevenmorerecipes.event.overheat_boiler.start.say0"), Act.a("sound", "minecraft:block.blastfurnace.fire_crackle", 2.0D, 0.6D), Act.a("blocks", "minecraft:gilded_blackstone", "minecraft:magma_block", 9)), List.of(Act.a("damage", 2.0D), Act.a("say", "createevenmorerecipes.event.overheat_boiler.wave.say0"), Act.a("sound", "minecraft:item.firecharge.use", 1.5D, 0.6D), Act.a("particles", "minecraft:flame", 20)),
            List.of(Act.a("say", "createevenmorerecipes.event.overheat_boiler.win.say0"), Act.a("sound", "minecraft:block.fire.extinguish", 2.0D, 0.8D), Act.a("blocks", "minecraft:magma_block", "minecraft:gilded_blackstone", 9)), List.of(Act.a("blocks", "minecraft:magma_block", "minecraft:gilded_blackstone", 9))),
            false, new double[] {2, 0, 2, 14, 16, 14}));

    private GeneratedEvents() {
    }
}
