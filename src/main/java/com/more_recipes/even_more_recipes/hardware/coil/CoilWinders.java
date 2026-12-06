package com.more_recipes.even_more_recipes.hardware.coil;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.workshop.Workshop;
import com.more_recipes.even_more_recipes.workshop.machine.MachineLayout;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.Machine;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopRecipeType;
import com.simibubi.create.api.behaviour.display.DisplaySource;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/**
 * Coil Winder machines (the Coil Winder tiers: wire and spring coiling): the Coil Winder and the Compressed Coil Winder
 * and the recipe type {@code coiling}. Layout, stress and speed constants live here so the Parallel and Routed tiers
 * can reuse {@link CoilWinderBlockEntity}. See {@code guide/systems/hardware-notes/coil_winder.md}.
 */
public final class CoilWinders {

    public static final WorkshopRecipeType COILING = WorkshopRecipeType.create("coiling", CoilingRecipe::new);

    /** Stress per RPM (Compressed x8). */
    public static final double STRESS_IMPACT = 8;
    public static final int INPUT_SLOTS = 4;
    public static final int OUTPUT_SLOTS = 6;
    public static final MachineLayout LAYOUT = MachineLayout.items(INPUT_SLOTS, OUTPUT_SLOTS);
    public static final MachineLayout COMPRESSED_LAYOUT = LAYOUT.compressed();

    public static final Machine<CoilWinderBlock, CoilWinderBlockEntity> COIL_WINDER = WorkshopMachines.register("coil_winder",
        props -> new CoilWinderBlock(props, false, () -> CoilWinders.COIL_WINDER.type().get()),
        (type, pos, state) -> new CoilWinderBlockEntity(type, pos, state, false),
        WorkshopMachines.properties(MapColor.COLOR_ORANGE));
    public static final Machine<CoilWinderBlock, CoilWinderBlockEntity> COMPRESSED_COIL_WINDER = WorkshopMachines.register(
        "compressed_coil_winder",
        props -> new CoilWinderBlock(props, true, () -> CoilWinders.COMPRESSED_COIL_WINDER.type().get()),
        (type, pos, state) -> new CoilWinderBlockEntity(type, pos, state, true),
        WorkshopMachines.properties(MapColor.COLOR_BROWN));

    static {
        WorkshopMachines.armPoint("coil_winder", COIL_WINDER.block());
        WorkshopMachines.armPoint("compressed_coil_winder", COMPRESSED_COIL_WINDER.block());
    }

    private CoilWinders() {}

    /** Loading the class registers everything above. */
    public static void init() {}

    public static void register(IEventBus modEventBus) {}

    /** In {@code commonSetup}'s {@code enqueueWork}: stress and the Workshop machine Display Source. */
    public static void commonSetup() {
        WorkshopMachines.stress(COIL_WINDER.block(), STRESS_IMPACT, false);
        WorkshopMachines.stress(COMPRESSED_COIL_WINDER.block(), STRESS_IMPACT, true);
        DisplaySource.BY_BLOCK.add(COIL_WINDER.block().get(), Workshop.MACHINE_DISPLAY_SOURCE.get());
        DisplaySource.BY_BLOCK.add(COMPRESSED_COIL_WINDER.block().get(), Workshop.MACHINE_DISPLAY_SOURCE.get());
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        WorkshopMachineBlockEntity.registerCapabilities(event, COIL_WINDER.type().get());
        WorkshopMachineBlockEntity.registerCapabilities(event, COMPRESSED_COIL_WINDER.type().get());
    }

    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        items.add(COIL_WINDER.stack());
        items.add(COMPRESSED_COIL_WINDER.stack());
        return items;
    }
}
