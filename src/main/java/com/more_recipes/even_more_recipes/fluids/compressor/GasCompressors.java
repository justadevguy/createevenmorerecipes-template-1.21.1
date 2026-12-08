package com.more_recipes.even_more_recipes.fluids.compressor;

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

/** Fluid Expansion F6a, S11: the Gas Compressor and its recipe type {@code gas_compressing}. */
public final class GasCompressors {

    /** Create's standard processing JSON, in {@code recipe/gas_compressing/}. */
    public static final WorkshopRecipeType COMPRESSING = WorkshopRecipeType.create("gas_compressing", GasCompressingRecipe::new);

    public static final Machine<GasCompressorBlock, GasCompressorBlockEntity> COMPRESSOR = WorkshopMachines.register(
        "gas_compressor", GasCompressorBlock::new, (type, pos, state) -> new GasCompressorBlockEntity(type, pos, state),
        WorkshopMachines.properties(MapColor.COLOR_GRAY));

    static {
        WorkshopMachines.armPoint("gas_compressor", COMPRESSOR.block());
    }

    private GasCompressors() {}

    public static void init() {}

    /** In {@code enqueueWork}: 8 SU per RPM and the Workshop machine Display Source. */
    public static void commonSetup() {
        WorkshopMachines.stress(COMPRESSOR.block(), GasCompressorBlockEntity.STRESS_IMPACT, false);
        DisplaySource.BY_BLOCK.add(COMPRESSOR.block().get(), Workshop.MACHINE_DISPLAY_SOURCE.get());
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        WorkshopMachineBlockEntity.registerCapabilities(event, COMPRESSOR.type().get());
    }

    public static List<ItemStack> tabItems() {
        return List.of(COMPRESSOR.stack());
    }
}
