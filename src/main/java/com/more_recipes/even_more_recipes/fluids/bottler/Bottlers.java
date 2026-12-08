package com.more_recipes.even_more_recipes.fluids.bottler;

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

/** Fluid Expansion B10: the Bottling Machine. */
public final class Bottlers {

    /** Never has data pack recipes (see {@link BottlingRecipe}); the type exists because the Workshop base needs one. */
    public static final WorkshopRecipeType BOTTLING = WorkshopRecipeType.create("bottling", BottlingRecipe::new);

    public static final Machine<BottlerBlock, BottlerBlockEntity> BOTTLER = WorkshopMachines.register("bottling_machine",
        BottlerBlock::new, (type, pos, state) -> new BottlerBlockEntity(type, pos, state),
        WorkshopMachines.properties(MapColor.COLOR_ORANGE));

    static {
        WorkshopMachines.armPoint("bottling_machine", BOTTLER.block());
    }

    private Bottlers() {}

    public static void init() {}

    /** In {@code commonSetup}'s {@code enqueueWork}: 8 SU per RPM and the Workshop machine Display Source. */
    public static void commonSetup() {
        WorkshopMachines.stress(BOTTLER.block(), BottlerBlockEntity.STRESS_IMPACT, false);
        DisplaySource.BY_BLOCK.add(BOTTLER.block().get(), Workshop.MACHINE_DISPLAY_SOURCE.get());
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        WorkshopMachineBlockEntity.registerCapabilities(event, BOTTLER.type().get());
    }

    public static List<ItemStack> tabItems() {
        return List.of(BOTTLER.stack());
    }
}
