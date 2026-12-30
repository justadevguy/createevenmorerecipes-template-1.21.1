package com.more_recipes.even_more_recipes.mobkit;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Written by tools/tables/gen_enemies.py from enemies_table.py; do not edit. */
public final class GeneratedBodies {
    public static final Map<String, BodySpec> BODIES = new HashMap<>();

    static {
        Map<String, BodySpec> map = BODIES;
        map.put("drill_crawler", new BodySpec(1.1F, 0.9F, 0.0D, 0.6F, 0.6F,
            new BoxSpec(256, 32, List.of(
                new BoxSpec.Cube("tread", "", 0, 0, -10.0F, 0.0F, -8.0F, 4, 5, 16),
                new BoxSpec.Cube("tread", "", 40, 0, 6.0F, 0.0F, -8.0F, 4, 5, 16),
                new BoxSpec.Cube("hull", "", 80, 0, -6.0F, 3.0F, -7.0F, 12, 8, 12),
                new BoxSpec.Cube("eye", "", 128, 0, -4.0F, 8.0F, 5.0F, 8, 2, 1),
                new BoxSpec.Cube("drill", "spin", 146, 0, -4.0F, 3.0F, 5.0F, 8, 5, 3),
                new BoxSpec.Cube("drill", "spin", 168, 0, -3.0F, 3.0F, 8.0F, 6, 4, 3),
                new BoxSpec.Cube("drill", "spin", 186, 0, -1.0F, 4.0F, 11.0F, 2, 2, 4),
                new BoxSpec.Cube("engine", "", 198, 0, -4.0F, 11.0F, -6.0F, 8, 4, 6),
                new BoxSpec.Cube("engine", "", 226, 0, -2.0F, 15.0F, -4.0F, 3, 3, 3))),
            List.of(new BodySpec.Part(0.0D, 0.35D, 0.7D, 0.6F, 0.5F, 16.0F, "attack", List.of("drill"), List.of("createevenmorerecipes:salvaged_drill_bit"), "createevenmorerecipes.body.drill_crawler.0"),
                new BodySpec.Part(0.0D, 0.85D, -0.2D, 0.6F, 0.45F, 14.0F, "", List.of("engine"), List.of("createevenmorerecipes:salvaged_gearbox"), "createevenmorerecipes.body.drill_crawler.1"))));
    }

    private GeneratedBodies() {
    }
}
