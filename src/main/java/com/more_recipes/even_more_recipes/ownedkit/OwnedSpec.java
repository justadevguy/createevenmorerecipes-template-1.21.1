package com.more_recipes.even_more_recipes.ownedkit;

import com.more_recipes.even_more_recipes.acts.Act;
import com.more_recipes.even_more_recipes.mobkit.BoxSpec;

import java.util.List;
import java.util.Map;

/** One line of tools/tables/owned_table.py: a machine or a gun the player owns. Sizes in blocks, times in ticks. */
public record OwnedSpec(String id, String kind, float width, float height, double health, double armor, double damage, double speed,
                        double range, int every, boolean all, String beam, String repair, double fly, List<Act> does, BoxSpec model,
                        boolean lobbed, int reload, Map<String, Ammo> ammo, double[][] boxes, String only) {
    public record Ammo(double radius, String particle, List<Act> does) {
    }

    public boolean gun() {
        return kind.equals("gun");
    }
}
