package com.more_recipes.even_more_recipes.supercompressed;

import java.util.List;

import com.more_recipes.even_more_recipes.fluids3.Tiered;
import com.more_recipes.even_more_recipes.fluids4.air.Air;
import com.more_recipes.even_more_recipes.fluids4.air.GasBedBlock;
import com.more_recipes.even_more_recipes.fluids4.air.GasBedBlockEntity;
import com.more_recipes.even_more_recipes.fluids3.chem.Chem;
import com.more_recipes.even_more_recipes.fluids3.chem.OzoneGeneratorBlock;
import com.more_recipes.even_more_recipes.fluids3.chem.OzoneGeneratorBlockEntity;
import com.more_recipes.even_more_recipes.fluids3.earth.Earth;
import com.more_recipes.even_more_recipes.fluids3.earth.EarthWellBlock;
import com.more_recipes.even_more_recipes.fluids3.earth.EarthWellBlock.Kind;
import com.more_recipes.even_more_recipes.fluids3.earth.EarthWellBlockEntity;
import com.more_recipes.even_more_recipes.fluids3.earth.Water;
import com.more_recipes.even_more_recipes.fluids3.earth.water.AtmosphericWaterGeneratorBlock;
import com.more_recipes.even_more_recipes.fluids3.earth.water.AtmosphericWaterGeneratorBlockEntity;
import com.more_recipes.even_more_recipes.fluids3.power.BinaryTurbineBlockEntity;
import com.more_recipes.even_more_recipes.fluids3.power.HeatPumpBlock;
import com.more_recipes.even_more_recipes.fluids3.power.HeatPumpBlockEntity;
import com.more_recipes.even_more_recipes.fluids3.power.HydroTurbineBlockEntity;
import com.more_recipes.even_more_recipes.fluids3.power.Power;
import com.more_recipes.even_more_recipes.fluids3.power.RedoxChargerBlock;
import com.more_recipes.even_more_recipes.fluids3.power.RedoxChargerBlockEntity;
import com.more_recipes.even_more_recipes.fluids3.power.RedoxDischargerBlockEntity;
import com.more_recipes.even_more_recipes.fluids3.power.TankGeneratorBlock;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.Machine;
import com.simibubi.create.api.stress.BlockStressValues;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/**
 * Chat 4b of the Supercompressed plan: the nine Fluid Expansion III machines that have a Compressed twin (guide/systems/compressed.md,
 * "Chat 4b"). They reuse the plain machines' classes, which read their tier from the block ({@link Tiered#tier}): a Supercompressed
 * twin has {@link Tiered#SUPER_TANKS}x the plain tank (4x the Compressed one) and does {@link Tiered#SUPER_FLOW}x the work per tick
 * (3x the Compressed one: 1.5x speed times 2x batch) for 4x the Compressed stress, so it is a little less efficient than the
 * Compressed twin but takes a quarter of the space per unit of output. The Redox pair still returns 70%. Generators register
 * {@link Tiered#SUPER_FLOW}x the plain capacity; consumers' stress and Display Sources are mirrored by
 * {@link SupercompressedMachines#commonSetup()}.
 */
public final class SupercompressedMachines4b {

    private SupercompressedMachines4b() {}

    // ---- Blazesteel line (Steel-graded) ---------------------------------------------------------------------------------

    public static final Machine<TankGeneratorBlock, HydroTurbineBlockEntity> HYDRO_TURBINE =
        generator(Power.COMPRESSED_HYDRO_TURBINE.block(), "supercompressed_hydro_turbine", ParticleTypes.FALLING_WATER,
            HydroTurbineBlockEntity::new, MapColor.COLOR_LIGHT_BLUE);

    public static final Machine<TankGeneratorBlock, BinaryTurbineBlockEntity> BINARY_CYCLE_TURBINE =
        generator(Power.COMPRESSED_BINARY_TURBINE.block(), "supercompressed_binary_cycle_turbine", ParticleTypes.CLOUD,
            BinaryTurbineBlockEntity::new, MapColor.COLOR_ORANGE);

    public static final Machine<TankGeneratorBlock, RedoxDischargerBlockEntity> REDOX_DISCHARGER =
        generator(Power.COMPRESSED_REDOX_DISCHARGER.block(), "supercompressed_redox_discharger", ParticleTypes.ELECTRIC_SPARK,
            RedoxDischargerBlockEntity::new, MapColor.COLOR_PURPLE);

    public static final Machine<RedoxChargerBlock, RedoxChargerBlockEntity> REDOX_CHARGER =
        SupercompressedMachines.addNoArm(Power.COMPRESSED_REDOX_CHARGER.block(), "supercompressed_redox_charger",
            props -> new RedoxChargerBlock(props, true), RedoxChargerBlockEntity::new, Power.props(MapColor.COLOR_PURPLE),
            SupercompressedMachines4b::redoxChargerCaps);

    public static final Machine<HeatPumpBlock, HeatPumpBlockEntity> HEAT_PUMP =
        SupercompressedMachines.addNoArm(Power.COMPRESSED_HEAT_PUMP.block(), "supercompressed_heat_pump",
            props -> new HeatPumpBlock(props, true), HeatPumpBlockEntity::new, Power.props(MapColor.COLOR_CYAN),
            SupercompressedMachines4b::heatPumpCaps);

    public static final Machine<OzoneGeneratorBlock, OzoneGeneratorBlockEntity> OZONE_GENERATOR =
        SupercompressedMachines.addNoArm(Chem.COMPRESSED_OZONE_GENERATOR.block(), "supercompressed_ozone_generator",
            props -> new OzoneGeneratorBlock(props, true), OzoneGeneratorBlockEntity::new,
            WorkshopMachines.properties(MapColor.COLOR_LIGHT_BLUE).strength(5.0f, 10.0f).sound(SoundType.NETHERITE_BLOCK)
                .requiresCorrectToolForDrops(),
            SupercompressedMachines4b::ozoneCaps);

    public static final Machine<EarthWellBlock, EarthWellBlockEntity> AQUIFER_WELL =
        SupercompressedMachines.addNoArm(Earth.COMPRESSED_AQUIFER_WELL.block(), "supercompressed_aquifer_well",
            props -> new EarthWellBlock(props, Kind.AQUIFER, true), EarthWellBlockEntity::new, Earth.castIron(),
            SupercompressedMachines4b::wellCaps);

    public static final Machine<EarthWellBlock, EarthWellBlockEntity> GEOTHERMAL_WELL =
        SupercompressedMachines.addNoArm(Earth.COMPRESSED_GEOTHERMAL_WELL.block(), "supercompressed_geothermal_well",
            props -> new EarthWellBlock(props, Kind.GEOTHERMAL, true), EarthWellBlockEntity::new, Earth.castIron(),
            SupercompressedMachines4b::wellCaps);

    // ---- Titanium line (Bronze-graded) ----------------------------------------------------------------------------------

    public static final Machine<AtmosphericWaterGeneratorBlock, AtmosphericWaterGeneratorBlockEntity> ATMOSPHERIC_WATER_GENERATOR =
        SupercompressedMachines.addNoArm(Water.COMPRESSED_ATMOSPHERIC_WATER_GENERATOR.block(),
            "supercompressed_atmospheric_water_generator", props -> new AtmosphericWaterGeneratorBlock(props, true),
            AtmosphericWaterGeneratorBlockEntity::new, WorkshopMachines.properties(MapColor.GOLD).strength(4.0f, 8.0f),
            SupercompressedMachines4b::waterCaps);

    // ---- Fluid Expansion IV (chat 5): the Compressed gas beds, Blazesteel line (Steel-graded) --------------------------------

    public static final Machine<GasBedBlock, GasBedBlockEntity> AIR_PREPURIFIER =
        SupercompressedMachines.addNoArm(Air.COMPRESSED_PREPURIFIER.block(), "supercompressed_air_prepurifier",
            props -> new GasBedBlock(props, GasBedBlockEntity.Kind.PREPURIFIER, true), GasBedBlockEntity::new, Air.prepurifierProps(),
            SupercompressedMachines4b::gasBedCaps);

    public static final Machine<GasBedBlock, GasBedBlockEntity> NOBLE_GAS_ADSORBER =
        SupercompressedMachines.addNoArm(Air.COMPRESSED_ADSORBER.block(), "supercompressed_noble_gas_adsorber",
            props -> new GasBedBlock(props, GasBedBlockEntity.Kind.ADSORBER, true), GasBedBlockEntity::new, Air.adsorberProps(),
            SupercompressedMachines4b::gasBedCaps);

    /** A Supercompressed tank generator: the same block as the Compressed twin; the block answers its own type through {@code typeOf}. */
    @SuppressWarnings("unchecked")
    private static <BE extends com.more_recipes.even_more_recipes.fluids3.power.TankGeneratorBlockEntity> Machine<TankGeneratorBlock, BE> generator(
            java.util.function.Supplier<? extends net.minecraft.world.level.block.Block> compressed, String id, SimpleParticleType particle,
            WorkshopMachines.BlockEntityFactory<BE> factory, MapColor colour) {
        Machine<TankGeneratorBlock, BE>[] self = new Machine[1];
        self[0] = SupercompressedMachines.addNoArm(compressed, id,
            props -> new TankGeneratorBlock(props, particle, () -> self[0].type().get(), true), factory,
            Power.props(colour), SupercompressedMachines4b::generatorCaps);
        return self[0];
    }

    private static void generatorCaps(RegisterCapabilitiesEvent event, BlockEntityType<? extends com.more_recipes.even_more_recipes.fluids3.power.TankGeneratorBlockEntity> type) {
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, type, (be, side) -> be.fluidHandler());
    }

    private static void gasBedCaps(RegisterCapabilitiesEvent event, BlockEntityType<GasBedBlockEntity> type) {
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, type, (be, side) -> be.fluidHandler());
    }

    private static void redoxChargerCaps(RegisterCapabilitiesEvent event, BlockEntityType<RedoxChargerBlockEntity> type) {
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, type, (be, side) -> be.fluidHandler());
    }

    private static void heatPumpCaps(RegisterCapabilitiesEvent event, BlockEntityType<HeatPumpBlockEntity> type) {
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, type, (be, side) -> be.fluidHandler());
    }

    private static void ozoneCaps(RegisterCapabilitiesEvent event, BlockEntityType<OzoneGeneratorBlockEntity> type) {
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, type, (be, side) -> be.fluidHandler());
    }

    private static void wellCaps(RegisterCapabilitiesEvent event, BlockEntityType<EarthWellBlockEntity> type) {
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, type, (be, side) -> be.fluidHandler());
    }

    private static void waterCaps(RegisterCapabilitiesEvent event, BlockEntityType<AtmosphericWaterGeneratorBlockEntity> type) {
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, type, (be, side) -> be.fluidHandler());
    }

    /** Loads this class so its entries register (called by {@link SupercompressedMachines#init()}). */
    public static void init() {}

    /** Inside enqueueWork, after {@link SupercompressedMachines#commonSetup()}: the generators' stress capacity and speed. */
    public static void commonSetup() {
        generatorStress(HYDRO_TURBINE, HydroTurbineBlockEntity.CAPACITY, HydroTurbineBlockEntity.RPM);
        generatorStress(BINARY_CYCLE_TURBINE, BinaryTurbineBlockEntity.CAPACITY, BinaryTurbineBlockEntity.RPM);
        generatorStress(REDOX_DISCHARGER, RedoxDischargerBlockEntity.CAPACITY, RedoxDischargerBlockEntity.RPM);
    }

    private static void generatorStress(Machine<TankGeneratorBlock, ?> machine, double capacity, int rpm) {
        double scaled = capacity * Tiered.SUPER_FLOW;
        BlockStressValues.CAPACITIES.register(machine.block().get(), () -> scaled);
        BlockStressValues.RPM.register(machine.block().get(), new BlockStressValues.GeneratedRpm(rpm, true));
    }

    /** The eleven machines, for the client and JEI hooks. */
    public static List<Machine<?, ?>> all() {
        return List.of(HYDRO_TURBINE, BINARY_CYCLE_TURBINE, REDOX_DISCHARGER, REDOX_CHARGER, HEAT_PUMP, OZONE_GENERATOR,
            AQUIFER_WELL, GEOTHERMAL_WELL, ATMOSPHERIC_WATER_GENERATOR, AIR_PREPURIFIER, NOBLE_GAS_ADSORBER);
    }
}
