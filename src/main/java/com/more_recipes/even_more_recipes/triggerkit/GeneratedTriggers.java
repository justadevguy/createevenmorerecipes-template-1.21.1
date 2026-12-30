package com.more_recipes.even_more_recipes.triggerkit;

import com.more_recipes.even_more_recipes.acts.Act;
import java.util.List;
import net.minecraft.world.level.block.SoundType;

/** Written by tools/tables/gen_triggers.py from triggers_table.py; do not edit. */
final class GeneratedTriggers {
    static final List<TriggerSpec> TRIGGERS = List.of(
        new TriggerSpec("magisters_lectern", TriggerSpec.When.USE, "createevenmorerecipes:magister_writ", 0.0, 16.0, 60, 600, false, 0, 0, false, 7,
            List.of(Act.a("say", "createevenmorerecipes.trigger.magisters_lectern.say0"), Act.a("sound", "minecraft:entity.evoker.prepare_summon", 2.0D, 0.6D), Act.a("particles", "minecraft:witch", 60)), List.of(Act.a("summon", "createevenmorerecipes:court_magister", 1)), List.of(), List.of(),
            null, 0.0D, 0.0D, true, SoundType.STONE, 3.0F, 6.0F, true, new double[][] {{2, 0, 2, 14, 3, 14}, {6, 3, 6, 10, 12, 10}, {1, 12, 3, 15, 15, 13}},
            "player", "solid", 0.0D, false, 0),
        new TriggerSpec("legion_mine", TriggerSpec.When.STEP, "", 0.0, 3.0, 0, 20, true, 0, 0, false, 0,
            List.of(), List.of(Act.a("explode", 1.2D), Act.a("blocks", "createevenmorerecipes:legion_mine", "minecraft:air", 0)), List.of(), List.of(),
            null, 0.0D, 0.0D, false, SoundType.METAL, 0.5F, 0.5F, false, new double[][] {{4, 0, 4, 12, 2, 12}, {6, 2, 6, 10, 3, 10}},
            "player", "solid", 0.0D, false, 0),
        new TriggerSpec("rite_altar", TriggerSpec.When.NEAR, "", 20.0, 20.0, 0, 80, false, 0, 0, false, 10,
            List.of(), List.of(Act.a("allies", "#createevenmorerecipes:court", "minecraft:strength", 6, 0, 16), Act.a("allies", "#createevenmorerecipes:court", "minecraft:resistance", 6, 0, 16), Act.a("particles", "minecraft:witch", 12)), List.of(), List.of(),
            null, 0.0D, 0.0D, false, SoundType.STONE, 6.0F, 8.0F, false, new double[][] {{1, 0, 1, 15, 4, 15}, {4, 4, 4, 12, 10, 12}, {2, 10, 2, 14, 13, 14}, {6, 13, 6, 10, 16, 10}},
            "player", "solid", 0.0D, false, 0),
        new TriggerSpec("hex_rune", TriggerSpec.When.USE, "", 0.0, 14.0, 0, 20, false, 0, 12, true, 0,
            List.of(), List.of(Act.a("sound", "minecraft:block.enchantment_table.use", 1.0D, 0.7D)), List.of(Act.a("say", "createevenmorerecipes.trigger.hex_rune.say0"), Act.a("sound", "minecraft:block.iron_door.open", 2.0D, 0.6D), Act.a("blocks", "minecraft:dark_oak_fence", "minecraft:air", 16)), List.of(Act.a("say", "createevenmorerecipes.trigger.hex_rune.say1"), Act.a("sound", "minecraft:entity.evoker.prepare_attack"), Act.a("summon", "minecraft:vex", 2)),
            null, 0.0D, 0.0D, false, SoundType.STONE, 50.0F, 1200.0F, false, new double[][] {{3, 0, 3, 13, 3, 13}, {5, 3, 5, 11, 11, 11}},
            "player", "solid", 0.0D, false, 0),
        new TriggerSpec("vex_latch", TriggerSpec.When.NEAR, "", 4.0, 4.0, 0, 20, true, 0, 0, false, 0,
            List.of(), List.of(Act.a("sound", "minecraft:entity.vex.charge", 1.5D, 0.8D), Act.a("summon", "minecraft:vex", 3)), List.of(), List.of(),
            null, 0.0D, 0.0D, false, SoundType.METAL, 50.0F, 1200.0F, false, new double[][] {{6, 0, 6, 10, 8, 10}},
            "player", "solid", 0.0D, false, 0),
        new TriggerSpec("bone_pile", TriggerSpec.When.STEP, "", 0.0, 6.0, 0, 20, true, 0, 0, false, 0,
            List.of(), List.of(Act.a("sound", "minecraft:entity.skeleton.death", 1.0D, 0.5D), Act.a("particles", "minecraft:poof", 20), Act.a("summon", "createevenmorerecipes:dug_up_soldier", 2)), List.of(), List.of(),
            null, 0.0D, 0.0D, false, SoundType.STONE, 50.0F, 1200.0F, false, new double[][] {{1, 0, 1, 15, 3, 15}},
            "player", "solid", 0.0D, false, 0),
        new TriggerSpec("captive_latch", TriggerSpec.When.USE, "", 0.0, 8.0, 0, 20, true, 0, 0, false, 0,
            List.of(), List.of(Act.a("sound", "minecraft:block.iron_door.open", 1.0D, 1.0D), Act.a("blocks", "minecraft:iron_bars", "minecraft:air", 2), Act.a("say", "createevenmorerecipes.trigger.captive_latch.say0"), Act.a("summon", "minecraft:villager", 1), Act.a("advancement", "court/liberator")), List.of(), List.of(),
            null, 0.0D, 0.0D, false, SoundType.METAL, 50.0F, 1200.0F, false, new double[][] {{5, 0, 5, 11, 2, 11}, {7, 2, 7, 9, 9, 9}},
            "player", "solid", 0.0D, false, 0),
        new TriggerSpec("allay_latch", TriggerSpec.When.USE, "", 0.0, 8.0, 0, 20, true, 0, 0, false, 0,
            List.of(), List.of(Act.a("sound", "minecraft:block.iron_door.open", 1.0D, 1.0D), Act.a("blocks", "minecraft:iron_bars", "minecraft:air", 2), Act.a("say", "createevenmorerecipes.trigger.allay_latch.say0"), Act.a("summon", "minecraft:allay", 1), Act.a("advancement", "court/liberator")), List.of(), List.of(),
            null, 0.0D, 0.0D, false, SoundType.METAL, 50.0F, 1200.0F, false, new double[][] {{5, 0, 5, 11, 2, 11}, {7, 2, 7, 9, 9, 9}},
            "player", "solid", 0.0D, false, 0),
        new TriggerSpec("village_alarm_bell", TriggerSpec.When.NEAR, "", 8.0, 8.0, 0, 120, false, 40, 0, false, 0,
            List.of(), List.of(Act.a("siege_warning")), List.of(), List.of(),
            null, 0.0D, 0.0D, false, SoundType.METAL, 3.0F, 6.0F, true, new double[][] {{2, 0, 7, 4, 14, 9}, {12, 0, 7, 14, 14, 9}, {2, 14, 7, 14, 16, 9}, {5, 6, 5, 11, 12, 11}, {4, 5, 4, 12, 7, 12}, {7, 12, 7, 9, 14, 9}},
            "player", "solid", 0.0D, true, 0),
        new TriggerSpec("captain_standard", TriggerSpec.When.USE, "", 0.0, 16.0, 40, 20, true, 0, 0, false, 0,
            List.of(Act.a("say", "createevenmorerecipes.trigger.captain_standard.say0"), Act.a("sound", "minecraft:entity.pillager.celebrate", 2.0D, 0.7D)), List.of(Act.a("summon", "createevenmorerecipes:warband_captain", 1)), List.of(), List.of(),
            null, 0.0D, 0.0D, false, SoundType.STONE, 50.0F, 1200.0F, false, new double[][] {{6, 0, 6, 10, 2, 10}, {7, 2, 7, 9, 16, 9}, {3, 9, 7, 13, 15, 9}},
            "player", "solid", 0.0D, false, 0),
        new TriggerSpec("war_table", TriggerSpec.When.USE, "", 0.0, 8.0, 0, 12000, false, 0, 0, false, 0,
            List.of(), List.of(Act.a("say", "createevenmorerecipes.trigger.war_table.say0"), Act.a("sound", "minecraft:ui.cartography_table.take_result", 1.0D, 1.0D), Act.a("loot", "createevenmorerecipes:ruins/camp_map")), List.of(), List.of(),
            null, 0.0D, 0.0D, false, SoundType.STONE, 50.0F, 1200.0F, false, new double[][] {{1, 0, 1, 3, 10, 3}, {13, 0, 1, 15, 10, 3}, {1, 0, 13, 3, 10, 15}, {13, 0, 13, 15, 10, 15}, {0, 10, 0, 16, 12, 16}, {2, 12, 3, 14, 13, 13}},
            "player", "solid", 0.0D, false, 0),
        new TriggerSpec("prisoner_latch", TriggerSpec.When.USE, "", 0.0, 8.0, 0, 20, true, 0, 0, false, 0,
            List.of(), List.of(Act.a("sound", "minecraft:block.iron_door.open", 1.0D, 1.0D), Act.a("blocks", "minecraft:iron_bars", "minecraft:air", 2), Act.a("say", "createevenmorerecipes.trigger.prisoner_latch.say0"), Act.a("summon", "minecraft:villager", 1), Act.a("effect", "minecraft:hero_of_the_village", 600, 0), Act.a("advancement", "village_siege/liberator")), List.of(), List.of(),
            null, 0.0D, 0.0D, false, SoundType.METAL, 50.0F, 1200.0F, false, new double[][] {{5, 0, 5, 11, 2, 11}, {7, 2, 7, 9, 9, 9}},
            "player", "solid", 0.0D, false, 0));

    private GeneratedTriggers() {
    }
}
