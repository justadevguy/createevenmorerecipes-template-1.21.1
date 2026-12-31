package com.more_recipes.even_more_recipes.triggerkit;

import com.more_recipes.even_more_recipes.util.BlockKit;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

/** Registers the trigger blocks of tools/tables/triggers_table.py (GeneratedTriggers). */
public final class TriggerKit {
    public static final Map<String, BlockKit<TriggerBlock, TriggerBlockEntity>> BLOCKS = new LinkedHashMap<>();

    static {
        for (TriggerSpec spec : GeneratedTriggers.TRIGGERS) {
            BlockBehaviour.Properties props = BlockBehaviour.Properties.of().mapColor(MapColor.STONE)
                .strength(spec.hardness(), spec.resistance()).sound(spec.sound()).noOcclusion()
                .lightLevel(state -> state.getValue(TriggerBlock.ON) ? spec.light() : 0);
            if (!spec.breakable())
                props.noLootTable();
            BLOCKS.put(spec.id(), BlockKit.block(spec.id(), p -> new TriggerBlock(p, spec), props)
                .entity(TriggerBlockEntity::new).tab());
        }
    }

    private TriggerKit() {
    }

    public static void init() {
    }
}
