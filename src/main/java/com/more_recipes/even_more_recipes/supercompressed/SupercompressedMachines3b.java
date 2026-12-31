package com.more_recipes.even_more_recipes.supercompressed;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

import com.more_recipes.even_more_recipes.compressed_kinetics.CompressionTier;
import com.more_recipes.even_more_recipes.lubrication.contraption.DripOilerMovementBehaviour;
import com.more_recipes.even_more_recipes.lubrication.oiler.CompressedDripOilerBlock;
import com.more_recipes.even_more_recipes.lubrication.oiler.DripOilerBlockEntity;
import com.more_recipes.even_more_recipes.lubrication.oiler.DripOilers;
import com.more_recipes.even_more_recipes.maintenance.BuffChannel;
import com.more_recipes.even_more_recipes.maintenance.attachment.BuffAttachmentBlockEntity;
import com.more_recipes.even_more_recipes.maintenance.attachment.BuffAttachments;
import com.more_recipes.even_more_recipes.maintenance.attachment.CompressedBuffAttachmentBlock;
import com.more_recipes.even_more_recipes.maintenance.service.ServiceBayBlock;
import com.more_recipes.even_more_recipes.maintenance.service.ServiceBayBlockEntity;
import com.more_recipes.even_more_recipes.maintenance.service.ServiceBayMovementBehaviour;
import com.more_recipes.even_more_recipes.maintenance.service.ServiceBays;
import com.more_recipes.even_more_recipes.nature.bed.GrowingBedBlock;
import com.more_recipes.even_more_recipes.nature.bed.GrowingBedBlockEntity;
import com.more_recipes.even_more_recipes.nature.bed.GrowingBeds;
import com.more_recipes.even_more_recipes.nature.farm.AnimalBreederBlockEntity;
import com.more_recipes.even_more_recipes.nature.farm.ApiaryBlockEntity;
import com.more_recipes.even_more_recipes.nature.farm.CaneCutterBlockEntity;
import com.more_recipes.even_more_recipes.nature.farm.CropAreaBlock;
import com.more_recipes.even_more_recipes.nature.farm.CropAreaBlockEntity;
import com.more_recipes.even_more_recipes.nature.farm.CropHarvesterBlockEntity;
import com.more_recipes.even_more_recipes.nature.farm.CropMachines;
import com.more_recipes.even_more_recipes.nature.farm.CropPlanterBlockEntity;
import com.more_recipes.even_more_recipes.nature.farm.EggCollectorBlockEntity;
import com.more_recipes.even_more_recipes.nature.farm.FertilizerSpreaderBlockEntity;
import com.more_recipes.even_more_recipes.nature.farm.IrrigationPumpBlockEntity;
import com.more_recipes.even_more_recipes.nature.farm.MilkerBlockEntity;
import com.more_recipes.even_more_recipes.nature.farm.ShearerBlockEntity;
import com.more_recipes.even_more_recipes.nature.farm.TreePlanterBlockEntity;
import com.more_recipes.even_more_recipes.nature.genetics.GeneticsBlock;
import com.more_recipes.even_more_recipes.nature.genetics.GeneticsBlockEntity;
import com.more_recipes.even_more_recipes.nature.genetics.GeneticsMachines;
import com.more_recipes.even_more_recipes.tacz.armory.Armory;
import com.more_recipes.even_more_recipes.tacz.armory.ArmoryKind;
import com.more_recipes.even_more_recipes.tacz.armory.ArmoryMachineBlock;
import com.more_recipes.even_more_recipes.tacz.armory.ArmoryMachineBlockEntity;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.Machine;
import com.simibubi.create.api.behaviour.movement.MovementBehaviour;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/**
 * Supercompressed machines of chat 3b (guide/systems/compressed.md): the Nature machines (the area machines, the Cellar and
 * the Tank, the Seed Sorter and the Cross-breeder), the Armory machines and the Maintenance / Lubrication ones (attachments,
 * Service Bay, Drip Oiler). Same mechanism as {@link SupercompressedMachines} (they share its entry list): the Compressed
 * class is built with its Compressed flag and reads the Super tier from its block ({@link WorkshopMachines#tierOf}).
 */
public final class SupercompressedMachines3b {

    private SupercompressedMachines3b() {}

    // ---- Nature: the area machines (CropAreaBlockEntity) ---------------------------------------------------------------

    /** One Super area machine: a {@link CropAreaBlock} with the Compressed class of {@code twin}'s block entity. */
    private static <BE extends CropAreaBlockEntity> Machine<CropAreaBlock<BE>, BE> area(CropMachines.Pair<BE> twin, Class<BE> beClass,
            CropMachines.Factory<BE> factory, MapColor colour) {
        String id = "supercompressed_" + twin.compressed().block().getId().getPath().substring("compressed_".length());
        @SuppressWarnings("unchecked")
        Machine<CropAreaBlock<BE>, BE>[] self = new Machine[1];
        self[0] = SupercompressedMachines.addNoArm(twin.compressed().block(), id,
            props -> new CropAreaBlock<>(props, beClass, () -> self[0].type().get()),
            (type, pos, state) -> factory.create(type, pos, state, true),
            WorkshopMachines.properties(colour), SupercompressedMachines3b::areaCaps);
        return self[0];
    }

    private static void areaCaps(RegisterCapabilitiesEvent event, BlockEntityType<? extends CropAreaBlockEntity> type) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, type, (be, side) -> side == Direction.DOWN ? null : be.handler());
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, type, (be, side) -> side == Direction.DOWN ? null : be.fluidHandler());
    }

    public static final Machine<CropAreaBlock<CropHarvesterBlockEntity>, CropHarvesterBlockEntity> CROP_HARVESTER =
        area(CropMachines.HARVESTER, CropHarvesterBlockEntity.class, CropHarvesterBlockEntity::new, MapColor.COLOR_YELLOW);
    public static final Machine<CropAreaBlock<CropPlanterBlockEntity>, CropPlanterBlockEntity> CROP_PLANTER =
        area(CropMachines.PLANTER, CropPlanterBlockEntity.class, CropPlanterBlockEntity::new, MapColor.COLOR_GREEN);
    public static final Machine<CropAreaBlock<TreePlanterBlockEntity>, TreePlanterBlockEntity> TREE_PLANTER =
        area(CropMachines.TREE_PLANTER, TreePlanterBlockEntity.class, TreePlanterBlockEntity::new, MapColor.PLANT);
    public static final Machine<CropAreaBlock<CaneCutterBlockEntity>, CaneCutterBlockEntity> CANE_CUTTER =
        area(CropMachines.CANE_CUTTER, CaneCutterBlockEntity.class, CaneCutterBlockEntity::new, MapColor.COLOR_LIGHT_GREEN);
    public static final Machine<CropAreaBlock<FertilizerSpreaderBlockEntity>, FertilizerSpreaderBlockEntity> FERTILIZER_SPREADER =
        area(CropMachines.SPREADER, FertilizerSpreaderBlockEntity.class, FertilizerSpreaderBlockEntity::new, MapColor.COLOR_BROWN);
    public static final Machine<CropAreaBlock<AnimalBreederBlockEntity>, AnimalBreederBlockEntity> ANIMAL_BREEDER =
        area(CropMachines.BREEDER, AnimalBreederBlockEntity.class, AnimalBreederBlockEntity::new, MapColor.COLOR_ORANGE);
    public static final Machine<CropAreaBlock<MilkerBlockEntity>, MilkerBlockEntity> MILKER =
        area(CropMachines.MILKER, MilkerBlockEntity.class, MilkerBlockEntity::new, MapColor.SNOW);
    public static final Machine<CropAreaBlock<ShearerBlockEntity>, ShearerBlockEntity> SHEARER =
        area(CropMachines.SHEARER, ShearerBlockEntity.class, ShearerBlockEntity::new, MapColor.COLOR_LIGHT_GRAY);
    public static final Machine<CropAreaBlock<EggCollectorBlockEntity>, EggCollectorBlockEntity> EGG_COLLECTOR =
        area(CropMachines.EGG_COLLECTOR, EggCollectorBlockEntity.class, EggCollectorBlockEntity::new, MapColor.SAND);
    public static final Machine<CropAreaBlock<ApiaryBlockEntity>, ApiaryBlockEntity> APIARY =
        area(CropMachines.APIARY, ApiaryBlockEntity.class, ApiaryBlockEntity::new, MapColor.GOLD);
    public static final Machine<CropAreaBlock<IrrigationPumpBlockEntity>, IrrigationPumpBlockEntity> IRRIGATION_PUMP =
        area(CropMachines.PUMP, IrrigationPumpBlockEntity.class, IrrigationPumpBlockEntity::new, MapColor.COLOR_LIGHT_BLUE);

    // ---- Nature: the growing beds and the genetics machines (Workshop base / own class) -------------------------------

    private static void workshopCaps(RegisterCapabilitiesEvent event, BlockEntityType<? extends WorkshopMachineBlockEntity<?>> type) {
        WorkshopMachineBlockEntity.registerCapabilities(event, type);
    }

    private static Machine<GrowingBedBlock, GrowingBedBlockEntity> bed(Supplier<? extends Block> twin, String id, boolean tank, MapColor colour) {
        @SuppressWarnings("unchecked")
        Machine<GrowingBedBlock, GrowingBedBlockEntity>[] self = new Machine[1];
        self[0] = SupercompressedMachines.add(twin, id,
            props -> new GrowingBedBlock(props, true, () -> self[0].type().get()),
            (type, pos, state) -> new GrowingBedBlockEntity(type, pos, state, true,
                tank ? GrowingBeds.TANK_GROWING : GrowingBeds.CELLAR_GROWING, tank),
            WorkshopMachines.properties(colour), SupercompressedMachines3b::workshopCaps);
        return self[0];
    }

    public static final Machine<GrowingBedBlock, GrowingBedBlockEntity> MUSHROOM_CELLAR =
        bed(GrowingBeds.COMPRESSED_CELLAR.block(), "supercompressed_mushroom_cellar", false, MapColor.TERRACOTTA_BROWN);
    public static final Machine<GrowingBedBlock, GrowingBedBlockEntity> KELP_TANK =
        bed(GrowingBeds.COMPRESSED_TANK.block(), "supercompressed_kelp_tank", true, MapColor.COLOR_CYAN);

    private static Machine<GeneticsBlock, GeneticsBlockEntity> genetics(Supplier<? extends Block> twin, String id, boolean breeder, MapColor colour) {
        @SuppressWarnings("unchecked")
        Machine<GeneticsBlock, GeneticsBlockEntity>[] self = new Machine[1];
        self[0] = SupercompressedMachines.addNoArm(twin, id,
            props -> new GeneticsBlock(props, () -> self[0].type().get()),
            (type, pos, state) -> new GeneticsBlockEntity(type, pos, state, breeder, true),
            WorkshopMachines.properties(colour),
            (event, type) -> event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, type,
                (be, side) -> side == Direction.DOWN ? null : be.handler()));
        return self[0];
    }

    public static final Machine<GeneticsBlock, GeneticsBlockEntity> SEED_SORTER =
        genetics(GeneticsMachines.COMPRESSED_SORTER.block(), "supercompressed_seed_sorter", false, MapColor.PLANT);
    public static final Machine<GeneticsBlock, GeneticsBlockEntity> CROSS_BREEDER =
        genetics(GeneticsMachines.COMPRESSED_BREEDER.block(), "supercompressed_cross_breeder", true, MapColor.CRIMSON_NYLIUM);

    // ---- Armory (ArmoryMachineBlockEntity: a Workshop-base machine) ---------------------------------------------------

    private static final Map<ArmoryKind, Machine<ArmoryMachineBlock, ArmoryMachineBlockEntity>> ARMORY = new EnumMap<>(ArmoryKind.class);

    static {
        for (ArmoryKind kind : ArmoryKind.values())
            ARMORY.put(kind, SupercompressedMachines.add(Armory.compressedMachine(kind).block(), "supercompressed_" + kind.id,
                props -> new ArmoryMachineBlock(props, kind, true),
                (type, pos, state) -> kind.cuts() ? new ArmoryMachineBlockEntity.Cutting(type, pos, state, true)
                    : new ArmoryMachineBlockEntity(type, pos, state, true),
                WorkshopMachines.properties(kind.colour), SupercompressedMachines3b::workshopCaps));
    }

    /** The Supercompressed machine of an Armory kind. */
    public static Machine<ArmoryMachineBlock, ArmoryMachineBlockEntity> armory(ArmoryKind kind) {
        return ARMORY.get(kind);
    }

    // ---- Maintenance attachments, Service Bay, Drip Oiler -------------------------------------------------------------

    private static void attachmentCaps(RegisterCapabilitiesEvent event, BlockEntityType<BuffAttachmentBlockEntity> type) {
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, type, (be, side) -> be.fluidHandler(side));
    }

    private static Machine<CompressedBuffAttachmentBlock, BuffAttachmentBlockEntity> attachment(Supplier<? extends Block> twin, String id,
            BuffChannel channel, MapColor colour) {
        @SuppressWarnings("unchecked")
        Machine<CompressedBuffAttachmentBlock, BuffAttachmentBlockEntity>[] self = new Machine[1];
        self[0] = SupercompressedMachines.addNoArm(twin, id,
            props -> new CompressedBuffAttachmentBlock(props, () -> self[0].type().get()),
            (type, pos, state) -> new BuffAttachmentBlockEntity(type, pos, state, channel, true),
            BlockBehaviour.Properties.of().mapColor(colour).sound(SoundType.METAL).strength(3.0f, 6.0f),
            SupercompressedMachines3b::attachmentCaps);
        return self[0];
    }

    public static final Machine<CompressedBuffAttachmentBlock, BuffAttachmentBlockEntity> COOLANT_JACKET =
        attachment(BuffAttachments.COMPRESSED_COOLANT_JACKET, "supercompressed_coolant_jacket", BuffChannel.COOLING, MapColor.COLOR_ORANGE);
    public static final Machine<CompressedBuffAttachmentBlock, BuffAttachmentBlockEntity> CUTTING_FLUID_NOZZLE =
        attachment(BuffAttachments.COMPRESSED_CUTTING_FLUID_NOZZLE, "supercompressed_cutting_fluid_nozzle", BuffChannel.CUTTING,
            MapColor.COLOR_ORANGE);
    public static final Machine<CompressedBuffAttachmentBlock, BuffAttachmentBlockEntity> OXYGEN_LANCE =
        attachment(BuffAttachments.COMPRESSED_OXYGEN_LANCE, "supercompressed_oxygen_lance", BuffChannel.FUEL, MapColor.METAL);

    public static final Machine<CompressedDripOilerBlock, DripOilerBlockEntity> DRIP_OILER =
        SupercompressedMachines.addNoArm(DripOilers.COMPRESSED_DRIP_OILER, "supercompressed_drip_oiler",
            props -> new CompressedDripOilerBlock(props, () -> SupercompressedMachines3b.DRIP_OILER.type().get()),
            (type, pos, state) -> new DripOilerBlockEntity(type, pos, state, true),
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).sound(SoundType.METAL).strength(3.0f, 6.0f),
            (event, type) -> event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, type, (be, side) -> be.fluidHandler(side)));

    public static final Machine<ServiceBayBlock, ServiceBayBlockEntity> SERVICE_BAY =
        SupercompressedMachines.addNoArm(ServiceBays.COMPRESSED_SERVICE_BAY, "supercompressed_service_bay",
            props -> new ServiceBayBlock(props, () -> SupercompressedMachines3b.SERVICE_BAY.type().get()),
            (type, pos, state) -> new ServiceBayBlockEntity(type, pos, state, true),
            BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).mapColor(MapColor.COLOR_GRAY).noOcclusion(),
            (event, type) -> {
                // Every face but the two shaft ends.
                event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, type,
                    (be, side) -> side != null && side.getAxis() == be.getBlockState().getValue(ServiceBayBlock.AXIS)
                        ? null : be.fluidHandler());
                event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, type,
                    (be, side) -> side != null && side.getAxis() == be.getBlockState().getValue(ServiceBayBlock.AXIS)
                        ? null : be.items());
            });

    /** Loads this class so its entries register (called by {@link SupercompressedMachines#init()}). */
    public static void init() {}

    /** Inside enqueueWork, after {@link SupercompressedMachines#commonSetup()}: mounted behaviours (Service Bay, Drip Oiler). */
    public static void commonSetup() {
        MovementBehaviour.REGISTRY.register(SERVICE_BAY.block().get(), new ServiceBayMovementBehaviour(CompressionTier.SUPER));
        MovementBehaviour.REGISTRY.register(DRIP_OILER.block().get(), new DripOilerMovementBehaviour(
            DripOilerBlockEntity.OIL_CAPACITY * CompressionTier.SUPER.tanks(DripOilerBlockEntity.COMPRESSED_FACTOR),
            DripOilerBlockEntity.SPENT_CAPACITY * CompressionTier.SUPER.tanks(DripOilerBlockEntity.COMPRESSED_FACTOR)));
    }

    /** The kinetic Nature machines with a spinning partial model (client renderers and visuals). */
    public static List<Machine<?, ?>> spinning() {
        return List.of(CROP_HARVESTER, CROP_PLANTER, TREE_PLANTER, CANE_CUTTER, FERTILIZER_SPREADER, ANIMAL_BREEDER, MILKER, SHEARER,
            EGG_COLLECTOR, APIARY, IRRIGATION_PUMP, MUSHROOM_CELLAR, KELP_TANK, SEED_SORTER, CROSS_BREEDER);
    }

    /** Every machine of this class (for the client and JEI hooks). */
    public static List<Machine<?, ?>> all() {
        List<Machine<?, ?>> all = new java.util.ArrayList<>(List.of(CROP_HARVESTER, CROP_PLANTER, TREE_PLANTER, CANE_CUTTER,
            FERTILIZER_SPREADER, ANIMAL_BREEDER, MILKER, SHEARER, EGG_COLLECTOR, APIARY, IRRIGATION_PUMP, MUSHROOM_CELLAR, KELP_TANK,
            SEED_SORTER, CROSS_BREEDER, COOLANT_JACKET, CUTTING_FLUID_NOZZLE, OXYGEN_LANCE, DRIP_OILER, SERVICE_BAY));
        all.addAll(ARMORY.values());
        return all;
    }
}
