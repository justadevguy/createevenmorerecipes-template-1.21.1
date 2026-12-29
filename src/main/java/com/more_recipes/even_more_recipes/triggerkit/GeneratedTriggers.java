package com.more_recipes.even_more_recipes.triggerkit;

import com.more_recipes.even_more_recipes.acts.Act;
import java.util.List;
import net.minecraft.world.level.block.SoundType;

/** Written by tools/tables/gen_triggers.py from triggers_table.py; do not edit. */
final class GeneratedTriggers {
    static final List<TriggerSpec> TRIGGERS = List.of(
        new TriggerSpec("magisters_lectern", TriggerSpec.When.USE, "createevenmorerecipes:magister_writ", 0.0, 16.0, 60, 600, false, 0, 0, false, 7,
            List.of(Act.a("say", "createevenmorerecipes.trigger.magisters_lectern.say0"), Act.a("sound", "minecraft:entity.evoker.prepare_summon", 2.0D, 0.6D), Act.a("particles", "minecraft:witch", 60)), List.of(Act.a("summon", "createevenmorerecipes:court_magister", 1)), List.of(), List.of(),
            null, 0.0D, 0.0D, true, SoundType.STONE, 3.0F, 6.0F, true, new double[][] {{2, 0, 2, 14, 3, 14}, {6, 3, 6, 10, 12, 10}, {1, 12, 3, 15, 15, 13}}),
        new TriggerSpec("legion_mine", TriggerSpec.When.STEP, "", 0.0, 3.0, 0, 20, true, 0, 0, false, 0,
            List.of(), List.of(Act.a("explode", 1.2D), Act.a("blocks", "createevenmorerecipes:legion_mine", "minecraft:air", 0)), List.of(), List.of(),
            null, 0.0D, 0.0D, false, SoundType.METAL, 0.5F, 0.5F, false, new double[][] {{4, 0, 4, 12, 2, 12}, {6, 2, 6, 10, 3, 10}}));

    private GeneratedTriggers() {
    }
}
