package com.more_recipes.even_more_recipes.fluids.settling;

import java.util.List;

import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.Machine;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopRecipeType;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/** Fluid Expansion B5: the Settling Tank and its recipe type {@code createevenmorerecipes:settling}. */
public final class Settling {

    /** Create's standard processing JSON, in {@code recipe/settling/}. */
    public static final WorkshopRecipeType SETTLING = WorkshopRecipeType.create("settling", SettlingRecipe::new);

    public static final Machine<SettlingTankBlock, SettlingTankBlockEntity> TANK = WorkshopMachines.register("settling_tank",
        props -> new SettlingTankBlock(props, false),
        (type, pos, state) -> new SettlingTankBlockEntity(type, pos, state, false),
        WorkshopMachines.properties(MapColor.COLOR_ORANGE));

    static {
        // The arm takes the Oil Sludge out of the output slot.
        WorkshopMachines.armPoint("settling_tank", TANK.block());
    }

    private Settling() {}

    /** Called from {@code FluidExpansion.init()}: loading the class registers everything above. */
    public static void init() {}

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        BlockEntityType<SettlingTankBlockEntity> type = TANK.type().get();
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, type, (be, side) -> be.fluidHandler());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, type, (be, side) -> be.itemHandler());
    }

    public static List<ItemStack> tabItems() {
        return List.of(TANK.stack());
    }
}
