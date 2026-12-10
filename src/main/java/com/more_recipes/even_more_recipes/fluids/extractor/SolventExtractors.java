package com.more_recipes.even_more_recipes.fluids.extractor;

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

/** Holder of the Solvent Extractor, Compressed Solvent Extractor, and {@code solvent_extracting} recipe type. */
public final class SolventExtractors {

    public static final WorkshopRecipeType SOLVENT_EXTRACTING =
        WorkshopRecipeType.create("solvent_extracting", SolventExtractingRecipe::new);

    public static final Machine<SolventExtractorBlock, SolventExtractorBlockEntity> EXTRACTOR =
        WorkshopMachines.register("solvent_extractor",
            props -> new SolventExtractorBlock(props, false),
            (type, pos, state) -> new SolventExtractorBlockEntity(type, pos, state, false),
            WorkshopMachines.properties(MapColor.COLOR_BROWN));

    public static final Machine<SolventExtractorBlock, SolventExtractorBlockEntity> COMPRESSED_EXTRACTOR =
        WorkshopMachines.register("compressed_solvent_extractor",
            props -> new SolventExtractorBlock(props, true),
            (type, pos, state) -> new SolventExtractorBlockEntity(type, pos, state, true),
            WorkshopMachines.properties(MapColor.COLOR_BROWN));

    static {
        WorkshopMachines.armPoint("solvent_extractor", EXTRACTOR.block());
        WorkshopMachines.armPoint("compressed_solvent_extractor", COMPRESSED_EXTRACTOR.block());
    }

    private SolventExtractors() {}

    public static void init() {}

    public static void commonSetup() {
        WorkshopMachines.stress(EXTRACTOR.block(), SolventExtractorBlockEntity.STRESS_IMPACT, false);
        WorkshopMachines.stress(COMPRESSED_EXTRACTOR.block(), SolventExtractorBlockEntity.STRESS_IMPACT, true);
        DisplaySource.BY_BLOCK.add(EXTRACTOR.block().get(), Workshop.MACHINE_DISPLAY_SOURCE.get());
        DisplaySource.BY_BLOCK.add(COMPRESSED_EXTRACTOR.block().get(), Workshop.MACHINE_DISPLAY_SOURCE.get());
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        WorkshopMachineBlockEntity.registerCapabilities(event, EXTRACTOR.type().get());
        WorkshopMachineBlockEntity.registerCapabilities(event, COMPRESSED_EXTRACTOR.type().get());
    }

    public static List<ItemStack> tabItems() {
        return List.of(EXTRACTOR.stack(), COMPRESSED_EXTRACTOR.stack());
    }
}
