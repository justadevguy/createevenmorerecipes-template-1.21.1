package com.more_recipes.even_more_recipes.mobkit;

import com.more_recipes.even_more_recipes.acts.Act;
import java.util.List;

/**
 * One ("attack", {...}) of the enemy table: a warned shape on the ground, then an action list for the players inside it.
 * Distances in blocks, times in ticks, {@code angle} the whole cone in degrees.
 */
public record AttackSpec(String shape, double size, double inner, double width, double angle, int count, double spread, int warn,
                         int every, double range, double min, boolean hold, String warnSound, String sound, String particle,
                         List<Act> hit) {
}
