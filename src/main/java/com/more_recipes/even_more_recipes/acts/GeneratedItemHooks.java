package com.more_recipes.even_more_recipes.acts;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Written by tools/tables/item_hooks.py from the item tables' "hooks"; do not edit. */
final class GeneratedItemHooks {
    static final Map<String, List<Act>> HOOKS = new HashMap<>();

    static {
        Map<String, List<Act>> map = HOOKS;
        map.put("createevenmorerecipes:arc_sword|hit", List.of(Act.a("chance", 0.35D, List.of(Act.a("arc", 6.0D, 5.0D, 3), Act.a("sound", "minecraft:block.respawn_anchor.deplete", 0.6D, 1.8D)))));
        map.put("createevenmorerecipes:arc_dagger|hit", List.of(Act.a("chance", 0.35D, List.of(Act.a("arc", 6.0D, 5.0D, 3), Act.a("sound", "minecraft:block.respawn_anchor.deplete", 0.6D, 1.8D)))));
        map.put("createevenmorerecipes:arc_hammer|hit", List.of(Act.a("chance", 0.35D, List.of(Act.a("arc", 6.0D, 5.0D, 3), Act.a("sound", "minecraft:block.respawn_anchor.deplete", 0.6D, 1.8D)))));
        map.put("createevenmorerecipes:pneumatic_pickaxe|hit", List.of(Act.a("damage", 5.0D, "magic"), Act.a("sound", "minecraft:block.piston.extend", 0.6D, 1.6D)));
    }

    private GeneratedItemHooks() {
    }
}
