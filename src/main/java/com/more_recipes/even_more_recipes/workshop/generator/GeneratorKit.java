package com.more_recipes.even_more_recipes.workshop.generator;

import com.more_recipes.even_more_recipes.util.BlockKit;
import com.more_recipes.even_more_recipes.util.DisplayKit;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.api.stress.BlockStressValues;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.world.level.material.MapColor;

/**
 * Generators from one line each ({@code tools/tables/generators_table.py}): a plain and a Compressed block that burn items or a
 * fluid, or run on heat. Stress capacity, fuel and tank hooks, goggles, comparator, creative tab and shaft come with it.
 */
public final class GeneratorKit {

    public record Entry(BlockKit<GeneratorBlock, GeneratorBlockEntity> kit, GeneratorSpec spec, int factor) {}

    /** What a Display Link on any of them shows. */
    public static final Supplier<DisplaySource> DISPLAY = DisplayKit.source("generator_kit", GeneratorBlockEntity.class,
        DisplayKit.mode("status", be -> List.of(DisplayKit.running(be.isRunning()))),
        DisplayKit.mode("speed", be -> List.of(DisplayKit.rpm(be.getGeneratedSpeed()))),
        DisplayKit.mode("fuel", GeneratorBlockEntity::fuelLines));

    private static final List<Entry> ALL = new ArrayList<>();

    private GeneratorKit() {}

    /** From the mod constructor: registers {@link #DISPLAY} in time also when the table has no engine yet. */
    public static void init() {}

    /** Registers {@code id} and {@code compressed_<id>}. */
    public static void generator(String id, GeneratorSpec spec, MapColor colour) {
        register(id, spec, false, colour);
        register("compressed_" + id, spec, true, colour);
    }

    private static void register(String id, GeneratorSpec spec, boolean compressed, MapColor colour) {
        List<BlockKit<GeneratorBlock, GeneratorBlockEntity>> self = new ArrayList<>(1);
        BlockKit<GeneratorBlock, GeneratorBlockEntity> kit = BlockKit.block(id,
                props -> new GeneratorBlock(props, spec, compressed, () -> self.get(0).type()),
                WorkshopMachines.properties(colour).strength(4f, 8f).requiresCorrectToolForDrops()
                    .lightLevel(state -> state.getValue(GeneratorBlock.LIT) ? 7 : 0))
            .entity(GeneratorBlockEntity::new).items(be -> be.itemHandler()).fluids(be -> be.fluidHandler()).display(DISPLAY).tab();
        self.add(kit);
        ALL.add(new Entry(kit, spec, compressed ? GeneratorSpec.COMPRESSED_FACTOR : 1));
    }

    public static List<Entry> all() {
        return Collections.unmodifiableList(ALL);
    }

    public static void commonSetup() {
        for (Entry entry : ALL) {
            GeneratorSpec spec = entry.spec();
            BlockStressValues.CAPACITIES.register(entry.kit().block().get(), () -> spec.capacity() * entry.factor());
            BlockStressValues.RPM.register(entry.kit().block().get(), new BlockStressValues.GeneratedRpm(
                spec.rpm() * (spec.heat() ? GeneratorSpec.SUPERHEATED_FACTOR : 1), spec.source() != GeneratorSpec.Source.NONE));
        }
    }
}
