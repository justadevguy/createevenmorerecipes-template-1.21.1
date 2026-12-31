package com.more_recipes.even_more_recipes.supercompressed;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Supplier;

import com.more_recipes.even_more_recipes.compressed_kinetics.CompressionTier;
import com.more_recipes.even_more_recipes.redstone.amalgamator.AmalgamatorBlock;
import com.more_recipes.even_more_recipes.redstone.amalgamator.AmalgamatorBlockEntity;
import com.more_recipes.even_more_recipes.redstone.amalgamator.AmalgamatorTiers;
import com.more_recipes.even_more_recipes.redstone.infuser.ChargeInfuserBlock;
import com.more_recipes.even_more_recipes.redstone.infuser.ChargeInfuserBlockEntity;
import com.more_recipes.even_more_recipes.redstone.infuser.InfuserTiers;
import com.more_recipes.even_more_recipes.redstone.retort.CinnabarRetortBlock;
import com.more_recipes.even_more_recipes.redstone.retort.CinnabarRetortBlockEntity;
import com.more_recipes.even_more_recipes.redstone.retort.RetortTiers;
import com.more_recipes.even_more_recipes.hardware.coil.CoilWinderBlock;
import com.more_recipes.even_more_recipes.hardware.coil.CoilWinderBlockEntity;
import com.more_recipes.even_more_recipes.hardware.coil.CoilWinders;
import com.more_recipes.even_more_recipes.quartz.growth.GrowthChamberBlock;
import com.more_recipes.even_more_recipes.quartz.growth.GrowthChamberBlockEntity;
import com.more_recipes.even_more_recipes.quartz.growth.GrowthChambers;
import com.more_recipes.even_more_recipes.workshop.fisher.FisherBlock;
import com.more_recipes.even_more_recipes.workshop.fisher.FisherBlockEntity;
import com.more_recipes.even_more_recipes.fluids.dip.Dips;
import com.more_recipes.even_more_recipes.fluids.dip.DipTankBlock;
import com.more_recipes.even_more_recipes.fluids.dip.DipTankBlockEntity;
import com.more_recipes.even_more_recipes.fluids.fermentation.FermentationVats;
import com.more_recipes.even_more_recipes.fluids.fermentation.FermentationVatBlock;
import com.more_recipes.even_more_recipes.fluids.fermentation.FermentationVatBlockEntity;
import com.more_recipes.even_more_recipes.frontier.still.PotStills;
import com.more_recipes.even_more_recipes.frontier.still.PotStillBlock;
import com.more_recipes.even_more_recipes.frontier.still.PotStillBlockEntity;
import com.more_recipes.even_more_recipes.frontier.kiln.PotteryKilns;
import com.more_recipes.even_more_recipes.frontier.kiln.PotteryKilnBlock;
import com.more_recipes.even_more_recipes.frontier.kiln.PotteryKilnBlockEntity;
import com.more_recipes.even_more_recipes.frontier.sprinkler.Sprinklers;
import com.more_recipes.even_more_recipes.frontier.sprinkler.IrrigationSprinklerBlock;
import com.more_recipes.even_more_recipes.frontier.sprinkler.IrrigationSprinklerBlockEntity;
import com.more_recipes.even_more_recipes.fluids.compressor.GasCompressorBlock;
import com.more_recipes.even_more_recipes.fluids.compressor.GasCompressorBlockEntity;
import com.more_recipes.even_more_recipes.fluids.compressor.GasCompressors;
import com.more_recipes.even_more_recipes.fluids.cryo_quench.CryoQuenchBlock;
import com.more_recipes.even_more_recipes.fluids.cryo_quench.CryoQuenchBlockEntity;
import com.more_recipes.even_more_recipes.fluids.cryo_quench.CryoQuenches;
import com.more_recipes.even_more_recipes.fluids.electrolyzer.ElectrolyzerBlock;
import com.more_recipes.even_more_recipes.fluids.electrolyzer.ElectrolyzerBlockEntity;
import com.more_recipes.even_more_recipes.fluids.electrolyzer.Electrolyzers;
import com.more_recipes.even_more_recipes.fluids.extractor.SolventExtractorBlock;
import com.more_recipes.even_more_recipes.fluids.extractor.SolventExtractorBlockEntity;
import com.more_recipes.even_more_recipes.fluids.extractor.SolventExtractors;
import com.more_recipes.even_more_recipes.fluids2.juicing.JuicePressBlock;
import com.more_recipes.even_more_recipes.fluids2.juicing.JuicePressBlockEntity;
import com.more_recipes.even_more_recipes.fluids2.juicing.Juicing;
import com.more_recipes.even_more_recipes.frontier.FrontierTier;
import com.more_recipes.even_more_recipes.frontier.glassworks.Glassworks;
import com.more_recipes.even_more_recipes.frontier.glassworks.GlassworksBlock;
import com.more_recipes.even_more_recipes.frontier.glassworks.GlassworksBlockEntity;
import com.more_recipes.even_more_recipes.frontier.jaw_crusher.JawCrusherBlock;
import com.more_recipes.even_more_recipes.frontier.jaw_crusher.JawCrusherBlockEntity;
import com.more_recipes.even_more_recipes.frontier.jaw_crusher.JawCrushers;
import com.more_recipes.even_more_recipes.homestead.dairy.DairyChurnBlock;
import com.more_recipes.even_more_recipes.homestead.dairy.DairyChurnBlockEntity;
import com.more_recipes.even_more_recipes.homestead.dairy.HomesteadDairy;
import com.more_recipes.even_more_recipes.homestead.kitchen.HomesteadKitchen;
import com.more_recipes.even_more_recipes.homestead.kitchen.SmokehouseBlock;
import com.more_recipes.even_more_recipes.homestead.kitchen.SmokehouseBlockEntity;
import com.more_recipes.even_more_recipes.homestead.prospecting.HomesteadProspecting;
import com.more_recipes.even_more_recipes.homestead.prospecting.SluiceBoxBlock;
import com.more_recipes.even_more_recipes.homestead.prospecting.SluiceBoxBlockEntity;
import com.more_recipes.even_more_recipes.industry.chiller.ChillerBlock;
import com.more_recipes.even_more_recipes.industry.chiller.ChillerBlockEntity;
import com.more_recipes.even_more_recipes.nature.timber.SawmillBlock;
import com.more_recipes.even_more_recipes.nature.timber.SawmillBlockEntity;
import com.more_recipes.even_more_recipes.nature.timber.Sawmills;
import com.more_recipes.even_more_recipes.quartz.frost.FrostMachines;
import com.more_recipes.even_more_recipes.workshop.composter.ComposterDrumBlock;
import com.more_recipes.even_more_recipes.workshop.composter.ComposterDrumBlockEntity;
import com.more_recipes.even_more_recipes.workshop.composter.ComposterDrums;
import com.more_recipes.even_more_recipes.workshop.fisher.Fishers;
import com.more_recipes.even_more_recipes.workshop.oil_press.OilPressBlock;
import com.more_recipes.even_more_recipes.workshop.oil_press.OilPressBlockEntity;
import com.more_recipes.even_more_recipes.workshop.oil_press.OilPresses;
import com.more_recipes.even_more_recipes.workshop.sifter.SifterBlock;
import com.more_recipes.even_more_recipes.workshop.sifter.SifterBlockEntity;
import com.more_recipes.even_more_recipes.workshop.sifter.Sifters;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.BlockEntityFactory;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.Machine;
import com.simibubi.create.api.stress.BlockStressValues;
import com.simibubi.create.api.behaviour.display.DisplaySource;

import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import com.more_recipes.even_more_recipes.workshop.screening.DeckSifterBlock;
import com.more_recipes.even_more_recipes.workshop.screening.DeckSifterBlockEntity;
import com.more_recipes.even_more_recipes.workshop.screening.Screening;

/**
 * The Supercompressed versions of the Workshop-base machines (guide/systems/compressed.md, chat 2). Each entry is the
 * Compressed machine's registration copied with {@link WorkshopMachines#registerSuper}: the same block and block entity
 * lambdas, so the Compressed class is built with its Compressed flag and the {@link WorkshopMachineBlockEntity} base
 * upgrades its layout (4x tanks, 2x output slots, 2x runs) and speed (3x Create's) because the block is a Super block.
 * Stress (32x Create's, 4x the Compressed machine's), Display Source links and the Mechanical Arm point are mirrored
 * from the Compressed twin. Machine-specific numbers (ranges, chances) stay those of the Compressed machine.
 */
public final class SupercompressedMachines {

    private SupercompressedMachines() {}

    /** One Supercompressed machine and what must be mirrored from its Compressed twin. */
    record Entry(Supplier<? extends Block> compressed, Machine<?, ?> upgraded, BiConsumer<RegisterCapabilitiesEvent, BlockEntityType<?>> caps) {}

    static final List<Entry> ENTRIES = new ArrayList<>();

    /**
     * Registers {@code id} as the Supercompressed twin of {@code compressed}. {@code caps} registers its capabilities
     * (the type is passed in, unchecked: it is the machine's own).
     */
    @SuppressWarnings({"unchecked", "rawtypes"})
    private static <B extends Block, BE extends BlockEntity> Machine<B, BE> add(Machine<?, ?> compressed, String id,
            Function<BlockBehaviour.Properties, B> block, BlockEntityFactory<BE> blockEntity, BlockBehaviour.Properties properties,
            BiConsumer<RegisterCapabilitiesEvent, BlockEntityType<BE>> caps) {
        return add(compressed.block(), id, block, blockEntity, properties, caps);
    }

    /** Like the Machine overload, for a Compressed twin that is not registered as a {@link Machine} (just its block). */
    static <B extends Block, BE extends BlockEntity> Machine<B, BE> add(Supplier<? extends Block> compressed, String id,
            Function<BlockBehaviour.Properties, B> block, BlockEntityFactory<BE> blockEntity, BlockBehaviour.Properties properties,
            BiConsumer<RegisterCapabilitiesEvent, BlockEntityType<BE>> caps) {
        Machine<B, BE> machine = addNoArm(compressed, id, block, blockEntity, properties, caps);
        WorkshopMachines.armPoint(id, machine.block());
        return machine;
    }

    /** Like {@link #add}, for a machine whose Compressed twin is no Mechanical Arm point (no inventory the arm could use). */
    @SuppressWarnings({"unchecked", "rawtypes"})
    static <B extends Block, BE extends BlockEntity> Machine<B, BE> addNoArm(Supplier<? extends Block> compressed, String id,
            Function<BlockBehaviour.Properties, B> block, BlockEntityFactory<BE> blockEntity, BlockBehaviour.Properties properties,
            BiConsumer<RegisterCapabilitiesEvent, BlockEntityType<BE>> caps) {
        Machine<B, BE> machine = WorkshopMachines.registerSuper(id, block, blockEntity, properties);
        ENTRIES.add(new Entry(compressed, machine, (BiConsumer) caps));
        return machine;
    }

    /** Item handler and the fluid handler of a {@link WorkshopMachineBlockEntity} (what Fishers and the like register). */
    @SuppressWarnings({"unchecked", "rawtypes"})
    private static <BE extends BlockEntity> void workshopCaps(RegisterCapabilitiesEvent event, BlockEntityType<BE> type) {
        WorkshopMachineBlockEntity.registerCapabilities(event, (BlockEntityType) type);
    }

    private static void fisherCaps(RegisterCapabilitiesEvent event, BlockEntityType<FisherBlockEntity> type) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, type, (be, side) -> be.itemHandler());
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, type, (be, side) -> be.fluidHandler(side));
    }

    private static void dipCaps(RegisterCapabilitiesEvent event, BlockEntityType<DipTankBlockEntity> type) {
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, type, (be, side) -> be.fluidHandler());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, type, (be, side) -> be.itemHandler(side));
    }

    private static void vatCaps(RegisterCapabilitiesEvent event, BlockEntityType<FermentationVatBlockEntity> type) {
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, type, (be, side) -> be.fluidHandler());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, type, (be, side) -> be.itemHandler());
    }

    private static void stillCaps(RegisterCapabilitiesEvent event, BlockEntityType<PotStillBlockEntity> type) {
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, type, (be, side) -> be.fluidHandler());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, type, (be, side) -> be.itemHandler());
    }

    private static void sprinklerCaps(RegisterCapabilitiesEvent event, BlockEntityType<IrrigationSprinklerBlockEntity> type) {
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, type,
            (be, side) -> side == Direction.DOWN ? null : be.fillHandler());
    }

    private static void amalgamatorCaps(RegisterCapabilitiesEvent event, BlockEntityType<AmalgamatorBlockEntity> type) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, type, (be, side) -> be.itemHandler(side));
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, type, (be, side) -> be.fluidHandler(side));
    }

    private static void infuserCaps(RegisterCapabilitiesEvent event, BlockEntityType<ChargeInfuserBlockEntity> type) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, type, (be, side) -> be.itemHandler(side));
    }

    private static void retortCaps(RegisterCapabilitiesEvent event, BlockEntityType<CinnabarRetortBlockEntity> type) {
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, type, (be, side) -> be.fluidHandler());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, type, (be, side) -> be.itemHandler(side));
    }

    // ---- Titanium line (Bronze-graded) ----------------------------------------------------------------------------

    public static final Machine<SifterBlock, SifterBlockEntity> SIFTER = add(Sifters.COMPRESSED_SIFTER,
        "supercompressed_kinetic_sifter",
        props -> new SifterBlock(props, true),
        (type, pos, state) -> new SifterBlockEntity(type, pos, state, true),
        WorkshopMachines.properties(MapColor.COLOR_BROWN),
        SupercompressedMachines::workshopCaps);

    public static final Machine<DeckSifterBlock, DeckSifterBlockEntity> DECK_SIFTER = add(Screening.COMPRESSED_DECK_SIFTER,
        "supercompressed_deck_sifter",
        props -> new DeckSifterBlock(props, true),
        (type, pos, state) -> new DeckSifterBlockEntity(type, pos, state, true),
        WorkshopMachines.properties(MapColor.COLOR_BROWN),
        SupercompressedMachines::workshopCaps);

    public static final Machine<ComposterDrumBlock, ComposterDrumBlockEntity> COMPOSTER_DRUM = add(ComposterDrums.COMPRESSED_DRUM,
        "supercompressed_composter_drum",
        props -> new ComposterDrumBlock(props, true),
        (type, pos, state) -> new ComposterDrumBlockEntity(type, pos, state, true),
        WorkshopMachines.properties(MapColor.TERRACOTTA_BROWN),
        SupercompressedMachines::workshopCaps);

    public static final Machine<OilPressBlock, OilPressBlockEntity> SEED_OIL_PRESS = add(OilPresses.COMPRESSED_PRESS,
        "supercompressed_seed_oil_press",
        props -> new OilPressBlock(props, true),
        (type, pos, state) -> new OilPressBlockEntity(type, pos, state, true),
        WorkshopMachines.properties(MapColor.COLOR_BROWN),
        SupercompressedMachines::workshopCaps);

    public static final Machine<SluiceBoxBlock, SluiceBoxBlockEntity> SLUICE_BOX = add(HomesteadProspecting.COMPRESSED_SLUICE_BOX,
        "supercompressed_sluice_box",
        props -> new SluiceBoxBlock(props, true),
        (type, pos, state) -> new SluiceBoxBlockEntity(type, pos, state, true),
        WorkshopMachines.properties(MapColor.COLOR_BROWN),
        SupercompressedMachines::workshopCaps);

    public static final Machine<ElectrolyzerBlock, ElectrolyzerBlockEntity> ELECTROLYZER = add(Electrolyzers.COMPRESSED_ELECTROLYZER,
        "supercompressed_electrolyzer",
        props -> new ElectrolyzerBlock(props, true),
        (type, pos, state) -> new ElectrolyzerBlockEntity(type, pos, state, true),
        WorkshopMachines.properties(MapColor.COLOR_LIGHT_GRAY),
        SupercompressedMachines::workshopCaps);

    public static final Machine<GasCompressorBlock, GasCompressorBlockEntity> GAS_COMPRESSOR = add(GasCompressors.COMPRESSED_COMPRESSOR,
        "supercompressed_gas_compressor",
        props -> new GasCompressorBlock(props, true),
        (type, pos, state) -> new GasCompressorBlockEntity(type, pos, state, true),
        WorkshopMachines.properties(MapColor.COLOR_GRAY),
        SupercompressedMachines::workshopCaps);

    public static final Machine<JuicePressBlock, JuicePressBlockEntity> JUICE_PRESS = add(Juicing.COMPRESSED_PRESS,
        "supercompressed_juice_press",
        props -> new JuicePressBlock(props, true),
        (type, pos, state) -> new JuicePressBlockEntity(type, pos, state, true),
        WorkshopMachines.properties(MapColor.COLOR_BROWN),
        SupercompressedMachines::workshopCaps);

    public static final Machine<ChillerBlock, ChillerBlockEntity> CRYO_CHILLER = add(FrostMachines.COMPRESSED_CHILLER,
        "supercompressed_cryo_chiller",
        props -> new ChillerBlock(props, true),
        (type, pos, state) -> new ChillerBlockEntity(type, pos, state, true),
        WorkshopMachines.properties(MapColor.ICE),
        SupercompressedMachines::workshopCaps);

    public static final Machine<CryoQuenchBlock, CryoQuenchBlockEntity> CRYO_QUENCH_CHAMBER = add(CryoQuenches.COMPRESSED_CHAMBER,
        "supercompressed_cryo_quench_chamber",
        props -> new CryoQuenchBlock(props, true),
        (type, pos, state) -> new CryoQuenchBlockEntity(type, pos, state, true),
        WorkshopMachines.properties(MapColor.ICE),
        SupercompressedMachines::workshopCaps);

    public static final Machine<DairyChurnBlock, DairyChurnBlockEntity> DAIRY_CHURN = add(HomesteadDairy.COMPRESSED_DAIRY_CHURN,
        "supercompressed_dairy_churn",
        props -> new DairyChurnBlock(props, true),
        (type, pos, state) -> new DairyChurnBlockEntity(type, pos, state, true),
        WorkshopMachines.properties(MapColor.COLOR_BROWN),
        SupercompressedMachines::workshopCaps);

    public static final Machine<SmokehouseBlock, SmokehouseBlockEntity> SMOKEHOUSE = add(HomesteadKitchen.COMPRESSED_SMOKEHOUSE,
        "supercompressed_smokehouse",
        props -> new SmokehouseBlock(props, true),
        (type, pos, state) -> new SmokehouseBlockEntity(type, pos, state, true),
        WorkshopMachines.properties(MapColor.COLOR_BROWN),
        SupercompressedMachines::workshopCaps);

    public static final Machine<GlassworksBlock, GlassworksBlockEntity> GLASSWORKS = add(Glassworks.COMPRESSED_GLASSWORKS,
        "supercompressed_glassworks",
        props -> new GlassworksBlock(props, true),
        (type, pos, state) -> new GlassworksBlockEntity(type, pos, state, true),
        WorkshopMachines.properties(MapColor.COLOR_BROWN),
        SupercompressedMachines::workshopCaps);

    public static final Machine<JawCrusherBlock, JawCrusherBlockEntity> JAW_CRUSHER = add(JawCrushers.COMPRESSED_CRUSHER,
        "supercompressed_jaw_crusher",
        props -> new JawCrusherBlock(props, FrontierTier.COMPRESSED),
        (type, pos, state) -> new JawCrusherBlockEntity(type, pos, state, FrontierTier.COMPRESSED),
        WorkshopMachines.properties(MapColor.COLOR_BROWN),
        SupercompressedMachines::workshopCaps);

    public static final Machine<SolventExtractorBlock, SolventExtractorBlockEntity> SOLVENT_EXTRACTOR = add(SolventExtractors.COMPRESSED_EXTRACTOR,
        "supercompressed_solvent_extractor",
        props -> new SolventExtractorBlock(props, true),
        (type, pos, state) -> new SolventExtractorBlockEntity(type, pos, state, true),
        WorkshopMachines.properties(MapColor.COLOR_BROWN),
        SupercompressedMachines::workshopCaps);

    public static final Machine<SawmillBlock, SawmillBlockEntity> SAWMILL = add(Sawmills.COMPRESSED_SAWMILL,
        "supercompressed_sawmill",
        props -> new SawmillBlock(props, true),
        (type, pos, state) -> new SawmillBlockEntity(type, pos, state, true),
        WorkshopMachines.properties(MapColor.TERRACOTTA_ORANGE),
        SupercompressedMachines::workshopCaps);

    public static final Machine<FisherBlock, FisherBlockEntity> FISHER = add(Fishers.COMPRESSED_FISHER,
        "supercompressed_mechanical_fisher",
        props -> new FisherBlock(props, true),
        (type, pos, state) -> new FisherBlockEntity(type, pos, state, true),
        WorkshopMachines.properties(MapColor.COLOR_BROWN),
        SupercompressedMachines::fisherCaps);


    public static final Machine<PotStillBlock, PotStillBlockEntity> POT_STILL = add(PotStills.COMPRESSED_STILL,
        "supercompressed_pot_still",
        props -> new PotStillBlock(props, FrontierTier.COMPRESSED),
        (type, pos, state) -> new PotStillBlockEntity(type, pos, state, FrontierTier.COMPRESSED),
        WorkshopMachines.properties(MapColor.TERRACOTTA_ORANGE),
        SupercompressedMachines::stillCaps);


    public static final Machine<PotteryKilnBlock, PotteryKilnBlockEntity> POTTERY_KILN = add(PotteryKilns.COMPRESSED_KILN,
        "supercompressed_pottery_kiln",
        props -> new PotteryKilnBlock(props, FrontierTier.COMPRESSED),
        (type, pos, state) -> new PotteryKilnBlockEntity(type, pos, state, FrontierTier.COMPRESSED),
        WorkshopMachines.properties(MapColor.COLOR_BROWN).sound(SoundType.STONE)
            .lightLevel(state -> state.getValue(PotteryKilnBlock.LIT) ? 13 : 0),
        PotteryKilnBlockEntity::registerCapabilities);


    public static final Machine<IrrigationSprinklerBlock, IrrigationSprinklerBlockEntity> IRRIGATION_SPRINKLER = add(Sprinklers.COMPRESSED_SPRINKLER,
        "supercompressed_irrigation_sprinkler",
        props -> new IrrigationSprinklerBlock(props, FrontierTier.COMPRESSED),
        (type, pos, state) -> new IrrigationSprinklerBlockEntity(type, pos, state, FrontierTier.COMPRESSED),
        WorkshopMachines.properties(MapColor.COLOR_BROWN),
        SupercompressedMachines::sprinklerCaps);


    public static final Machine<DipTankBlock, DipTankBlockEntity> DIP_TANK = add(Dips.COMPRESSED_TANK,
        "supercompressed_dip_tank",
        props -> new DipTankBlock(props, true),
        (type, pos, state) -> new DipTankBlockEntity(type, pos, state, true),
        WorkshopMachines.properties(MapColor.COLOR_ORANGE),
        SupercompressedMachines::dipCaps);


    public static final Machine<FermentationVatBlock, FermentationVatBlockEntity> FERMENTATION_VAT = add(FermentationVats.COMPRESSED_VAT,
        "supercompressed_fermentation_vat",
        props -> new FermentationVatBlock(props, true),
        (type, pos, state) -> new FermentationVatBlockEntity(type, pos, state, true),
        WorkshopMachines.properties(MapColor.COLOR_BROWN),
        SupercompressedMachines::vatCaps);


    public static final Machine<AmalgamatorBlock, AmalgamatorBlockEntity> AMALGAMATOR = add(AmalgamatorTiers.COMPRESSED_AMALGAMATOR,
        "supercompressed_amalgamator",
        props -> new AmalgamatorBlock(props, true, () -> SupercompressedMachines.AMALGAMATOR.type().get()),
        (type, pos, state) -> new AmalgamatorBlockEntity(type, pos, state, AmalgamatorTiers.COMPRESSED_LAYOUT,
            AmalgamatorTiers.COMPRESSED_SPEED_FACTOR * (float) CompressionTier.SUPER_SPEED_FACTOR, true),
        WorkshopMachines.properties(MapColor.COLOR_GRAY),
        SupercompressedMachines::amalgamatorCaps);

    public static final Machine<ChargeInfuserBlock, ChargeInfuserBlockEntity> CHARGE_INFUSER = add(InfuserTiers.COMPRESSED,
        "supercompressed_charge_infuser",
        props -> new ChargeInfuserBlock(props, true, () -> SupercompressedMachines.CHARGE_INFUSER.type().get()),
        (type, pos, state) -> new ChargeInfuserBlockEntity(type, pos, state, true,
            ChargeInfuserBlockEntity.LAYOUT.compressed(), (float) CompressionTier.SUPER_SPEED_FACTOR),
        WorkshopMachines.properties(MapColor.COLOR_BROWN),
        SupercompressedMachines::infuserCaps);

    public static final Machine<CinnabarRetortBlock, CinnabarRetortBlockEntity> CINNABAR_RETORT = add(RetortTiers.COMPRESSED,
        "supercompressed_cinnabar_retort",
        props -> new CinnabarRetortBlock(props, () -> SupercompressedMachines.CINNABAR_RETORT.type().get()),
        (type, pos, state) -> new CinnabarRetortBlockEntity(type, pos, state,
            RetortTiers.COMPRESSED_SPEED * (float) CompressionTier.SUPER_SPEED_FACTOR,
            RetortTiers.COMPRESSED_BATCH * CompressionTier.SUPER_BATCH_FACTOR, RetortTiers.COMPRESSED_INPUT_SLOTS,
            RetortTiers.COMPRESSED_OUTPUT_SLOTS * CompressionTier.SUPER_SLOT_FACTOR,
            RetortTiers.COMPRESSED_TANK * CompressionTier.SUPER_TANK_FACTOR, false),
        RetortTiers.properties(false),
        SupercompressedMachines::retortCaps);

    public static final Machine<CoilWinderBlock, CoilWinderBlockEntity> COIL_WINDER = add(CoilWinders.COMPRESSED_COIL_WINDER,
        "supercompressed_coil_winder",
        props -> new CoilWinderBlock(props, true, () -> SupercompressedMachines.COIL_WINDER.type().get()),
        (type, pos, state) -> new CoilWinderBlockEntity(type, pos, state, true),
        WorkshopMachines.properties(MapColor.COLOR_BROWN),
        SupercompressedMachines::workshopCaps);

    public static final Machine<GrowthChamberBlock, GrowthChamberBlockEntity> CRYSTAL_GROWTH_CHAMBER = add(GrowthChambers.COMPRESSED_CHAMBER,
        "supercompressed_crystal_growth_chamber",
        props -> new GrowthChamberBlock(props, true, () -> SupercompressedMachines.CRYSTAL_GROWTH_CHAMBER.type().get()),
        (type, pos, state) -> new GrowthChamberBlockEntity(type, pos, state, true),
        WorkshopMachines.properties(MapColor.COLOR_BROWN),
        SupercompressedMachines::workshopCaps);

    /** Called from the mod constructor: loads this class so the DeferredRegisters receive the entries above. */
    public static void init() {
        SupercompressedMachines3.init();
        SupercompressedMachines3b.init();
        SupercompressedMachines4.init();
        SupercompressedMachines4b.init();
        SupercompressedMachines5c.init();
        SupercompressedMachines8.init();
        SupercompressedMachines9.init();
    }

    /** Inside enqueueWork: stress and Display Sources follow the Compressed twin. */
    public static void commonSetup() {
        for (Entry entry : ENTRIES) {
            Block compressed = entry.compressed().get();
            BlockStressValues.IMPACTS.register(entry.upgraded().block().get(),
                () -> BlockStressValues.getImpact(compressed) * CompressionTier.SUPER_STRESS_FACTOR);
            for (DisplaySource source : DisplaySource.BY_BLOCK.get(compressed))
                DisplaySource.BY_BLOCK.add(entry.upgraded().block().get(), source);
        }
        SupercompressedMachines3.commonSetup();
        SupercompressedMachines3b.commonSetup();
        SupercompressedMachines4b.commonSetup();
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        for (Entry entry : ENTRIES)
            entry.caps().accept(event, entry.upgraded().type().get());
    }

    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        for (Entry entry : ENTRIES)
            items.add(entry.upgraded().stack());
        SupercompressedMachines3.addTabItems(items);
        return items;
    }
}
