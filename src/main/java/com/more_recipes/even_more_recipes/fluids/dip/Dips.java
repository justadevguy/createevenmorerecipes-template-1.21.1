package com.more_recipes.even_more_recipes.fluids.dip;

import java.util.List;

import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.Machine;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopRecipeType;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/** Fluid Expansion B7: the Dip Tank and its recipe type {@code createevenmorerecipes:dipping}. */
public final class Dips {

    /** Create's standard processing JSON, in {@code recipe/dipping/}. */
    public static final WorkshopRecipeType DIPPING = WorkshopRecipeType.create("dipping", DippingRecipe::new);

    public static final Machine<DipTankBlock, DipTankBlockEntity> TANK = WorkshopMachines.register("dip_tank",
        props -> new DipTankBlock(props, false),
        (type, pos, state) -> new DipTankBlockEntity(type, pos, state, false),
        WorkshopMachines.properties(MapColor.COLOR_ORANGE));

    public static final Machine<DipTankBlock, DipTankBlockEntity> COMPRESSED_TANK = WorkshopMachines.register(
        "compressed_dip_tank",
        props -> new DipTankBlock(props, true),
        (type, pos, state) -> new DipTankBlockEntity(type, pos, state, true),
        WorkshopMachines.properties(MapColor.COLOR_ORANGE));

    static {
        WorkshopMachines.armPoint("dip_tank", TANK.block());
        WorkshopMachines.armPoint("compressed_dip_tank", COMPRESSED_TANK.block());
    }

    private Dips() {}

    /** Called from {@code FluidExpansion.init()}: loading the class registers everything above. */
    public static void init() {}

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        BlockEntityType<DipTankBlockEntity> type = TANK.type().get();
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, type, (be, side) -> be.fluidHandler());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, type, (be, side) -> be.itemHandler(side));
        BlockEntityType<DipTankBlockEntity> compressed = COMPRESSED_TANK.type().get();
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, compressed, (be, side) -> be.fluidHandler());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, compressed, (be, side) -> be.itemHandler(side));
    }

    public static List<ItemStack> tabItems() {
        return List.of(TANK.stack(), COMPRESSED_TANK.stack());
    }
}
