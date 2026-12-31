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
            false, 40, Map.ofEntries(), new double[][] {}, ""),
        new OwnedSpec("village_guard", "guard", 0.6F, 1.95F, 44.0D, 10.0D, 7.0D, 0.32D, 16.0D, 0, false, "", "minecraft:bread", 2.6D,
            List.of(),
            new BoxSpec(256, 16, List.of(
                new BoxSpec.Cube("leg_l", "leg_l", 0, 0, 0.0F, 0.0F, -2.0F, 4, 12, 4),
                new BoxSpec.Cube("leg_r", "leg_r", 16, 0, -4.0F, 0.0F, -2.0F, 4, 12, 4),
                new BoxSpec.Cube("body", "", 32, 0, -4.0F, 12.0F, -2.0F, 8, 12, 4),
                new BoxSpec.Cube("breast", "", 56, 0, -4.0F, 16.0F, 2.0F, 8, 7, 1),
                new BoxSpec.Cube("arm_l", "arm_l", 74, 0, 4.0F, 12.0F, -2.0F, 3, 12, 4),
                new BoxSpec.Cube("arm_r", "arm_r", 88, 0, -7.0F, 12.0F, -2.0F, 3, 12, 4),
                new BoxSpec.Cube("head", "head", 102, 0, -4.0F, 24.0F, -4.0F, 8, 8, 8),
                new BoxSpec.Cube("nose", "head", 134, 0, -1.0F, 24.0F, 4.0F, 2, 4, 2),
                new BoxSpec.Cube("helm", "head", 142, 0, -5.0F, 30.0F, -5.0F, 10, 3, 10),
                new BoxSpec.Cube("eye", "head", 182, 0, -3.0F, 28.0F, 4.0F, 2, 1, 1),
                new BoxSpec.Cube("eye", "head", 188, 0, 1.0F, 28.0F, 4.0F, 2, 1, 1))),
            false, 40, Map.ofEntries(), new double[][] {}, ""),
        new OwnedSpec("watch_ballista", "turret", 0.9F, 1.1F, 36.0D, 6.0D, 0.0D, 0.0D, 22.0D, 50, false, "minecraft:crit", "minecraft:iron_ingot", 2.6D,
            List.of(Act.a("damage", 9.0D, "owner"), Act.a("sound", "minecraft:item.crossbow.shoot", 1.0D, 0.6D)),
            new BoxSpec(256, 32, List.of(
                new BoxSpec.Cube("foot", "", 0, 0, -7.0F, 0.0F, -1.0F, 14, 2, 2),
                new BoxSpec.Cube("foot2", "", 32, 0, -1.0F, 0.0F, -7.0F, 2, 2, 14),
                new BoxSpec.Cube("post", "", 64, 0, -2.0F, 2.0F, -2.0F, 4, 8, 4),
                new BoxSpec.Cube("stock", "head", 80, 0, -2.0F, 10.0F, -7.0F, 4, 3, 15),
                new BoxSpec.Cube("bow", "head", 118, 0, -11.0F, 11.0F, 5.0F, 22, 2, 2),
                new BoxSpec.Cube("cord", "head", 166, 0, -10.0F, 12.0F, -1.0F, 20, 1, 1),
                new BoxSpec.Cube("bolt", "head", 208, 0, -1.0F, 13.0F, -2.0F, 2, 1, 12))),
            false, 40, Map.ofEntries(), new double[][] {}, ""),
        new OwnedSpec("dread_sentry", "turret", 0.8F, 1.2F, 50.0D, 10.0D, 0.0D, 0.0D, 18.0D, 30, false, "minecraft:witch", "createevenmorerecipes:dreadite_shard", 2.6D,
            List.of(Act.a("damage", 7.0D, "owner"), Act.a("effect", "minecraft:wither", 3, 0), Act.a("sound", "minecraft:entity.shulker.shoot", 0.6D, 1.2D)),
            new BoxSpec(256, 32, List.of(
                new BoxSpec.Cube("base", "", 0, 0, -6.0F, 0.0F, -6.0F, 12, 3, 12),
                new BoxSpec.Cube("post", "", 48, 0, -2.0F, 3.0F, -2.0F, 4, 8, 4),
                new BoxSpec.Cube("head", "head", 64, 0, -5.0F, 11.0F, -5.0F, 10, 7, 10),
                new BoxSpec.Cube("eye", "head", 104, 0, -2.0F, 13.0F, 5.0F, 4, 2, 1),
                new BoxSpec.Cube("spike", "head", 114, 0, -1.0F, 18.0F, -1.0F, 2, 4, 2))),
            false, 40, Map.ofEntries(), new double[][] {}, ""),
        new OwnedSpec("soul_wisp", "hover", 0.6F, 0.6F, 24.0D, 2.0D, 0.0D, 0.0D, 12.0D, 40, false, "minecraft:soul_fire_flame", "createevenmorerecipes:dreadite_shard", 2.2D,
            List.of(Act.a("damage", 3.0D, "owner"), Act.a("fire", 2), Act.a("sound", "minecraft:entity.allay.hurt", 0.4D, 1.6D)),
            new BoxSpec(256, 16, List.of(
                new BoxSpec.Cube("core", "", 0, 0, -3.0F, 1.0F, -3.0F, 6, 6, 6),
                new BoxSpec.Cube("cap", "", 24, 0, -4.0F, 7.0F, -4.0F, 8, 2, 8),
                new BoxSpec.Cube("foot", "", 56, 0, -4.0F, -1.0F, -4.0F, 8, 2, 8),
                new BoxSpec.Cube("eye", "", 88, 0, -2.0F, 4.0F, 3.0F, 4, 2, 1))),
            false, 40, Map.ofEntries(), new double[][] {}, ""),
        new OwnedSpec("flak_turret", "turret", 1.0F, 1.2F, 40.0D, 8.0D, 0.0D, 0.0D, 32.0D, 40, false, "minecraft:smoke", "minecraft:iron_ingot", 2.6D,
            List.of(Act.a("burst", 4.0D, List.of(Act.a("damage", 8.0D, "owner"), Act.a("particles", "minecraft:explosion", 2))), Act.a("sound", "minecraft:entity.firework_rocket.blast", 1.2D, 0.7D)),
            new BoxSpec(256, 32, List.of(
                new BoxSpec.Cube("foot", "", 0, 0, -8.0F, 0.0F, -8.0F, 16, 2, 16),
                new BoxSpec.Cube("post", "", 64, 0, -2.0F, 2.0F, -2.0F, 4, 7, 4),
                new BoxSpec.Cube("cradle", "head", 80, 0, -5.0F, 9.0F, -5.0F, 10, 5, 9),
                new BoxSpec.Cube("barrel_l", "head", 118, 0, -4.0F, 11.0F, 4.0F, 2, 2, 12),
                new BoxSpec.Cube("barrel_r", "head", 146, 0, 2.0F, 11.0F, 4.0F, 2, 2, 12),
                new BoxSpec.Cube("drum", "head", 174, 0, -6.0F, 9.0F, -7.0F, 3, 6, 6),
                new BoxSpec.Cube("sight", "head", 192, 0, -1.0F, 14.0F, -1.0F, 2, 3, 2))),
            false, 40, Map.ofEntries(), new double[][] {}, "createevenmorerecipes:flyers"),
        new OwnedSpec("flak_cannon", "gun", 1.0F, 1.0F, 1.0D, 0.0D, 0.0D, 0.0D, 16.0D, 0, false, "", "minecraft:iron_ingot", 2.6D,
            List.of(),
            null,
            false, 30, Map.ofEntries(Map.entry("createevenmorerecipes:flak_round", new OwnedSpec.Ammo(4.0D, "minecraft:explosion", List.of(Act.a("damage", 12.0D, "owner"), Act.a("sound", "minecraft:entity.generic.explode", 0.8D, 1.4D)))), Map.entry("createevenmorerecipes:net_round", new OwnedSpec.Ammo(3.0D, "minecraft:poof", List.of(Act.a("ground", 8), Act.a("damage", 2.0D, "owner"), Act.a("sound", "minecraft:entity.fishing_bobber.throw", 1.0D, 0.5D))))), new double[][] {{2, 0, 2, 14, 3, 14}, {6, 3, 7, 10, 9, 11}, {5, 8, 4, 11, 13, 13}, {6, 9, -6, 10, 12, 4}}, ""),
        new OwnedSpec("militia_pikeman", "guard", 0.6F, 1.95F, 52.0D, 12.0D, 9.0D, 0.28D, 12.0D, 0, false, "", "minecraft:bread", 2.6D,
            List.of(),
            new BoxSpec(256, 64, List.of(
                new BoxSpec.Cube("leg_l", "leg_l", 0, 0, 0.0F, 0.0F, -2.0F, 4, 12, 4),
                new BoxSpec.Cube("leg_r", "leg_r", 16, 0, -4.0F, 0.0F, -2.0F, 4, 12, 4),
                new BoxSpec.Cube("body", "", 32, 0, -4.0F, 12.0F, -2.0F, 8, 12, 4),
                new BoxSpec.Cube("breast", "", 56, 0, -4.0F, 16.0F, 2.0F, 8, 7, 1),
                new BoxSpec.Cube("arm_l", "arm_l", 74, 0, 4.0F, 12.0F, -2.0F, 3, 12, 4),
                new BoxSpec.Cube("arm_r", "arm_r", 88, 0, -7.0F, 12.0F, -2.0F, 3, 12, 4),
                new BoxSpec.Cube("shaft", "", 102, 0, -9.0F, 0.0F, 1.0F, 2, 36, 2),
                new BoxSpec.Cube("point", "", 110, 0, -9.0F, 36.0F, 1.0F, 2, 5, 2),
                new BoxSpec.Cube("head", "head", 118, 0, -4.0F, 24.0F, -4.0F, 8, 8, 8),
                new BoxSpec.Cube("helm", "head", 150, 0, -5.0F, 30.0F, -5.0F, 10, 3, 10),
                new BoxSpec.Cube("eye", "head", 190, 0, -3.0F, 28.0F, 4.0F, 2, 1, 1),
                new BoxSpec.Cube("eye", "head", 196, 0, 1.0F, 28.0F, 4.0F, 2, 1, 1))),
            false, 40, Map.ofEntries(), new double[][] {}, ""),
        new OwnedSpec("militia_crossbowman", "guard", 0.6F, 1.95F, 34.0D, 6.0D, 3.0D, 0.3D, 18.0D, 50, false, "minecraft:crit", "minecraft:bread", 2.6D,
            List.of(Act.a("damage", 7.0D, "owner"), Act.a("sound", "minecraft:item.crossbow.shoot", 1.0D, 1.0D)),
            new BoxSpec(256, 16, List.of(
                new BoxSpec.Cube("leg_l", "leg_l", 0, 0, 0.0F, 0.0F, -2.0F, 4, 12, 4),
                new BoxSpec.Cube("leg_r", "leg_r", 16, 0, -4.0F, 0.0F, -2.0F, 4, 12, 4),
                new BoxSpec.Cube("body", "", 32, 0, -4.0F, 12.0F, -2.0F, 8, 12, 4),
                new BoxSpec.Cube("arm_l", "arm_l", 56, 0, 4.0F, 12.0F, -2.0F, 3, 12, 4),
                new BoxSpec.Cube("arm_r", "arm_r", 70, 0, -7.0F, 12.0F, -2.0F, 3, 12, 4),
                new BoxSpec.Cube("stock", "", 84, 0, -2.0F, 17.0F, 2.0F, 3, 3, 10),
                new BoxSpec.Cube("bow", "", 110, 0, -7.0F, 18.0F, 9.0F, 13, 1, 2),
                new BoxSpec.Cube("head", "head", 140, 0, -4.0F, 24.0F, -4.0F, 8, 8, 8),
                new BoxSpec.Cube("cap", "head", 172, 0, -5.0F, 30.0F, -5.0F, 10, 3, 10),
                new BoxSpec.Cube("eye", "head", 212, 0, -3.0F, 28.0F, 4.0F, 2, 1, 1),
                new BoxSpec.Cube("eye", "head", 218, 0, 1.0F, 28.0F, 4.0F, 2, 1, 1))),
            false, 40, Map.ofEntries(), new double[][] {}, ""),
        new OwnedSpec("swivel_gun", "gun", 1.0F, 1.0F, 1.0D, 0.0D, 0.0D, 0.0D, 16.0D, 0, false, "", "minecraft:iron_ingot", 2.6D,
            List.of(),
            null,
            false, 60, Map.ofEntries(Map.entry("createevenmorerecipes:swivel_shot", new OwnedSpec.Ammo(3.0D, "minecraft:explosion", List.of(Act.a("damage", 14.0D, "owner"), Act.a("knock", "away", 1.0D))))), new double[][] {{3, 0, 3, 13, 2, 13}, {6, 2, 6, 10, 9, 10}, {5, 9, 0, 11, 15, 12}, {4, 10, 11, 12, 14, 14}}, ""));

    private GeneratedOwned() {
    }
}
