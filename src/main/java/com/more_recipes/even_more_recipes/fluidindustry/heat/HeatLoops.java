package com.more_recipes.even_more_recipes.fluidindustry.heat;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.fluids.ExpansionFluid;
import com.more_recipes.even_more_recipes.fluids.ExpansionFluids;
import com.more_recipes.even_more_recipes.workshop.Workshop;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.Machine;
import com.simibubi.create.api.behaviour.display.DisplaySource;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Fluid and Industry chat 3, Cast Iron heat loops: a Thermal Oil Heater turns Thermal Oil hot over a heater, pipes carry
 * it, a Heat Jacket under a machine gives the heat back and returns the cooled oil. See
 * {@code guide/systems/fluid-industry.md}.
 */
public final class HeatLoops {

    public static final ExpansionFluid THERMAL_OIL = ExpansionFluids.def("thermal_oil:OILY:A8701C:V1");
    public static final ExpansionFluid HOT_THERMAL_OIL = ExpansionFluids.def("hot_thermal_oil:OILY:D8641A:H,K520");
    public static final ExpansionFluid SCALDING_THERMAL_OIL =
        ExpansionFluids.def("scalding_thermal_oil:OILY:E83A1A:H,K640");

    public static final Machine<ThermalOilHeaterBlock, ThermalOilHeaterBlockEntity> HEATER =
        heater("thermal_oil_heater", false);
    public static final Machine<ThermalOilHeaterBlock, ThermalOilHeaterBlockEntity> COMPRESSED_HEATER =
        heater("compressed_thermal_oil_heater", true);

    public static final Machine<HeatJacketBlock, HeatJacketBlockEntity> HEAT_JACKET = WorkshopMachines.register(
        "heat_jacket", HeatJacketBlock::new, HeatJacketBlockEntity::new,
        WorkshopMachines.properties(MapColor.COLOR_GRAY));

    public static final Machine<ExpansionTankBlock, ExpansionTankBlockEntity> EXPANSION_TANK = WorkshopMachines.register(
        "expansion_tank", ExpansionTankBlock::new, ExpansionTankBlockEntity::new,
        WorkshopMachines.properties(MapColor.COLOR_GRAY));

    public static final Machine<HeatMeterBlock, HeatMeterBlockEntity> HEAT_METER = WorkshopMachines.register(
        "heat_meter", HeatMeterBlock::new, HeatMeterBlockEntity::new,
        WorkshopMachines.properties(MapColor.COLOR_GRAY).noOcclusion());

    public static final DeferredItem<Item> LAGGING = CreateEvenMoreRecipes.ITEMS.register("slag_wool_lagging",
        () -> new LaggingItem(new Item.Properties()));

    public static final DeferredHolder<DisplaySource, HeatMeterDisplaySource> HEAT_METER_SOURCE =
        Workshop.DISPLAY_SOURCES.register("heat_meter", HeatMeterDisplaySource::new);

    private HeatLoops() {}

    private static Machine<ThermalOilHeaterBlock, ThermalOilHeaterBlockEntity> heater(String id, boolean compressed) {
        return WorkshopMachines.register(id, p -> new ThermalOilHeaterBlock(p, compressed),
            (type, pos, state) -> new ThermalOilHeaterBlockEntity(type, pos, state, compressed),
            WorkshopMachines.properties(compressed ? MapColor.METAL : MapColor.COLOR_GRAY));
    }

    /** Loading the class adds everything to our registers. */
    public static void init() {}

    /** Common setup, inside {@code enqueueWork}. */
    public static void commonSetup() {
        DisplaySource.BY_BLOCK.add(HEAT_METER.block().get(), HEAT_METER_SOURCE.get());
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        for (var heater : List.of(HEATER, COMPRESSED_HEATER))
            event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, heater.type().get(), (be, side) -> be.fluidHandler());
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, HEAT_JACKET.type().get(), (be, side) -> be.fluidHandler());
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, EXPANSION_TANK.type().get(), (be, side) -> be.tank);
    }

    public static List<ItemStack> tabItems() {
        return List.of(HEATER.stack(), COMPRESSED_HEATER.stack(),
            HEAT_JACKET.stack(), EXPANSION_TANK.stack(), HEAT_METER.stack(), LAGGING.toStack());
    }
}
