package com.more_recipes.even_more_recipes.areakit;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Supplier;

import com.more_recipes.even_more_recipes.util.BlockKit;
import com.more_recipes.even_more_recipes.util.DisplayKit;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.simibubi.create.api.behaviour.display.DisplaySource;
import net.minecraft.world.level.material.MapColor;

/** Devices that work on an area, one {@code AreaKit.device(id, AreaDeviceSpec...)} line each (tools/tables/area_devices_table.py writes them). */
public final class AreaKit {

    static final String KEY = "createevenmorerecipes.area_kit.";

    /** What a Display Link on any of them shows. */
    public static final Supplier<DisplaySource> DISPLAY = DisplayKit.source("area_kit", AreaDeviceBlockEntity.class,
        DisplayKit.mode("status", AreaDeviceBlockEntity::statusLines), DisplayKit.mode("tank", AreaDeviceBlockEntity::tankLines));

    private static final List<BlockKit<AreaDeviceBlock, AreaDeviceBlockEntity>> TURNING = new ArrayList<>();

    private AreaKit() {}

    /** The device and, if wanted, its Compressed version. */
    public static void device(String id, AreaDeviceSpec spec, boolean compressed, MapColor colour) {
        register(id, spec, false, colour);
        if (compressed)
            register("compressed_" + id, spec, true, colour);
    }

    private static void register(String id, AreaDeviceSpec spec, boolean compressed, MapColor colour) {
        List<BlockKit<AreaDeviceBlock, AreaDeviceBlockEntity>> self = new ArrayList<>(1);
        self.add(BlockKit.block(id, props -> new AreaDeviceBlock(props, spec, compressed, () -> self.get(0).type()),
                WorkshopMachines.properties(colour).strength(3f, 6f).requiresCorrectToolForDrops())
            .entity(AreaDeviceBlockEntity::new).stress(spec.stress * (compressed ? 8 : 1)).fluids(AreaDeviceBlockEntity::fluidHandler)
            .display(DISPLAY).tab());
        if (spec.stress > 0)
            TURNING.add(self.get(0));
    }

    /** From the mod constructor, also with an empty table: {@link #DISPLAY} must register in time. */
    public static void init() {
        GeneratedAreaDevices.init();
    }

    /** Those with a shaft. */
    public static List<BlockKit<AreaDeviceBlock, AreaDeviceBlockEntity>> turning() {
        return Collections.unmodifiableList(TURNING);
    }
}
