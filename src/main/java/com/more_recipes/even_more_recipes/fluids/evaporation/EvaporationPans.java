package com.more_recipes.even_more_recipes.fluids.evaporation;

import java.util.List;

import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.Machine;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopRecipeType;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/** Fluid Expansion B3 (F3a): the Evaporation Pan and its recipe type {@code createevenmorerecipes:evaporating}. */
public final class EvaporationPans {

    public static final WorkshopRecipeType EVAPORATING = WorkshopRecipeType.create("evaporating", EvaporatingRecipe::new);

    public static final Machine<EvaporationPanBlock, EvaporationPanBlockEntity> PAN = WorkshopMachines.register(
        "evaporation_pan", EvaporationPanBlock::new,
        (type, pos, state) -> new EvaporationPanBlockEntity(type, pos, state),
        WorkshopMachines.properties(MapColor.COLOR_ORANGE).strength(2.5f, 5f));

    static {
        WorkshopMachines.armPoint("evaporation_pan", PAN.block());
    }

    private EvaporationPans() {}

    /** Loading the class registers everything above. */
    public static void init() {}

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, PAN.type().get(), (be, side) -> be.fluidHandler());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, PAN.type().get(), (be, side) -> be.itemHandler());
    }

    public static List<ItemStack> tabItems() {
        return List.of(PAN.stack());
    }
}
