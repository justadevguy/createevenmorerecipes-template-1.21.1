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
        map.put("drill_crawler", new BodySpec(1.1F, 0.9F, 0.0D, 0.6F, 0.6F,
            new BoxSpec(256, 32, List.of(
                new BoxSpec.Cube("tread", "", 0, 0, -10.0F, 0.0F, -8.0F, 4, 5, 16),
                new BoxSpec.Cube("tread", "", 40, 0, 6.0F, 0.0F, -8.0F, 4, 5, 16),
                new BoxSpec.Cube("hull", "", 80, 0, -6.0F, 3.0F, -7.0F, 12, 8, 12),
                new BoxSpec.Cube("eye", "", 128, 0, -4.0F, 8.0F, 5.0F, 8, 2, 1),
                new BoxSpec.Cube("drill", "roll", 146, 0, -4.0F, 3.0F, 5.0F, 8, 5, 3),
                new BoxSpec.Cube("drill", "roll", 168, 0, -3.0F, 3.0F, 8.0F, 6, 4, 3),
                new BoxSpec.Cube("drill", "roll", 186, 0, -1.0F, 4.0F, 11.0F, 2, 2, 4),
                new BoxSpec.Cube("engine", "", 198, 0, -4.0F, 11.0F, -6.0F, 8, 4, 6),
                new BoxSpec.Cube("engine", "", 226, 0, -2.0F, 15.0F, -4.0F, 3, 3, 3))),
            List.of(new BodySpec.Part(0.0D, 0.35D, 0.7D, 0.6F, 0.5F, 16.0F, "attack", List.of("drill"), List.of("createevenmorerecipes:salvaged_drill_bit"), "createevenmorerecipes.body.drill_crawler.0"),
                new BodySpec.Part(0.0D, 0.85D, -0.2D, 0.6F, 0.45F, 14.0F, "", List.of("engine"), List.of("createevenmorerecipes:salvaged_gearbox"), "createevenmorerecipes.body.drill_crawler.1"))));
        map.put("drowned_harbourmaster", new BodySpec(1.4F, 3.0F, 0.0D, 1.0F, 0.3F,
            new BoxSpec(256, 128, List.of(
                new BoxSpec.Cube("leg_l", "leg_l", 0, 0, 2.0F, 0.0F, -3.0F, 6, 18, 6),
                new BoxSpec.Cube("leg_r", "leg_r", 24, 0, -8.0F, 0.0F, -3.0F, 6, 18, 6),
                new BoxSpec.Cube("coat", "", 48, 0, -10.0F, 16.0F, -5.0F, 20, 20, 10),
                new BoxSpec.Cube("belt", "", 108, 0, -11.0F, 22.0F, -6.0F, 22, 3, 12),
                new BoxSpec.Cube("collar", "", 176, 0, -8.0F, 36.0F, -5.0F, 16, 3, 10),
                new BoxSpec.Cube("head", "head", 0, 30, -6.0F, 39.0F, -6.0F, 12, 10, 12),
                new BoxSpec.Cube("eye_l", "head", 48, 30, 2.0F, 44.0F, 6.0F, 2, 2, 1),
                new BoxSpec.Cube("eye_r", "head", 54, 30, -4.0F, 44.0F, 6.0F, 2, 2, 1),
                new BoxSpec.Cube("brim", "head", 60, 30, -9.0F, 48.0F, -8.0F, 18, 2, 16),
                new BoxSpec.Cube("cap", "head", 128, 30, -6.0F, 50.0F, -6.0F, 12, 5, 12),
                new BoxSpec.Cube("badge", "head", 176, 30, -2.0F, 51.0F, 6.0F, 4, 3, 1),
                new BoxSpec.Cube("arm_l", "arm_l", 186, 30, 10.0F, 20.0F, -3.0F, 6, 16, 6),
                new BoxSpec.Cube("arm_r", "arm_r", 210, 30, -16.0F, 20.0F, -3.0F, 6, 16, 6),
                new BoxSpec.Cube("lantern", "arm_l", 0, 52, 11.0F, 12.0F, -1.0F, 6, 8, 6),
                new BoxSpec.Cube("lantern_cage", "arm_l", 24, 52, 10.0F, 19.0F, -2.0F, 8, 2, 8),
                new BoxSpec.Cube("shaft", "arm_r", 56, 52, -15.0F, 2.0F, 1.0F, 4, 30, 4),
                new BoxSpec.Cube("flukes", "arm_r", 72, 52, -21.0F, 2.0F, 1.0F, 16, 4, 4),
                new BoxSpec.Cube("barb_l", "arm_r", 112, 52, -6.0F, 4.0F, 1.0F, 3, 6, 4),
                new BoxSpec.Cube("barb_r", "arm_r", 126, 52, -21.0F, 4.0F, 1.0F, 3, 6, 4))),
            List.of(new BodySpec.Part(0.9D, 1.0D, 0.1D, 0.6F, 0.7F, 60.0F, "summon", List.of("lantern", "lantern_cage"), List.of(), "createevenmorerecipes.body.drowned_harbourmaster.0"),
                new BodySpec.Part(-1.0D, 0.2D, 0.2D, 0.9F, 0.9F, 90.0F, "hook", List.of("shaft", "flukes", "barb_l", "barb_r"), List.of(), "createevenmorerecipes.body.drowned_harbourmaster.1"))));
        map.put("borer", new BodySpec(2.8F, 2.2F, 0.0D, 1.8F, 0.35F,
            new BoxSpec(256, 256, List.of(
                new BoxSpec.Cube("tread_l", "", 0, 0, 14.0F, 0.0F, -20.0F, 8, 12, 40),
                new BoxSpec.Cube("tread_r", "", 96, 0, -22.0F, 0.0F, -20.0F, 8, 12, 40),
                new BoxSpec.Cube("hull", "", 0, 52, -15.0F, 8.0F, -18.0F, 30, 20, 34),
                new BoxSpec.Cube("cab", "", 128, 52, -8.0F, 28.0F, -16.0F, 16, 8, 12),
                new BoxSpec.Cube("eye", "", 184, 52, -6.0F, 31.0F, -4.0F, 12, 2, 1),
                new BoxSpec.Cube("drill", "roll", 0, 106, -11.0F, 6.0F, 16.0F, 22, 22, 6),
                new BoxSpec.Cube("drill", "roll", 56, 106, -8.0F, 9.0F, 22.0F, 16, 16, 6),
                new BoxSpec.Cube("drill", "roll", 100, 106, -5.0F, 12.0F, 28.0F, 10, 10, 6),
                new BoxSpec.Cube("drill", "roll", 132, 106, -2.0F, 15.0F, 34.0F, 4, 4, 6),
                new BoxSpec.Cube("plate_l", "", 152, 106, 15.0F, 10.0F, -14.0F, 4, 18, 28),
                new BoxSpec.Cube("plate_r", "", 0, 152, -19.0F, 10.0F, -14.0F, 4, 18, 28),
                new BoxSpec.Cube("plate_back", "", 64, 152, -13.0F, 12.0F, -22.0F, 26, 14, 4),
                new BoxSpec.Cube("engine", "", 124, 152, -7.0F, 28.0F, -2.0F, 14, 8, 14),
                new BoxSpec.Cube("engine", "", 180, 152, -2.0F, 36.0F, 2.0F, 4, 6, 4))),
            List.of(new BodySpec.Part(0.0D, 0.4D, 1.8D, 1.3F, 1.3F, 80.0F, "burrow", List.of("drill"), List.of("createevenmorerecipes:salvaged_drill_bit"), "createevenmorerecipes.body.borer.0"),
                new BodySpec.Part(1.3D, 0.7D, 0.0D, 0.6F, 1.1F, 55.0F, "", List.of("plate_l"), List.of(), "createevenmorerecipes.body.borer.1"),
                new BodySpec.Part(-1.3D, 0.7D, 0.0D, 0.6F, 1.1F, 55.0F, "", List.of("plate_r"), List.of(), "createevenmorerecipes.body.borer.2"),
                new BodySpec.Part(0.0D, 0.8D, -1.4D, 1.5F, 0.9F, 55.0F, "", List.of("plate_back"), List.of(), "createevenmorerecipes.body.borer.3"),
                new BodySpec.Part(0.0D, 1.8D, 0.3D, 0.9F, 0.7F, 60.0F, "summon", List.of("engine"), List.of("createevenmorerecipes:salvaged_gearbox"), "createevenmorerecipes.body.borer.4"))));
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
