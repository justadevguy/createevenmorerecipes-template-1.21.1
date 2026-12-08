package com.more_recipes.even_more_recipes.fluids.fermentation;

import java.util.List;

import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.Machine;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopRecipeType;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/** Fluid Expansion B2 (F3a): the Fermentation Vat and its recipe type {@code createevenmorerecipes:fermenting}. */
public final class FermentationVats {

    public static final WorkshopRecipeType FERMENTING = WorkshopRecipeType.create("fermenting", FermentingRecipe::new);

    public static final Machine<FermentationVatBlock, FermentationVatBlockEntity> VAT = WorkshopMachines.register(
        "fermentation_vat", FermentationVatBlock::new,
        (type, pos, state) -> new FermentationVatBlockEntity(type, pos, state),
        WorkshopMachines.properties(MapColor.COLOR_BROWN));

    public static final Machine<FermentationVatBlock, FermentationVatBlockEntity> COMPRESSED_VAT = WorkshopMachines.register(
        "compressed_fermentation_vat", props -> new FermentationVatBlock(props, true),
        (type, pos, state) -> new FermentationVatBlockEntity(type, pos, state, true),
        WorkshopMachines.properties(MapColor.COLOR_BROWN));

    static {
        WorkshopMachines.armPoint("fermentation_vat", VAT.block());
        WorkshopMachines.armPoint("compressed_fermentation_vat", COMPRESSED_VAT.block());
    }

    private FermentationVats() {}

    /** Loading the class registers everything above. */
    public static void init() {}

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, VAT.type().get(), (be, side) -> be.fluidHandler());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, VAT.type().get(), (be, side) -> be.itemHandler());
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, COMPRESSED_VAT.type().get(), (be, side) -> be.fluidHandler());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, COMPRESSED_VAT.type().get(), (be, side) -> be.itemHandler());
    }

    public static List<ItemStack> tabItems() {
        return List.of(VAT.stack(), COMPRESSED_VAT.stack());
    }
}
