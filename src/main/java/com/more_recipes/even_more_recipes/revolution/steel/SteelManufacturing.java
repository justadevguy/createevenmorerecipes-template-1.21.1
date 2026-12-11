package com.more_recipes.even_more_recipes.revolution.steel;

import java.util.List;

import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.Machine;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/**
 * Holder for Stage R3 Steel manufacturing machines.
 */
public final class SteelManufacturing {

    public static final Machine<ContinuousCasterBlock, ContinuousCasterBlockEntity> CONTINUOUS_CASTER =
        WorkshopMachines.register("continuous_caster", ContinuousCasterBlock::new, ContinuousCasterBlockEntity::new,
            WorkshopMachines.properties(MapColor.COLOR_LIGHT_GRAY));

    public static final Machine<CncMillBlock, CncMillBlockEntity> CNC_MILL =
        WorkshopMachines.register("cnc_mill", CncMillBlock::new, CncMillBlockEntity::new,
            WorkshopMachines.properties(MapColor.COLOR_LIGHT_GRAY));

    public static final Machine<PlasmaCutterBlock, PlasmaCutterBlockEntity> PLASMA_CUTTER =
        WorkshopMachines.register("plasma_cutter", PlasmaCutterBlock::new, PlasmaCutterBlockEntity::new,
            WorkshopMachines.properties(MapColor.COLOR_LIGHT_GRAY));

    public static final Machine<WeldingStationBlock, WeldingStationBlockEntity> WELDING_STATION =
        WorkshopMachines.register("welding_station", WeldingStationBlock::new, WeldingStationBlockEntity::new,
            WorkshopMachines.properties(MapColor.COLOR_LIGHT_GRAY));

    private SteelManufacturing() {}

    public static void init() {}

    public static void commonSetup() {
        WorkshopMachines.stress(CONTINUOUS_CASTER.block(), ContinuousCasterBlockEntity.STRESS_IMPACT, false);
        WorkshopMachines.stress(CNC_MILL.block(), CncMillBlockEntity.STRESS_IMPACT, false);
        WorkshopMachines.stress(PLASMA_CUTTER.block(), PlasmaCutterBlockEntity.STRESS_IMPACT, false);
        WorkshopMachines.stress(WELDING_STATION.block(), WeldingStationBlockEntity.STRESS_IMPACT, false);
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, CONTINUOUS_CASTER.type().get(), ContinuousCasterBlockEntity::getFluidHandler);
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, CONTINUOUS_CASTER.type().get(), ContinuousCasterBlockEntity::getItemHandler);
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, CNC_MILL.type().get(), CncMillBlockEntity::getItemHandler);
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, PLASMA_CUTTER.type().get(), PlasmaCutterBlockEntity::getItemHandler);
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, PLASMA_CUTTER.type().get(), PlasmaCutterBlockEntity::getFluidHandler);
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, WELDING_STATION.type().get(), WeldingStationBlockEntity::getItemHandler);
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, WELDING_STATION.type().get(), WeldingStationBlockEntity::getFluidHandler);
    }

    public static List<ItemStack> tabItems() {
        return List.of(
            CONTINUOUS_CASTER.stack(),
            CNC_MILL.stack(),
            PLASMA_CUTTER.stack(),
            WELDING_STATION.stack()
        );
    }
}
