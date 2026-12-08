package com.more_recipes.even_more_recipes.fluids.vulcanizer;

import java.util.List;

import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.Machine;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopRecipeType;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/** Fluid Expansion B8: the Vulcanizer and its recipe type {@code createevenmorerecipes:vulcanizing}. */
public final class Vulcanizers {

    /** Create's standard processing JSON, in {@code recipe/vulcanizing/}. */
    public static final WorkshopRecipeType VULCANIZING = WorkshopRecipeType.create("vulcanizing", VulcanizingRecipe::new);

    public static final Machine<VulcanizerBlock, VulcanizerBlockEntity> VULCANIZER = WorkshopMachines.register("vulcanizer",
        props -> new VulcanizerBlock(props, false),
        (type, pos, state) -> new VulcanizerBlockEntity(type, pos, state, false),
        WorkshopMachines.properties(MapColor.COLOR_ORANGE));

    static {
        WorkshopMachines.armPoint("vulcanizer", VULCANIZER.block());
    }

    private Vulcanizers() {}

    /** Called from {@code FluidExpansion.init()}: loading the class registers everything above. */
    public static void init() {}

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        BlockEntityType<VulcanizerBlockEntity> type = VULCANIZER.type().get();
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, type, (be, side) -> be.fluidHandler());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, type, (be, side) -> be.itemHandler());
    }

    public static List<ItemStack> tabItems() {
        return List.of(VULCANIZER.stack());
    }
}
