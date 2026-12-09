package com.more_recipes.even_more_recipes.fluids.electrolyzer;

import java.util.List;

import com.more_recipes.even_more_recipes.workshop.Workshop;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.Machine;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopRecipeType;
import com.simibubi.create.api.behaviour.display.DisplaySource;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/** Holder of the Electrolyzer (Fluid Expansion F5a): the {@code electrolyzing} recipe type and the machine. */
public final class Electrolyzers {

    public static final WorkshopRecipeType ELECTROLYZING =
        WorkshopRecipeType.create("electrolyzing", ElectrolyzingRecipe::new);

    public static final Machine<ElectrolyzerBlock, ElectrolyzerBlockEntity> ELECTROLYZER = WorkshopMachines.register(
        "electrolyzer",
        props -> new ElectrolyzerBlock(props, false),
        (type, pos, state) -> new ElectrolyzerBlockEntity(type, pos, state, false),
        WorkshopMachines.properties(MapColor.COLOR_LIGHT_GRAY));

    public static final Machine<ElectrolyzerBlock, ElectrolyzerBlockEntity> COMPRESSED_ELECTROLYZER = WorkshopMachines.register(
        "compressed_electrolyzer",
        props -> new ElectrolyzerBlock(props, true),
        (type, pos, state) -> new ElectrolyzerBlockEntity(type, pos, state, true),
        WorkshopMachines.properties(MapColor.COLOR_LIGHT_GRAY));

    static {
        WorkshopMachines.armPoint("electrolyzer", ELECTROLYZER.block());
        WorkshopMachines.armPoint("compressed_electrolyzer", COMPRESSED_ELECTROLYZER.block());
    }

    private Electrolyzers() {}

    /** Loading the class registers everything above. */
    public static void init() {}

    /** In {@code commonSetup}'s {@code enqueueWork}: 32 SU per RPM and the Workshop machine Display Source. */
    public static void commonSetup() {
        WorkshopMachines.stress(ELECTROLYZER.block(), ElectrolyzerBlockEntity.STRESS_IMPACT, false);
        DisplaySource.BY_BLOCK.add(ELECTROLYZER.block().get(), Workshop.MACHINE_DISPLAY_SOURCE.get());
        WorkshopMachines.stress(COMPRESSED_ELECTROLYZER.block(), ElectrolyzerBlockEntity.STRESS_IMPACT, true);
        DisplaySource.BY_BLOCK.add(COMPRESSED_ELECTROLYZER.block().get(), Workshop.MACHINE_DISPLAY_SOURCE.get());
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        WorkshopMachineBlockEntity.registerCapabilities(event, ELECTROLYZER.type().get());
        WorkshopMachineBlockEntity.registerCapabilities(event, COMPRESSED_ELECTROLYZER.type().get());
    }

    public static List<ItemStack> tabItems() {
        return List.of(ELECTROLYZER.stack(), COMPRESSED_ELECTROLYZER.stack());
    }
}
