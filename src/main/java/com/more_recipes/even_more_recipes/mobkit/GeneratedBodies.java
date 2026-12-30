package com.more_recipes.even_more_recipes.mobkit;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Written by tools/tables/gen_enemies.py from enemies_table.py; do not edit. */
public final class GeneratedBodies {
    public static final Map<String, BodySpec> BODIES = new HashMap<>();

    static {
        Map<String, BodySpec> map = BODIES;
        map.put("siege_ram", new BodySpec(2.2F, 2.0F, 0.0D, 1.1F, 0.6F,
            new BoxSpec(256, 256, List.of(
                new BoxSpec.Cube("wheel", "", 0, 0, 13.0F, 0.0F, 8.0F, 5, 12, 12),
                new BoxSpec.Cube("wheel", "", 34, 0, -18.0F, 0.0F, 8.0F, 5, 12, 12),
                new BoxSpec.Cube("wheel", "", 68, 0, 13.0F, 0.0F, -20.0F, 5, 12, 12),
                new BoxSpec.Cube("wheel", "", 102, 0, -18.0F, 0.0F, -20.0F, 5, 12, 12),
                new BoxSpec.Cube("frame", "", 136, 0, 9.0F, 8.0F, -22.0F, 4, 4, 44),
                new BoxSpec.Cube("frame", "", 0, 48, -13.0F, 8.0F, -22.0F, 4, 4, 44),
                new BoxSpec.Cube("post", "", 96, 48, 10.0F, 12.0F, 14.0F, 3, 18, 3),
                new BoxSpec.Cube("post", "", 108, 48, -13.0F, 12.0F, 14.0F, 3, 18, 3),
                new BoxSpec.Cube("post", "", 120, 48, 10.0F, 12.0F, -18.0F, 3, 18, 3),
                new BoxSpec.Cube("post", "", 132, 48, -13.0F, 12.0F, -18.0F, 3, 18, 3),
                new BoxSpec.Cube("roof", "", 0, 96, -16.0F, 30.0F, -22.0F, 32, 4, 42),
                new BoxSpec.Cube("beam", "bob", 148, 96, -4.0F, 15.0F, -20.0F, 8, 8, 42),
                new BoxSpec.Cube("head", "bob", 0, 146, -7.0F, 12.0F, 22.0F, 14, 14, 10),
                new BoxSpec.Cube("crew", "", 48, 146, -6.0F, 14.0F, -26.0F, 12, 14, 4))),
            List.of(new BodySpec.Part(0.0D, 1.2D, 1.7D, 0.9F, 0.9F, 60.0F, "attack", List.of("head"), List.of(), "createevenmorerecipes.body.siege_ram.0"),
                new BodySpec.Part(0.0D, 1.3D, -1.6D, 0.8F, 0.9F, 40.0F, "summon", List.of("crew"), List.of(), "createevenmorerecipes.body.siege_ram.1"))));
        map.put("field_catapult", new BodySpec(2.0F, 1.6F, 0.0D, 1.0F, 0.7F,
            new BoxSpec(256, 128, List.of(
                new BoxSpec.Cube("wheel", "", 0, 0, 12.0F, 0.0F, 7.0F, 4, 11, 11),
                new BoxSpec.Cube("wheel", "", 30, 0, -16.0F, 0.0F, 7.0F, 4, 11, 11),
                new BoxSpec.Cube("wheel", "", 60, 0, 12.0F, 0.0F, -18.0F, 4, 11, 11),
                new BoxSpec.Cube("wheel", "", 90, 0, -16.0F, 0.0F, -18.0F, 4, 11, 11),
                new BoxSpec.Cube("frame", "", 120, 0, -12.0F, 7.0F, -20.0F, 24, 5, 38),
                new BoxSpec.Cube("post", "", 0, 43, 7.0F, 12.0F, 2.0F, 3, 16, 4),
                new BoxSpec.Cube("post", "", 14, 43, -10.0F, 12.0F, 2.0F, 3, 16, 4),
                new BoxSpec.Cube("axle", "", 28, 43, -10.0F, 24.0F, 3.0F, 20, 3, 3),
                new BoxSpec.Cube("arm", "bob", 74, 43, -2.0F, 22.0F, -16.0F, 4, 4, 32),
                new BoxSpec.Cube("cup", "bob", 146, 43, -6.0F, 24.0F, -24.0F, 12, 4, 10),
                new BoxSpec.Cube("shot", "bob", 190, 43, -4.0F, 28.0F, -23.0F, 8, 8, 8),
                new BoxSpec.Cube("weight", "", 0, 79, -6.0F, 14.0F, 12.0F, 12, 12, 8))),
            List.of(new BodySpec.Part(0.0D, 1.8D, -1.2D, 0.9F, 0.9F, 45.0F, "attack", List.of("cup", "shot", "arm"), List.of(), "createevenmorerecipes.body.field_catapult.0"))));
        map.put("warband_warlord", new BodySpec(2.2F, 3.4F, 0.0D, 1.1F, 0.65F,
            new BoxSpec(256, 256, List.of(
                new BoxSpec.Cube("foreleg", "leg_l", 0, 0, 7.0F, 0.0F, 9.0F, 8, 16, 8),
                new BoxSpec.Cube("foreleg", "leg_r", 32, 0, -15.0F, 0.0F, 9.0F, 8, 16, 8),
                new BoxSpec.Cube("hindleg", "leg_r", 64, 0, 7.0F, 0.0F, -18.0F, 8, 16, 8),
                new BoxSpec.Cube("hindleg", "leg_l", 96, 0, -15.0F, 0.0F, -18.0F, 8, 16, 8),
                new BoxSpec.Cube("body", "", 128, 0, -13.0F, 14.0F, -20.0F, 26, 18, 38),
                new BoxSpec.Cube("barding", "", 0, 56, -14.0F, 24.0F, -12.0F, 28, 9, 22),
                new BoxSpec.Cube("head", "head", 100, 56, -9.0F, 16.0F, 18.0F, 18, 16, 14),
                new BoxSpec.Cube("tusk", "head", 164, 56, 8.0F, 14.0F, 28.0F, 3, 8, 8),
                new BoxSpec.Cube("tusk", "head", 186, 56, -11.0F, 14.0F, 28.0F, 3, 8, 8),
                new BoxSpec.Cube("eye", "head", 208, 56, 4.0F, 26.0F, 32.0F, 3, 2, 1),
                new BoxSpec.Cube("eye", "head", 216, 56, -7.0F, 26.0F, 32.0F, 3, 2, 1),
                new BoxSpec.Cube("saddle", "", 0, 87, -9.0F, 32.0F, -10.0F, 18, 4, 18),
                new BoxSpec.Cube("torso", "", 72, 87, -6.0F, 36.0F, -6.0F, 12, 14, 8),
                new BoxSpec.Cube("rider", "head", 112, 87, -4.0F, 50.0F, -5.0F, 8, 8, 8),
                new BoxSpec.Cube("crown", "head", 144, 87, -5.0F, 57.0F, -6.0F, 10, 3, 10),
                new BoxSpec.Cube("arm", "arm_l", 184, 87, 6.0F, 36.0F, -5.0F, 4, 14, 5),
                new BoxSpec.Cube("arm", "arm_r", 202, 87, -10.0F, 36.0F, -5.0F, 4, 14, 5),
                new BoxSpec.Cube("pole", "", 220, 87, -1.0F, 32.0F, -20.0F, 2, 36, 2),
                new BoxSpec.Cube("flag", "", 0, 125, -10.0F, 52.0F, -20.0F, 20, 14, 1))),
            List.of(new BodySpec.Part(0.0D, 3.6D, -1.2D, 1.0F, 1.0F, 60.0F, "summon", List.of("pole", "flag"), List.of(), "createevenmorerecipes.body.warband_warlord.0"),
                new BodySpec.Part(0.0D, 1.3D, 1.9D, 1.2F, 0.8F, 80.0F, "leap", List.of("tusk"), List.of(), "createevenmorerecipes.body.warband_warlord.1"))));
    }

    private GeneratedBodies() {
    }
}
