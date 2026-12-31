package com.more_recipes.even_more_recipes.fluids3.power;

import java.util.List;
import java.util.function.BiConsumer;

import com.more_recipes.even_more_recipes.fluids3.Tiered;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.Machine;
import com.simibubi.create.api.stress.BlockStressValues;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/**
 * Fluid Expansion III chat 3, Power and Thermal: three fluid-driven generators (the Hydro Turbine, the Binary-Cycle Turbine and
 * the Redox Discharger, all {@link TankGeneratorBlockEntity}), the Redox Charger (the Redox Flow Battery's other half) and the
 * Heat Pump. See {@code guide/systems/fluid-expansion-3.md}.
 */
public final class Power {

    public static BlockBehaviour.Properties props(MapColor colour) {
        return WorkshopMachines.properties(colour).strength(4.0f, 8.0f).sound(SoundType.NETHERITE_BLOCK).requiresCorrectToolForDrops();
    }

    // name, block entity, particle, colour, compressed: one row per generator, the Compressed twin has the same classes.
    public static final Machine<TankGeneratorBlock, HydroTurbineBlockEntity> HYDRO_TURBINE = hydro("hydro_turbine", false);
    public static final Machine<TankGeneratorBlock, HydroTurbineBlockEntity> COMPRESSED_HYDRO_TURBINE = hydro("compressed_hydro_turbine", true);
    public static final Machine<TankGeneratorBlock, BinaryTurbineBlockEntity> BINARY_TURBINE = binary("binary_cycle_turbine", false);
    public static final Machine<TankGeneratorBlock, BinaryTurbineBlockEntity> COMPRESSED_BINARY_TURBINE = binary("compressed_binary_cycle_turbine", true);
    public static final Machine<TankGeneratorBlock, RedoxDischargerBlockEntity> REDOX_DISCHARGER = discharger("redox_discharger", false);
    public static final Machine<TankGeneratorBlock, RedoxDischargerBlockEntity> COMPRESSED_REDOX_DISCHARGER = discharger("compressed_redox_discharger", true);
    public static final Machine<RedoxChargerBlock, RedoxChargerBlockEntity> REDOX_CHARGER = WorkshopMachines.register("redox_charger",
        p -> new RedoxChargerBlock(p, false), RedoxChargerBlockEntity::new, props(MapColor.COLOR_PURPLE));
    public static final Machine<RedoxChargerBlock, RedoxChargerBlockEntity> COMPRESSED_REDOX_CHARGER = WorkshopMachines.register(
        "compressed_redox_charger", p -> new RedoxChargerBlock(p, true), RedoxChargerBlockEntity::new, props(MapColor.COLOR_PURPLE));
    public static final Machine<HeatPumpBlock, HeatPumpBlockEntity> HEAT_PUMP = WorkshopMachines.register("heat_pump",
        p -> new HeatPumpBlock(p, false), HeatPumpBlockEntity::new, props(MapColor.COLOR_CYAN));
    public static final Machine<HeatPumpBlock, HeatPumpBlockEntity> COMPRESSED_HEAT_PUMP = WorkshopMachines.register("compressed_heat_pump",
        p -> new HeatPumpBlock(p, true), HeatPumpBlockEntity::new, props(MapColor.COLOR_CYAN));

    private static Machine<TankGeneratorBlock, HydroTurbineBlockEntity> hydro(String id, boolean compressed) {
        Machine<TankGeneratorBlock, HydroTurbineBlockEntity>[] self = machineHolder();
        self[0] = WorkshopMachines.register(id, p -> new TankGeneratorBlock(p, ParticleTypes.FALLING_WATER, () -> self[0].type().get(), compressed),
            HydroTurbineBlockEntity::new, props(MapColor.COLOR_LIGHT_BLUE));
        return self[0];
    }

    private static Machine<TankGeneratorBlock, BinaryTurbineBlockEntity> binary(String id, boolean compressed) {
        Machine<TankGeneratorBlock, BinaryTurbineBlockEntity>[] self = machineHolder();
        self[0] = WorkshopMachines.register(id, p -> new TankGeneratorBlock(p, ParticleTypes.CLOUD, () -> self[0].type().get(), compressed),
            BinaryTurbineBlockEntity::new, props(MapColor.COLOR_ORANGE));
        return self[0];
    }

    private static Machine<TankGeneratorBlock, RedoxDischargerBlockEntity> discharger(String id, boolean compressed) {
        Machine<TankGeneratorBlock, RedoxDischargerBlockEntity>[] self = machineHolder();
        self[0] = WorkshopMachines.register(id, p -> new TankGeneratorBlock(p, ParticleTypes.ELECTRIC_SPARK, () -> self[0].type().get(), compressed),
            RedoxDischargerBlockEntity::new, props(MapColor.COLOR_PURPLE));
        return self[0];
    }

    @SuppressWarnings("unchecked")
    private static <B extends net.minecraft.world.level.block.Block, BE extends net.minecraft.world.level.block.entity.BlockEntity> Machine<B, BE>[] machineHolder() {
        return new Machine[1];
    }

    private Power() {}

    /** Loading the class registers everything above. */
    public static void init() {}

    public static void register(IEventBus modEventBus) {}

    /** Common setup, inside {@code enqueueWork}. */
    public static void commonSetup() {
        generator(HYDRO_TURBINE, HydroTurbineBlockEntity.CAPACITY, HydroTurbineBlockEntity.RPM);
        generator(BINARY_TURBINE, BinaryTurbineBlockEntity.CAPACITY, BinaryTurbineBlockEntity.RPM);
        generator(REDOX_DISCHARGER, RedoxDischargerBlockEntity.CAPACITY, RedoxDischargerBlockEntity.RPM);
        generator(COMPRESSED_HYDRO_TURBINE, HydroTurbineBlockEntity.CAPACITY * Tiered.FACTOR, HydroTurbineBlockEntity.RPM);
        generator(COMPRESSED_BINARY_TURBINE, BinaryTurbineBlockEntity.CAPACITY * Tiered.FACTOR, BinaryTurbineBlockEntity.RPM);
        generator(COMPRESSED_REDOX_DISCHARGER, RedoxDischargerBlockEntity.CAPACITY * Tiered.FACTOR, RedoxDischargerBlockEntity.RPM);
        WorkshopMachines.stress(REDOX_CHARGER.block(), RedoxChargerBlockEntity.STRESS_IMPACT, false);
        WorkshopMachines.stress(HEAT_PUMP.block(), HeatPumpBlockEntity.STRESS_IMPACT, false);
        WorkshopMachines.stress(COMPRESSED_REDOX_CHARGER.block(), RedoxChargerBlockEntity.STRESS_IMPACT, true);
        WorkshopMachines.stress(COMPRESSED_HEAT_PUMP.block(), HeatPumpBlockEntity.STRESS_IMPACT, true);
        for (Machine<?, ?> machine : List.of(HYDRO_TURBINE, COMPRESSED_HYDRO_TURBINE, BINARY_TURBINE, COMPRESSED_BINARY_TURBINE,
            REDOX_DISCHARGER, COMPRESSED_REDOX_DISCHARGER, REDOX_CHARGER, COMPRESSED_REDOX_CHARGER, HEAT_PUMP, COMPRESSED_HEAT_PUMP))
            com.simibubi.create.api.behaviour.display.DisplaySource.BY_BLOCK.add(machine.block().get(),
                com.more_recipes.even_more_recipes.fluids3.earth.Earth.MACHINE_DISPLAY.get());
    }

    private static void generator(Machine<TankGeneratorBlock, ?> machine, double capacity, int rpm) {
        BlockStressValues.CAPACITIES.register(machine.block().get(), () -> capacity);
        BlockStressValues.RPM.register(machine.block().get(), new BlockStressValues.GeneratedRpm(rpm, true));
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, HYDRO_TURBINE.type().get(), (be, side) -> be.fluidHandler());
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, BINARY_TURBINE.type().get(), (be, side) -> be.fluidHandler());
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, REDOX_DISCHARGER.type().get(), (be, side) -> be.fluidHandler());
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, REDOX_CHARGER.type().get(), (be, side) -> be.fluidHandler());
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, HEAT_PUMP.type().get(), (be, side) -> be.fluidHandler());
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, COMPRESSED_HYDRO_TURBINE.type().get(), (be, side) -> be.fluidHandler());
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, COMPRESSED_BINARY_TURBINE.type().get(), (be, side) -> be.fluidHandler());
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, COMPRESSED_REDOX_DISCHARGER.type().get(), (be, side) -> be.fluidHandler());
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, COMPRESSED_REDOX_CHARGER.type().get(), (be, side) -> be.fluidHandler());
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, COMPRESSED_HEAT_PUMP.type().get(), (be, side) -> be.fluidHandler());
    }

    public static List<ItemStack> tabItems() {
        return List.of(HYDRO_TURBINE.stack(), BINARY_TURBINE.stack(), HEAT_PUMP.stack(), REDOX_CHARGER.stack(), REDOX_DISCHARGER.stack(),
            COMPRESSED_HYDRO_TURBINE.stack(), COMPRESSED_BINARY_TURBINE.stack(), COMPRESSED_HEAT_PUMP.stack(),
            COMPRESSED_REDOX_CHARGER.stack(), COMPRESSED_REDOX_DISCHARGER.stack());
    }

    /** JEI info pages: one per item, text key {@code createevenmorerecipes.info.fluids3.<id>}. */
    public static void registerInfo(BiConsumer<ItemStack, String> info) {
        info.accept(HYDRO_TURBINE.stack(), "hydro_turbine");
        info.accept(BINARY_TURBINE.stack(), "binary_cycle_turbine");
        info.accept(HEAT_PUMP.stack(), "heat_pump");
        info.accept(REDOX_CHARGER.stack(), "redox_charger");
        info.accept(REDOX_DISCHARGER.stack(), "redox_discharger");
        info.accept(COMPRESSED_HYDRO_TURBINE.stack(), "compressed_power");
        info.accept(COMPRESSED_BINARY_TURBINE.stack(), "compressed_power");
        info.accept(COMPRESSED_HEAT_PUMP.stack(), "compressed_power");
        info.accept(COMPRESSED_REDOX_CHARGER.stack(), "compressed_power");
        info.accept(COMPRESSED_REDOX_DISCHARGER.stack(), "compressed_power");
    }
}
