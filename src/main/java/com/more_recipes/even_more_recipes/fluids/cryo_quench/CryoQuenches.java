package com.more_recipes.even_more_recipes.fluids.cryo_quench;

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

/** Holder of the Cryo-Quench Chamber, Compressed Cryo-Quench Chamber, and {@code cryo_quenching} recipe type. */
public final class CryoQuenches {

    public static final WorkshopRecipeType CRYO_QUENCHING =
        WorkshopRecipeType.create("cryo_quenching", CryoQuenchingRecipe::new);

    public static final Machine<CryoQuenchBlock, CryoQuenchBlockEntity> CHAMBER =
        WorkshopMachines.register("cryo_quench_chamber",
            props -> new CryoQuenchBlock(props, false),
            (type, pos, state) -> new CryoQuenchBlockEntity(type, pos, state, false),
            WorkshopMachines.properties(MapColor.ICE));

    public static final Machine<CryoQuenchBlock, CryoQuenchBlockEntity> COMPRESSED_CHAMBER =
        WorkshopMachines.register("compressed_cryo_quench_chamber",
            props -> new CryoQuenchBlock(props, true),
            (type, pos, state) -> new CryoQuenchBlockEntity(type, pos, state, true),
            WorkshopMachines.properties(MapColor.ICE));

    static {
        WorkshopMachines.armPoint("cryo_quench_chamber", CHAMBER.block());
        WorkshopMachines.armPoint("compressed_cryo_quench_chamber", COMPRESSED_CHAMBER.block());
    }

    private CryoQuenches() {}

    public static void init() {}

    public static void commonSetup() {
        WorkshopMachines.stress(CHAMBER.block(), CryoQuenchBlockEntity.STRESS_IMPACT, false);
        WorkshopMachines.stress(COMPRESSED_CHAMBER.block(), CryoQuenchBlockEntity.STRESS_IMPACT, true);
        DisplaySource.BY_BLOCK.add(CHAMBER.block().get(), Workshop.MACHINE_DISPLAY_SOURCE.get());
        DisplaySource.BY_BLOCK.add(COMPRESSED_CHAMBER.block().get(), Workshop.MACHINE_DISPLAY_SOURCE.get());
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        WorkshopMachineBlockEntity.registerCapabilities(event, CHAMBER.type().get());
        WorkshopMachineBlockEntity.registerCapabilities(event, COMPRESSED_CHAMBER.type().get());
    }

    public static List<ItemStack> tabItems() {
        return List.of(CHAMBER.stack(), COMPRESSED_CHAMBER.stack());
    }
}
