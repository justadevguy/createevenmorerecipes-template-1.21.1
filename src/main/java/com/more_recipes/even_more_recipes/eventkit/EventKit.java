package com.more_recipes.even_more_recipes.eventkit;

import com.more_recipes.even_more_recipes.util.BlockKit;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

/** Registers the event blocks of tools/tables/events_table.py (GeneratedEvents). */
public final class EventKit {
    public static final Map<String, BlockKit<EventBlock, EventBlockEntity>> BLOCKS = new LinkedHashMap<>();

    static {
        for (GeneratedEvents.Entry entry : GeneratedEvents.EVENTS) {
            EventSpec spec = entry.spec();
            BlockBehaviour.Properties props = BlockBehaviour.Properties.of().mapColor(MapColor.STONE)
                .sound(SoundType.METAL).noOcclusion().strength(entry.breakable() ? 4 : 50, 1200);
            if (!entry.breakable())
                props.noLootTable();
            double[] b = entry.box();
            BLOCKS.put(spec.id(), BlockKit.block(spec.id(),
                    p -> new EventBlock(p, spec, Block.box(b[0], b[1], b[2], b[3], b[4], b[5])), props)
                .entity(EventBlockEntity::new).tab());
        }
    }

    private EventKit() {
    }

    public static void init() {
    }
}
