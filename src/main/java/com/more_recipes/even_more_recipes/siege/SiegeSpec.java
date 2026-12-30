package com.more_recipes.even_more_recipes.siege;

import java.util.List;
import net.minecraft.world.BossEvent;

/** One line of tools/tables/sieges_table.py; the times are in ticks. */
public record SiegeSpec(String id, BossEvent.BossBarColor bar, int breakTicks, int restTicks, List<List<Squad>> waves) {

    public record Squad(String entity, int count) {
    }
}
