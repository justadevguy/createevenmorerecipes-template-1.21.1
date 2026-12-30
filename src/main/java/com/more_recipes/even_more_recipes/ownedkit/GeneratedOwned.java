package com.more_recipes.even_more_recipes.ownedkit;

import com.more_recipes.even_more_recipes.acts.Act;
import com.more_recipes.even_more_recipes.mobkit.BoxSpec;
import java.util.List;
import java.util.Map;

/** Written by tools/tables/gen_owned.py from owned_table.py; do not edit. */
public final class GeneratedOwned {
    public static final List<OwnedSpec> OWNED = List.of(
        new OwnedSpec("tunnel_sentry", "turret", 0.7F, 0.7F, 30.0D, 8.0D, 0.0D, 0.0D, 14.0D, 24, false, "minecraft:crit", "minecraft:iron_ingot", 2.6D,
            List.of(Act.a("damage", 5.0D, "owner"), Act.a("sound", "minecraft:entity.blaze.shoot", 0.4D, 1.8D)),
            new BoxSpec(256, 16, List.of(
                new BoxSpec.Cube("base", "", 0, 0, -6.0F, 0.0F, -6.0F, 12, 2, 12),
                new BoxSpec.Cube("post", "", 48, 0, -2.0F, 2.0F, -2.0F, 4, 2, 4),
                new BoxSpec.Cube("head", "head", 64, 0, -4.0F, 4.0F, -4.0F, 8, 5, 8),
                new BoxSpec.Cube("barrel", "head", 96, 0, -1.0F, 5.0F, 4.0F, 2, 2, 6),
                new BoxSpec.Cube("eye", "head", 112, 0, -2.0F, 7.0F, 4.0F, 4, 1, 1))),
            false, 40, Map.ofEntries(), new double[][] {}));

    private GeneratedOwned() {
    }
}
