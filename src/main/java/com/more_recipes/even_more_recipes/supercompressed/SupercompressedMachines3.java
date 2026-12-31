package com.more_recipes.even_more_recipes.supercompressed;

import java.util.List;

import com.more_recipes.even_more_recipes.fluids.cylinder.GasCylinders;
import com.more_recipes.even_more_recipes.fluids.etcher.AcidEtcherBlock;
import com.more_recipes.even_more_recipes.fluids.etcher.AcidEtcherBlockEntity;
import com.more_recipes.even_more_recipes.fluids.etcher.AcidEtchers;
import com.more_recipes.even_more_recipes.fluids.cracker.SteamCrackerBlockEntity;
import com.more_recipes.even_more_recipes.fluids.cracker.SteamCrackers;
import com.more_recipes.even_more_recipes.fluids.hydrotreater.HydrotreaterBlockEntity;
import com.more_recipes.even_more_recipes.fluids.hydrotreater.Hydrotreaters;
import com.more_recipes.even_more_recipes.fluids.prilling.PrillingTowerBlockEntity;
import com.more_recipes.even_more_recipes.fluids.prilling.PrillingTowers;
import com.more_recipes.even_more_recipes.fluids.polymerizer.PolymerizerBlockEntity;
import com.more_recipes.even_more_recipes.fluids.polymerizer.Polymerizers;
import com.more_recipes.even_more_recipes.fluids.reactor.ReactorBlock;
import com.more_recipes.even_more_recipes.fluids.reactor.ReactorBlockEntity;
import com.more_recipes.even_more_recipes.fluids.reactor.Reactors;
import com.more_recipes.even_more_recipes.fluids.reformer.ReformerBlockEntity;
import com.more_recipes.even_more_recipes.fluids.reformer.Reformers;
import com.more_recipes.even_more_recipes.fluids.steelb.ChemBlock;
import com.more_recipes.even_more_recipes.fluids.steelb.ChemKineticBlock;
import com.more_recipes.even_more_recipes.fluids.steelb.ChemMachine;
import com.more_recipes.even_more_recipes.fluids2.algae.Algae;
import com.more_recipes.even_more_recipes.fluids2.algae.AlgaeBioreactorBlockEntity;
import com.more_recipes.even_more_recipes.fluids2.brewing.Brewing;
import com.more_recipes.even_more_recipes.fluids2.brewing.KettleBlock;
import com.more_recipes.even_more_recipes.fluids2.brewing.KettleBlockEntity;
import com.more_recipes.even_more_recipes.fluids2.dewar.DewarBlock;
import com.more_recipes.even_more_recipes.fluids2.dewar.DewarBlockEntity;
import com.more_recipes.even_more_recipes.fluids2.dewar.Dewars;
import com.more_recipes.even_more_recipes.fluids2.hydraulics.Hydraulics;
import com.more_recipes.even_more_recipes.fluids2.molder.Molding;
import com.more_recipes.even_more_recipes.fluids2.molder.MolderBlockEntity;
import com.more_recipes.even_more_recipes.fluids2.osmosis.Osmosis;
import com.more_recipes.even_more_recipes.fluids2.osmosis.OsmosisBlockEntity;
import com.more_recipes.even_more_recipes.fluids2.pharmacy.Pharmacy;
import com.more_recipes.even_more_recipes.fluids2.pharmacy.PharmacyReactorBlockEntity;
import com.more_recipes.even_more_recipes.fluids2.soulstill.SoulStillBlock;
import com.more_recipes.even_more_recipes.frontier.FrontierTier;
import com.more_recipes.even_more_recipes.frontier.horse_gin.HorseGinBlock;
import com.more_recipes.even_more_recipes.frontier.horse_gin.HorseGinBlockEntity;
import com.more_recipes.even_more_recipes.frontier.horse_gin.HorseGins;
import com.more_recipes.even_more_recipes.frontier.kettle.CopperKettleBlock;
import com.more_recipes.even_more_recipes.frontier.kettle.CopperKettleBlockEntity;
import com.more_recipes.even_more_recipes.frontier.kettle.CopperKettles;
import com.more_recipes.even_more_recipes.homestead.dairy.HomesteadDairy;
import com.more_recipes.even_more_recipes.homestead.dairy.SolarPanBlock;
import com.more_recipes.even_more_recipes.homestead.dairy.SolarPanBlockEntity;
import com.more_recipes.even_more_recipes.millworks.water.WaterTowerBlock;
import com.more_recipes.even_more_recipes.millworks.water.WaterTowerBlockEntity;
import com.more_recipes.even_more_recipes.millworks.water.WaterWorks;
import com.more_recipes.even_more_recipes.oilworks.amine.AmineTreaterBlockEntity;
import com.more_recipes.even_more_recipes.oilworks.amine.AmineTreaters;
import com.more_recipes.even_more_recipes.oilworks.blending.BlendingTankBlockEntity;
import com.more_recipes.even_more_recipes.oilworks.blending.BlendingTanks;
import com.more_recipes.even_more_recipes.oilworks.fcc.CatalyticCrackerBlockEntity;
import com.more_recipes.even_more_recipes.oilworks.fcc.CatalyticCrackers;
import com.more_recipes.even_more_recipes.ore_processing.centrifuge.CentrifugeBlock;
import com.more_recipes.even_more_recipes.ore_processing.centrifuge.CentrifugeBlockEntity;
import com.more_recipes.even_more_recipes.ore_processing.centrifuge.Centrifuges;
import com.more_recipes.even_more_recipes.ore_processing.flotation.FlotationCellBlock;
import com.more_recipes.even_more_recipes.ore_processing.flotation.FlotationCellBlockEntity;
import com.more_recipes.even_more_recipes.ore_processing.flotation.FlotationCells;
import com.more_recipes.even_more_recipes.redstone.bath.BathTiers;
import com.more_recipes.even_more_recipes.redstone.bath.StabilizingBathBlock;
import com.more_recipes.even_more_recipes.redstone.bath.StabilizingBathBlockEntity;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.Machine;
import com.simibubi.create.api.stress.BlockStressValues;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/**
 * Supercompressed machines of chat 3 (guide/systems/compressed.md): the Fluid Expansion, Oil Works and Fluids II machines,
 * ore processing, the Stabilizing Bath, the Water Tower, the Frontier generators and the Solar Pan. Same mechanism as
 * {@link SupercompressedMachines} (they share its entry list): the Compressed class is built with its Compressed flag and
 * reads the Super tier from its block ({@link WorkshopMachines#tierOf}). The Gas Cylinder and the Hydrostatic Press register
 * their Supercompressed block in their own holder (they share one block entity type with the Compressed block).
 */
public final class SupercompressedMachines3 {

    private SupercompressedMachines3() {}

    // ---- capabilities ---------------------------------------------------------------------------------------------

    static <BE extends BlockEntity & ChemMachine> void chemCaps(RegisterCapabilitiesEvent event, BlockEntityType<BE> type) {
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, type, (be, side) -> be.core().fluidHandler);
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, type, (be, side) -> be.core().itemHandler);
    }

    static void kettleCaps(RegisterCapabilitiesEvent event, BlockEntityType<? extends KettleBlockEntity> type) {
        Brewing.registerKettle(event, type);
    }

    private static void reactorCaps(RegisterCapabilitiesEvent event, BlockEntityType<ReactorBlockEntity> type) {
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, type, (be, side) -> be.fluidHandler());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, type, (be, side) -> be.itemHandler());
    }

    private static void etcherCaps(RegisterCapabilitiesEvent event, BlockEntityType<AcidEtcherBlockEntity> type) {
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, type, (be, side) -> be.fluidHandler());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, type, (be, side) -> be.itemHandler());
    }

    private static void centrifugeCaps(RegisterCapabilitiesEvent event, BlockEntityType<CentrifugeBlockEntity> type) {
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, type, (be, side) -> be.fluidHandler());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, type, (be, side) -> be.itemHandler());
    }

    private static void flotationCaps(RegisterCapabilitiesEvent event, BlockEntityType<FlotationCellBlockEntity> type) {
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, type, (be, side) -> be.fluidHandler());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, type, (be, side) -> be.itemHandler());
    }

    private static void bathCaps(RegisterCapabilitiesEvent event, BlockEntityType<StabilizingBathBlockEntity> type) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, type, (be, side) -> be.itemHandler(side));
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, type, (be, side) -> be.fluidHandler());
    }

    private static void dewarCaps(RegisterCapabilitiesEvent event, BlockEntityType<DewarBlockEntity> type) {
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, type, (be, side) -> be.fluidHandler());
    }

    private static void towerCaps(RegisterCapabilitiesEvent event, BlockEntityType<WaterTowerBlockEntity> type) {
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, type, (be, side) -> be.fluidHandler());
    }

    private static void kettleGeneratorCaps(RegisterCapabilitiesEvent event, BlockEntityType<CopperKettleBlockEntity> type) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, type, (be, side) -> be.itemHandler());
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, type, (be, side) -> be.fluidHandler());
    }

    private static void noCaps(RegisterCapabilitiesEvent event, BlockEntityType<HorseGinBlockEntity> type) {}

    private static void solarCaps(RegisterCapabilitiesEvent event, BlockEntityType<SolarPanBlockEntity> type) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, type, (be, side) -> be.outputInv());
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, type, (be, side) -> be.inputTank());
    }

    static BlockBehaviour.Properties chemProps(MapColor colour, float hardness, float resistance) {
        return BlockBehaviour.Properties.of().mapColor(colour).strength(hardness, resistance)
            .sound(SoundType.NETHERITE_BLOCK).noOcclusion();
    }

    // ---- Fluid Expansion: Chem machines (kinetic Steel B / heated Chem blocks) ---------------------------------------

    public static final Machine<ChemKineticBlock<ReformerBlockEntity>, ReformerBlockEntity> CATALYTIC_REFORMER =
        SupercompressedMachines.addNoArm(Reformers.COMPRESSED_REFORMER, "supercompressed_catalytic_reformer",
            props -> new ChemKineticBlock<>(props, ReformerBlockEntity.class,
                () -> SupercompressedMachines3.CATALYTIC_REFORMER.type().get()),
            (type, pos, state) -> new ReformerBlockEntity(type, pos, state, true),
            chemProps(MapColor.COLOR_GRAY, 5f, 10f), SupercompressedMachines3::chemCaps);

    public static final Machine<ChemKineticBlock<PolymerizerBlockEntity>, PolymerizerBlockEntity> POLYMERIZER =
        SupercompressedMachines.addNoArm(Polymerizers.COMPRESSED_POLYMERIZER, "supercompressed_polymerizer",
            props -> new ChemKineticBlock<>(props, PolymerizerBlockEntity.class,
                () -> SupercompressedMachines3.POLYMERIZER.type().get()),
            (type, pos, state) -> new PolymerizerBlockEntity(type, pos, state, true),
            chemProps(MapColor.COLOR_LIGHT_GRAY, 4f, 8f), SupercompressedMachines3::chemCaps);

    public static final Machine<ChemBlock<SteamCrackerBlockEntity>, SteamCrackerBlockEntity> STEAM_CRACKER =
        SupercompressedMachines.addNoArm(SteamCrackers.COMPRESSED.block(), "supercompressed_steam_cracker",
            props -> new ChemBlock<>(props, SteamCrackerBlockEntity.class,
                () -> SupercompressedMachines3.STEAM_CRACKER.type().get()),
            (type, pos, state) -> new SteamCrackerBlockEntity(type, pos, state, true),
            chemProps(MapColor.COLOR_BLACK, 4f, 8f), SupercompressedMachines3::chemCaps);

    public static final Machine<ChemKineticBlock<HydrotreaterBlockEntity>, HydrotreaterBlockEntity> HYDROTREATER =
        SupercompressedMachines.addNoArm(Hydrotreaters.COMPRESSED.block(), "supercompressed_hydrotreater",
            props -> new ChemKineticBlock<>(props, HydrotreaterBlockEntity.class,
                () -> SupercompressedMachines3.HYDROTREATER.type().get()),
            (type, pos, state) -> new HydrotreaterBlockEntity(type, pos, state, true),
            chemProps(MapColor.COLOR_GRAY, 4f, 8f), SupercompressedMachines3::chemCaps);

    public static final Machine<ChemBlock<PrillingTowerBlockEntity>, PrillingTowerBlockEntity> PRILLING_TOWER =
        SupercompressedMachines.addNoArm(PrillingTowers.COMPRESSED.block(), "supercompressed_prilling_tower",
            props -> new ChemBlock<>(props, PrillingTowerBlockEntity.class,
                () -> SupercompressedMachines3.PRILLING_TOWER.type().get()),
            (type, pos, state) -> new PrillingTowerBlockEntity(type, pos, state, true),
            chemProps(MapColor.COLOR_LIGHT_GRAY, 4f, 8f), SupercompressedMachines3::chemCaps);

    public static final Machine<ChemKineticBlock<CatalyticCrackerBlockEntity>, CatalyticCrackerBlockEntity> FLUID_CATALYTIC_CRACKER =
        SupercompressedMachines.addNoArm(CatalyticCrackers.COMPRESSED_BLOCK, "supercompressed_fluid_catalytic_cracker",
            props -> new ChemKineticBlock<>(props, CatalyticCrackerBlockEntity.class,
                () -> SupercompressedMachines3.FLUID_CATALYTIC_CRACKER.type().get()),
            (type, pos, state) -> new CatalyticCrackerBlockEntity(type, pos, state, true),
            chemProps(MapColor.COLOR_ORANGE, 5f, 10f), SupercompressedMachines3::chemCaps);

    public static final Machine<ChemKineticBlock<BlendingTankBlockEntity>, BlendingTankBlockEntity> FUEL_BLENDING_TANK =
        SupercompressedMachines.addNoArm(BlendingTanks.COMPRESSED_BLOCK, "supercompressed_fuel_blending_tank",
            props -> new ChemKineticBlock<>(props, BlendingTankBlockEntity.class,
                () -> SupercompressedMachines3.FUEL_BLENDING_TANK.type().get()),
            (type, pos, state) -> new BlendingTankBlockEntity(type, pos, state, true),
            chemProps(MapColor.COLOR_YELLOW, 5f, 10f), SupercompressedMachines3::chemCaps);

    public static final Machine<ChemBlock<AmineTreaterBlockEntity>, AmineTreaterBlockEntity> AMINE_TREATER =
        SupercompressedMachines.addNoArm(AmineTreaters.COMPRESSED_BLOCK, "supercompressed_amine_treater",
            props -> new ChemBlock<>(props, AmineTreaterBlockEntity.class,
                () -> SupercompressedMachines3.AMINE_TREATER.type().get()),
            (type, pos, state) -> new AmineTreaterBlockEntity(type, pos, state, true),
            chemProps(MapColor.COLOR_GREEN, 5f, 10f), SupercompressedMachines3::chemCaps);

    public static final Machine<ReactorBlock, ReactorBlockEntity> CHEMICAL_REACTOR =
        SupercompressedMachines.addNoArm(Reactors.COMPRESSED_REACTOR, "supercompressed_chemical_reactor",
            props -> new ReactorBlock(props, true),
            (type, pos, state) -> new ReactorBlockEntity(type, pos, state, true),
            chemProps(MapColor.COLOR_LIGHT_GRAY, 4f, 8f), SupercompressedMachines3::reactorCaps);

    public static final Machine<AcidEtcherBlock, AcidEtcherBlockEntity> ACID_ETCHER =
        SupercompressedMachines.add(AcidEtchers.COMPRESSED_ACID_ETCHER, "supercompressed_acid_etcher",
            props -> new AcidEtcherBlock(props, true, () -> SupercompressedMachines3.ACID_ETCHER.type().get()),
            (type, pos, state) -> new AcidEtcherBlockEntity(type, pos, state, true),
            chemProps(MapColor.COLOR_LIGHT_GRAY, 5f, 10f), SupercompressedMachines3::etcherCaps);

    // ---- Fluid Expansion II: the Kettle family -------------------------------------------------------------------------

    public static final Machine<KettleBlock, KettleBlockEntity> BREWING_KETTLE =
        SupercompressedMachines.addNoArm(Brewing.COMPRESSED_KETTLE, "supercompressed_brewing_kettle",
            props -> new KettleBlock(props, true, () -> SupercompressedMachines3.BREWING_KETTLE.type().get()),
            (type, pos, state) -> new KettleBlockEntity(type, pos, state, true),
            WorkshopMachines.properties(MapColor.COLOR_BROWN), SupercompressedMachines3::kettleCaps);

    public static final Machine<KettleBlock, PharmacyReactorBlockEntity> PHARMACY_REACTOR =
        SupercompressedMachines.addNoArm(Pharmacy.COMPRESSED_REACTOR, "supercompressed_pharmacy_reactor",
            props -> new KettleBlock(props, true, () -> SupercompressedMachines3.PHARMACY_REACTOR.type().get()),
            (type, pos, state) -> new PharmacyReactorBlockEntity(type, pos, state, true),
            WorkshopMachines.properties(MapColor.COLOR_LIGHT_GREEN), SupercompressedMachines3::kettleCaps);

    public static final Machine<KettleBlock, MolderBlockEntity> INJECTION_MOLDER =
        SupercompressedMachines.addNoArm(Molding.COMPRESSED_MOLDER, "supercompressed_injection_molder",
            props -> new KettleBlock(props, true, () -> SupercompressedMachines3.INJECTION_MOLDER.type().get()),
            (type, pos, state) -> new MolderBlockEntity(type, pos, state, true),
            WorkshopMachines.properties(MapColor.COLOR_BLUE), SupercompressedMachines3::kettleCaps);

    public static final Machine<KettleBlock, OsmosisBlockEntity> REVERSE_OSMOSIS_UNIT =
        SupercompressedMachines.addNoArm(Osmosis.COMPRESSED_UNIT, "supercompressed_reverse_osmosis_unit",
            props -> new KettleBlock(props, true, () -> SupercompressedMachines3.REVERSE_OSMOSIS_UNIT.type().get()),
            (type, pos, state) -> new OsmosisBlockEntity(type, pos, state, true),
            WorkshopMachines.properties(MapColor.COLOR_CYAN), SupercompressedMachines3::kettleCaps);

    public static final Machine<SoulStillBlock, AlgaeBioreactorBlockEntity> ALGAE_BIOREACTOR =
        SupercompressedMachines.addNoArm(Algae.COMPRESSED_BIOREACTOR, "supercompressed_algae_bioreactor",
            props -> new SoulStillBlock(props, true, () -> SupercompressedMachines3.ALGAE_BIOREACTOR.type().get()),
            (type, pos, state) -> new AlgaeBioreactorBlockEntity(type, pos, state, true),
            WorkshopMachines.properties(MapColor.EMERALD), SupercompressedMachines3::kettleCaps);

    public static final Machine<DewarBlock, DewarBlockEntity> CRYO_DEWAR =
        SupercompressedMachines.addNoArm(Dewars.COMPRESSED_DEWAR, "supercompressed_cryo_dewar",
            props -> new DewarBlock(props, () -> SupercompressedMachines3.CRYO_DEWAR.type().get()),
            (type, pos, state) -> new DewarBlockEntity(type, pos, state, Dewars.SUPER_PER_BLOCK),
            Dewars.props(), SupercompressedMachines3::dewarCaps);

    // ---- Ore processing, Redstone bath, Millworks, Frontier generators, Homestead --------------------------------------

    public static final Machine<CentrifugeBlock, CentrifugeBlockEntity> CENTRIFUGE =
        SupercompressedMachines.add(Centrifuges.COMPRESSED_CENTRIFUGE, "supercompressed_centrifuge",
            props -> new CentrifugeBlock(props, true),
            (type, pos, state) -> new CentrifugeBlockEntity(type, pos, state, true),
            WorkshopMachines.properties(MapColor.COLOR_RED), SupercompressedMachines3::centrifugeCaps);

    public static final Machine<FlotationCellBlock, FlotationCellBlockEntity> FLOTATION_CELL =
        SupercompressedMachines.add(FlotationCells.COMPRESSED_FLOTATION_CELL, "supercompressed_flotation_cell",
            props -> new FlotationCellBlock(props, true),
            (type, pos, state) -> new FlotationCellBlockEntity(type, pos, state, true),
            WorkshopMachines.properties(MapColor.COLOR_RED), SupercompressedMachines3::flotationCaps);

    public static final Machine<StabilizingBathBlock, StabilizingBathBlockEntity> STABILIZING_BATH =
        SupercompressedMachines.addNoArm(BathTiers.COMPRESSED_BATH, "supercompressed_stabilizing_bath",
            props -> new StabilizingBathBlock(props, () -> SupercompressedMachines3.STABILIZING_BATH.type().get()),
            (type, pos, state) -> new StabilizingBathBlockEntity(type, pos, state, BathTiers.SUPER),
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BROWN).strength(4f, 7f).sound(SoundType.METAL).noOcclusion(),
            SupercompressedMachines3::bathCaps);

    public static final Machine<WaterTowerBlock, WaterTowerBlockEntity> WATER_TOWER =
        SupercompressedMachines.addNoArm(WaterWorks.COMPRESSED_WATER_TOWER, "supercompressed_water_tower",
            props -> new WaterTowerBlock(props, true),
            (type, pos, state) -> new WaterTowerBlockEntity(type, pos, state, true),
            WaterWorks.tower(MapColor.METAL), SupercompressedMachines3::towerCaps);

    public static final Machine<CopperKettleBlock, CopperKettleBlockEntity> COPPER_KETTLE =
        SupercompressedMachines.addNoArm(CopperKettles.COMPRESSED_COPPER_KETTLE, "supercompressed_copper_kettle",
            props -> new CopperKettleBlock(props, FrontierTier.COMPRESSED),
            (type, pos, state) -> new CopperKettleBlockEntity(type, pos, state, FrontierTier.COMPRESSED),
            BlockBehaviour.Properties.ofFullCopy(Blocks.COPPER_BLOCK).mapColor(MapColor.COLOR_BROWN).noOcclusion()
                .lightLevel(state -> state.getValue(CopperKettleBlock.LIT) ? 10 : 0),
            SupercompressedMachines3::kettleGeneratorCaps);

    public static final Machine<HorseGinBlock, HorseGinBlockEntity> HORSE_GIN =
        SupercompressedMachines.addNoArm(HorseGins.COMPRESSED_HORSE_GIN, "supercompressed_horse_gin",
            props -> new HorseGinBlock(props, FrontierTier.COMPRESSED),
            (type, pos, state) -> new HorseGinBlockEntity(type, pos, state, FrontierTier.COMPRESSED),
            BlockBehaviour.Properties.ofFullCopy(Blocks.SPRUCE_PLANKS).mapColor(MapColor.COLOR_BROWN).noOcclusion(),
            SupercompressedMachines3::noCaps);

    public static final Machine<SolarPanBlock, SolarPanBlockEntity> SOLAR_PAN =
        SupercompressedMachines.addNoArm(HomesteadDairy.COMPRESSED_SOLAR_PAN, "supercompressed_solar_pan",
            props -> new SolarPanBlock(props, true),
            (type, pos, state) -> new SolarPanBlockEntity(type, pos, state, true),
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BROWN).strength(2.5f).sound(SoundType.COPPER).noOcclusion(),
            SupercompressedMachines3::solarCaps);

    /** Loads this class so its entries register (called by {@link SupercompressedMachines#init()}). */
    public static void init() {}

    /** Inside enqueueWork, after {@link SupercompressedMachines#commonSetup()}: the generators' RPM and capacity. */
    public static void commonSetup() {
        BlockStressValues.CAPACITIES.register(COPPER_KETTLE.block().get(), () -> CopperKettleBlockEntity.CAPACITY * 4.0);
        BlockStressValues.RPM.register(COPPER_KETTLE.block().get(),
            new BlockStressValues.GeneratedRpm(CopperKettleBlockEntity.SUPER_RPM, false));
        BlockStressValues.CAPACITIES.register(HORSE_GIN.block().get(),
            () -> HorseGinBlockEntity.CAPACITY[2] * (double) HorseGinBlockEntity.SUPER_CAPACITY_MULT);
        BlockStressValues.RPM.register(HORSE_GIN.block().get(),
            new BlockStressValues.GeneratedRpm(HorseGinBlockEntity.RPM + HorseGinBlockEntity.SUPER_RPM_BONUS, true));
    }

    /** The Supercompressed blocks that live in their own holder (no entry of their own). */
    public static void addTabItems(List<ItemStack> items) {
        items.add(new ItemStack(GasCylinders.SUPER_CYLINDER_ITEM.get()));
        items.add(Hydraulics.SUPER_PRESS_ITEM.toStack());
    }
}
