package com.more_recipes.even_more_recipes.eventkit;

import com.more_recipes.even_more_recipes.acts.Act;
import java.util.List;
import net.minecraft.world.BossEvent;

/** One line of tools/tables/events_table.py; times are in ticks, "hold" and "defend" 0 when unused. */
public record EventSpec(String id, BossEvent.BossBarColor bar, int reach, int spawnMin, int spawnMax, long rest, int pause,
                        String key, boolean perPlayer, List<List<Squad>> waves, double scale, int hold, int defend,
                        boolean endless, List<String> affixes, int affixEvery, Champion champion, int every, String milestone,
                        String reward, List<Pact> pacts, List<Act> start, List<Act> wave, List<Act> win, List<Act> lose, Wards wards, boolean once) {

    public record Squad(String entity, int count) {
    }

    /** The first mob of every {@code every}th wave; 0: never. */
    public record Champion(int every, double health, double damage) {
    }

    /** An item offered before the fight: tougher mobs and {@code does} on the players, for {@code rolls} more reward rolls. */
    public record Pact(String item, int rolls, double health, double damage, List<Act> does) {
    }

    /** Mobs to keep alive: they stand at the block, or walk `escort` blocks away from it. `health` multiplies theirs. */
    public record Wards(String entity, int count, int escort, double health) {
        public static final Wards NONE = new Wards("", 0, 0, 1);
    }
}
