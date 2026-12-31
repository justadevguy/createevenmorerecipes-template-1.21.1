package com.more_recipes.even_more_recipes.acts;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Written by tools/tables/item_hooks.py from the item tables' "hooks"; do not edit. */
final class GeneratedItemHooks {
    static final Map<String, List<Act>> HOOKS = new HashMap<>();

    static {
        Map<String, List<Act>> map = HOOKS;
        map.put("createevenmorerecipes:rally_horn|use", List.of(Act.a("allies", "#createevenmorerecipes:town_watch", "minecraft:strength", 20, 0, 24), Act.a("sound", "minecraft:item.goat_horn.sound.1", 4.0D, 1.0D)));
        map.put("createevenmorerecipes:rift_step_relic|use", List.of(Act.a("blink", 10), Act.a("sound", "minecraft:entity.enderman.teleport", 1.0D, 1.2D)));
        map.put("createevenmorerecipes:dread_blade|use", List.of(Act.a("aim", 20.0D, List.of(Act.a("damage", 10.0D, "owner"), Act.a("effect", "minecraft:wither", 3, 0), Act.a("particles", "minecraft:witch", 24))), Act.a("sound", "minecraft:item.trident.throw", 1.0D, 1.5D)));
        map.put("createevenmorerecipes:liberators_standard|use", List.of(Act.a("allies", "#createevenmorerecipes:town_folk", "minecraft:regeneration", 15, 1, 24), Act.a("self_effect", "minecraft:hero_of_the_village", 60, 0), Act.a("sound", "minecraft:block.bell.resonate", 3.0D, 1.0D)));
        map.put("createevenmorerecipes:harpoon_winch|use", List.of(Act.a("aim", 40.0D, List.of(Act.a("damage", 4.0D, "owner"), Act.a("ground", 8), Act.a("particles", "minecraft:crit", 12))), Act.a("sound", "minecraft:item.trident.throw", 1.0D, 0.6D)));
        map.put("createevenmorerecipes:signal_brazier|use", List.of(Act.a("guard", "minecraft:iron_golem", 2, 30), Act.a("sound", "minecraft:item.firecharge.use", 1.5D, 0.8D), Act.a("particles", "minecraft:flame", 24)));
        map.put("createevenmorerecipes:banishing_horn|use", List.of(Act.a("near", 10.0D, List.of(Act.a("damage", 8.0D, "owner"), Act.a("effect", "minecraft:weakness", 8, 1), Act.a("effect", "minecraft:glowing", 8, 0))), Act.a("sound", "minecraft:item.goat_horn.sound.6", 4.0D, 0.8D), Act.a("particles", "minecraft:end_rod", 80)));
        map.put("createevenmorerecipes:pavise_shield|held", List.of(Act.a("self_effect", "minecraft:resistance", 2, 0), Act.a("self_effect", "minecraft:slowness", 2, 0)));
        map.put("createevenmorerecipes:anchor_flail|hit", List.of(Act.a("knock", "toward", 1.0D), Act.a("sound", "minecraft:block.chain.hit", 1.0D, 0.7D)));
        map.put("createevenmorerecipes:arc_sword|hit", List.of(Act.a("chance", 0.35D, List.of(Act.a("arc", 6.0D, 5.0D, 3), Act.a("sound", "minecraft:block.respawn_anchor.deplete", 0.6D, 1.8D)))));
        map.put("createevenmorerecipes:arc_dagger|hit", List.of(Act.a("chance", 0.35D, List.of(Act.a("arc", 6.0D, 5.0D, 3), Act.a("sound", "minecraft:block.respawn_anchor.deplete", 0.6D, 1.8D)))));
        map.put("createevenmorerecipes:arc_hammer|hit", List.of(Act.a("chance", 0.35D, List.of(Act.a("arc", 6.0D, 5.0D, 3), Act.a("sound", "minecraft:block.respawn_anchor.deplete", 0.6D, 1.8D)))));
        map.put("createevenmorerecipes:pneumatic_pickaxe|hit", List.of(Act.a("damage", 5.0D, "magic"), Act.a("sound", "minecraft:block.piston.extend", 0.6D, 1.6D)));
        map.put("createevenmorerecipes:borer_pickaxe|hit", List.of(Act.a("damage", 6.0D, "magic"), Act.a("sound", "minecraft:block.grindstone.use", 0.8D, 1.4D)));
        map.put("createevenmorerecipes:borer_pickaxe|use", List.of(Act.a("cooldown", 6.0D), Act.a("dash", 1.6D), Act.a("sound", "minecraft:block.piston.extend", 0.8D, 0.7D)));
        map.put("createevenmorerecipes:warchief_hammer|use", List.of(Act.a("cooldown", 12.0D), Act.a("ward", 6), Act.a("sound", "minecraft:entity.ravager.roar", 1.5D, 1.2D)));
        map.put("createevenmorerecipes:slag_hammer|hit", List.of(Act.a("chance", 0.3D, List.of(Act.a("near", 3.0D, List.of(Act.a("knock", "up", 0.6D), Act.a("damage", 4.0D, "owner"), Act.a("fire", 3))), Act.a("particles", "minecraft:lava", 12), Act.a("sound", "minecraft:block.anvil.land", 0.5D, 0.7D)))));
        map.put("createevenmorerecipes:usurper_sword|use", List.of(Act.a("cooldown", 10.0D), Act.a("dash", 1.4D), Act.a("sound", "minecraft:entity.player.attack.sweep", 1.0D, 0.7D)));
        map.put("createevenmorerecipes:usurper_sword|kill", List.of(Act.a("effect", "minecraft:strength", 5, 0)));
        map.put("gloam_glaive:sword|hit", List.of(Act.a("chance", 0.3D, List.of(Act.a("arc", 4.0D, 4.0D, 2), Act.a("sound", "minecraft:block.amethyst_block.hit", 1.0D, 0.5D)))));
        map.put("createevenmorerecipes:gloam_flail|hit", List.of(Act.a("chance", 0.3D, List.of(Act.a("arc", 4.0D, 4.0D, 2), Act.a("sound", "minecraft:block.amethyst_block.hit", 1.0D, 0.5D)))));
        map.put("flagship_cannon:hammer|use", List.of(Act.a("cooldown", 4.0D), Act.a("aim", 48.0D, List.of(Act.a("burst", 4.0D, List.of(Act.a("damage", 14.0D, "owner"), Act.a("ground", 4), Act.a("particles", "minecraft:explosion", 2))))), Act.a("sound", "minecraft:entity.generic.explode", 1.0D, 0.8D)));
        map.put("createevenmorerecipes:aviator_helmet|worn", List.of(Act.a("flyers", 48.0D, List.of(Act.a("effect", "minecraft:glowing", 3, 0)))));
        map.put("sigil:embers|hit", List.of(Act.a("fire", 4)));
        map.put("sigil:frost|hit", List.of(Act.a("effect", "minecraft:slowness", 3, 1), Act.a("chance", 0.2D, List.of(Act.a("chill", 3)))));
        map.put("sigil:leech|kill", List.of(Act.a("heal", 4.0D)));
        map.put("sigil:storm|hit", List.of(Act.a("chance", 0.3D, List.of(Act.a("arc", 5.0D, 4.0D, 3)))));
        map.put("sigil:ruin|hit", List.of(Act.a("effect", "minecraft:weakness", 4, 0), Act.a("chance", 0.25D, List.of(Act.a("effect", "minecraft:wither", 4, 1)))));
        map.put("sigil:bulwark|hurt", List.of(Act.a("chance", 0.3D, List.of(Act.a("knock", "away", 1.2D)))));
        map.put("sigil:vigor|worn", List.of(Act.a("self_effect", "minecraft:regeneration", 3, 0)));
        map.put("sigil:swiftness|worn", List.of(Act.a("self_effect", "minecraft:speed", 3, 0)));
        map.put("sigil:thorns|hurt", List.of(Act.a("chance", 0.3D, List.of(Act.a("damage", 4.0D, "magic")))));
        map.put("sigil:delving|held", List.of(Act.a("self_effect", "minecraft:haste", 3, 1)));
        map.put("sigil:lantern|held", List.of(Act.a("self_effect", "minecraft:night_vision", 16, 0)));
        map.put("createevenmorerecipes:kelp_wrap|eat", List.of(Act.a("effect", "minecraft:water_breathing", 20, 0)));
        map.put("createevenmorerecipes:diver_pasty|eat", List.of(Act.a("effect", "minecraft:water_breathing", 40, 0)));
        map.put("createevenmorerecipes:sea_salt_taffy|eat", List.of(Act.a("effect", "minecraft:dolphins_grace", 15, 0)));
        map.put("createevenmorerecipes:forge_flatbread|eat", List.of(Act.a("effect", "minecraft:fire_resistance", 20, 0)));
        map.put("createevenmorerecipes:cinder_skewer|eat", List.of(Act.a("effect", "minecraft:strength", 20, 0)));
        map.put("createevenmorerecipes:furnace_toffee|eat", List.of(Act.a("effect", "minecraft:haste", 20, 0)));
        map.put("createevenmorerecipes:warding_bread|eat", List.of(Act.a("effect", "minecraft:resistance", 30, 0)));
        map.put("createevenmorerecipes:warding_broth|eat", List.of(Act.a("effect", "minecraft:regeneration", 8, 0), Act.a("cure", "minecraft:darkness")));
        map.put("createevenmorerecipes:hallow_biscuit|eat", List.of(Act.a("effect", "minecraft:night_vision", 45, 0), Act.a("cure", "minecraft:blindness")));
        map.put("createevenmorerecipes:warded_jerky|eat", List.of(Act.a("effect", "minecraft:strength", 15, 0), Act.a("cure", "minecraft:wither")));
    }

    private GeneratedItemHooks() {
    }
}
