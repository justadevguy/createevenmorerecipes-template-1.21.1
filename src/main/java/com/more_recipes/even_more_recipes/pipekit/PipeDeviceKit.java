package com.more_recipes.even_more_recipes.pipekit;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

import com.more_recipes.even_more_recipes.util.BlockKit;
import com.more_recipes.even_more_recipes.util.DisplayKit;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.simibubi.create.api.behaviour.display.DisplaySource;
import net.minecraft.world.level.material.MapColor;

/** Inline pipe devices, one {@code PipeDeviceKit.device(id, PipeDeviceSpec...)} line each (tools/tables/pipe_devices_table.py writes them). */
public final class PipeDeviceKit {

    static final String KEY = "createevenmorerecipes.pipe_kit.";

    /** What a Display Link on any of them shows. */
    public static final Supplier<DisplaySource> DISPLAY = DisplayKit.source("pipe_kit", PipeDeviceBlockEntity.class,
        DisplayKit.mode("flow", PipeDeviceBlockEntity::flowLines), DisplayKit.mode("tank", PipeDeviceBlockEntity::tankLines));

    private PipeDeviceKit() {}

    /** The device and, if wanted, its Compressed version (4x the rate and dose). */
    public static void device(String id, PipeDeviceSpec spec, boolean compressed, MapColor colour) {
        register(id, spec, false, colour);
        if (compressed)
            register("compressed_" + id, spec, true, colour);
    }

    private static void register(String id, PipeDeviceSpec spec, boolean compressed, MapColor colour) {
        List<BlockKit<PipeDeviceBlock, PipeDeviceBlockEntity>> self = new ArrayList<>(1);
        self.add(BlockKit.block(id, props -> new PipeDeviceBlock(props, spec, compressed, () -> self.get(0).type()),
                WorkshopMachines.properties(colour).strength(3f, 6f).requiresCorrectToolForDrops())
            .entity(PipeDeviceBlockEntity::new).fluids(PipeDeviceBlockEntity::fluidHandler).display(DISPLAY).tab());
    }

    /** From the mod constructor, also with an empty table: {@link #DISPLAY} must register in time. */
    public static void init() {
        GeneratedPipeDevices.init();
    }
}
