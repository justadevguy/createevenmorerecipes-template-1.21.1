package com.more_recipes.even_more_recipes.mobkit;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Written by tools/tables/gen_enemies.py from enemies_table.py; do not edit. */
public final class GeneratedBodies {
    public static final Map<String, BodySpec> BODIES = new HashMap<>();

    static {
        Map<String, BodySpec> map = BODIES;
        map.put("dread_sovereign", new BodySpec(1.4F, 3.3F, 0.0D, 1.2F, 0.4F,
            new BoxSpec(256, 64, List.of(
                new BoxSpec.Cube("leg", "leg_l", 0, 0, 2.0F, 0.0F, -3.0F, 6, 18, 6),
                new BoxSpec.Cube("leg", "leg_r", 24, 0, -8.0F, 0.0F, -3.0F, 6, 18, 6),
                new BoxSpec.Cube("hip", "", 48, 0, -9.0F, 18.0F, -5.0F, 18, 5, 10),
                new BoxSpec.Cube("torso", "", 104, 0, -10.0F, 23.0F, -5.0F, 20, 16, 10),
                new BoxSpec.Cube("cape", "", 164, 0, -10.0F, 6.0F, -8.0F, 20, 33, 2),
                new BoxSpec.Cube("glow_heart", "bob", 208, 0, -3.0F, 28.0F, 5.0F, 6, 6, 2),
                new BoxSpec.Cube("arm", "arm_l", 224, 0, 10.0F, 22.0F, -3.0F, 6, 18, 6),
                new BoxSpec.Cube("arm", "arm_r", 0, 35, -16.0F, 22.0F, -3.0F, 6, 18, 6),
                new BoxSpec.Cube("head", "head", 24, 35, -5.0F, 39.0F, -5.0F, 10, 10, 10),
                new BoxSpec.Cube("glow_eyes", "head", 64, 35, -4.0F, 43.0F, 5.0F, 8, 2, 1),
                new BoxSpec.Cube("crown", "head", 82, 35, -6.0F, 49.0F, -6.0F, 12, 3, 12),
                new BoxSpec.Cube("crown", "head", 130, 35, -6.0F, 52.0F, -1.0F, 3, 4, 2),
                new BoxSpec.Cube("crown", "head", 140, 35, 3.0F, 52.0F, -1.0F, 3, 4, 2),
                new BoxSpec.Cube("shard_l", "bob", 150, 35, 11.0F, 38.0F, -4.0F, 7, 9, 7),
                new BoxSpec.Cube("shard_r", "bob", 178, 35, -18.0F, 38.0F, -4.0F, 7, 9, 7),
                new BoxSpec.Cube("halo", "spin", 206, 35, -2.0F, 58.0F, -2.0F, 4, 4, 4))),
            List.of(new BodySpec.Part(0.9D, 2.7D, 0.0D, 0.8F, 0.8F, 60.0F, "hook", List.of("shard_l"), List.of("createevenmorerecipes:dreadite_shard"), "createevenmorerecipes.body.dread_sovereign.0"),
                new BodySpec.Part(-0.9D, 2.7D, 0.0D, 0.8F, 0.8F, 60.0F, "summon", List.of("shard_r"), List.of("createevenmorerecipes:dreadite_shard"), "createevenmorerecipes.body.dread_sovereign.1"))));
    }

    private GeneratedBodies() {
    }
}
