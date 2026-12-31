package com.more_recipes.even_more_recipes.indlog.twins;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.compressed_kinetics.CompressionTier;
import com.more_recipes.even_more_recipes.indlog.IndLog;
import com.more_recipes.even_more_recipes.indlog.bulk.PumpingStationBlock;
import com.more_recipes.even_more_recipes.indlog.bulk.PumpingStationBlockEntity;
import com.more_recipes.even_more_recipes.indlog.feeder.LineFeederBlock;
import com.more_recipes.even_more_recipes.indlog.feeder.LineFeederBlockEntity;
import com.more_recipes.even_more_recipes.indlog.freight.ContainerPackagerBlock;
import com.more_recipes.even_more_recipes.indlog.freight.ContainerPackagerBlockEntity;
import com.more_recipes.even_more_recipes.network.crate.CargoPackagerBlockEntity;
import com.more_recipes.even_more_recipes.network.port.ProductionPortBlockEntity;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.Machine;
import com.simibubi.create.content.logistics.packagerLink.LogisticallyLinkedBlockItem;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/**
 * Industrial Logistics chat 5: Compressed and Supercompressed twins of the Line Feeder, the Container Packager and the
 * Pumping Station. Same classes as the plain machines, told apart by {@link TieredLogistics#logisticsTier()} (read from
 * the block, so the numbers come from {@link TieredLogistics#throughput}, {@link CompressionTier#speedFactor()} and the
 * Line Feeder's batch limit).
 */
public final class IndTwins {

    // Line Feeder: Batches up to 256 / 1024, orders every 20 / 13 ticks.
    public static final DeferredBlock<LineFeederBlock> COMPRESSED_LINE_FEEDER = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "compressed_line_feeder",
        p -> new LineFeederBlock(p, CompressionTier.COMPRESSED, () -> IndTwins.COMPRESSED_LINE_FEEDER_BE.get()),
        IndLog.packager(MapColor.COLOR_BLUE));
    public static final DeferredItem<LogisticallyLinkedBlockItem> COMPRESSED_LINE_FEEDER_ITEM = CreateEvenMoreRecipes.ITEMS.registerItem(
        "compressed_line_feeder", props -> new LogisticallyLinkedBlockItem(COMPRESSED_LINE_FEEDER.get(), props));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<LineFeederBlockEntity>> COMPRESSED_LINE_FEEDER_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("compressed_line_feeder",
            () -> BlockEntityType.Builder.of(
                (pos, state) -> new LineFeederBlockEntity(IndTwins.COMPRESSED_LINE_FEEDER_BE.get(), pos, state),
                COMPRESSED_LINE_FEEDER.get()).build(null));

    public static final DeferredBlock<LineFeederBlock> SUPERCOMPRESSED_LINE_FEEDER = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "supercompressed_line_feeder",
        p -> new LineFeederBlock(p, CompressionTier.SUPER, () -> IndTwins.SUPERCOMPRESSED_LINE_FEEDER_BE.get()),
        IndLog.packager(MapColor.COLOR_PINK));
    public static final DeferredItem<LogisticallyLinkedBlockItem> SUPERCOMPRESSED_LINE_FEEDER_ITEM = CreateEvenMoreRecipes.ITEMS.registerItem(
        "supercompressed_line_feeder", props -> new LogisticallyLinkedBlockItem(SUPERCOMPRESSED_LINE_FEEDER.get(), props));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<LineFeederBlockEntity>> SUPERCOMPRESSED_LINE_FEEDER_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("supercompressed_line_feeder",
            () -> BlockEntityType.Builder.of(
                (pos, state) -> new LineFeederBlockEntity(IndTwins.SUPERCOMPRESSED_LINE_FEEDER_BE.get(), pos, state),
                SUPERCOMPRESSED_LINE_FEEDER.get()).build(null));

    // Container Packager: packs 2x / 3x as fast (on top of a Packager Drive).
    public static final DeferredBlock<ContainerPackagerBlock> COMPRESSED_CONTAINER_PACKAGER = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "compressed_container_packager",
        p -> new ContainerPackagerBlock(p, CompressionTier.COMPRESSED, () -> IndTwins.COMPRESSED_CONTAINER_PACKAGER_BE.get()),
        IndLog.packager(MapColor.GOLD));
    public static final DeferredItem<BlockItem> COMPRESSED_CONTAINER_PACKAGER_ITEM =
        CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(COMPRESSED_CONTAINER_PACKAGER);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ContainerPackagerBlockEntity>> COMPRESSED_CONTAINER_PACKAGER_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("compressed_container_packager",
            () -> BlockEntityType.Builder.of(
                (pos, state) -> new ContainerPackagerBlockEntity(IndTwins.COMPRESSED_CONTAINER_PACKAGER_BE.get(), pos, state),
                COMPRESSED_CONTAINER_PACKAGER.get()).build(null));

    public static final DeferredBlock<ContainerPackagerBlock> SUPERCOMPRESSED_CONTAINER_PACKAGER = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "supercompressed_container_packager",
        p -> new ContainerPackagerBlock(p, CompressionTier.SUPER, () -> IndTwins.SUPERCOMPRESSED_CONTAINER_PACKAGER_BE.get()),
        IndLog.packager(MapColor.COLOR_RED));
    public static final DeferredItem<BlockItem> SUPERCOMPRESSED_CONTAINER_PACKAGER_ITEM =
        CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(SUPERCOMPRESSED_CONTAINER_PACKAGER);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ContainerPackagerBlockEntity>> SUPERCOMPRESSED_CONTAINER_PACKAGER_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("supercompressed_container_packager",
            () -> BlockEntityType.Builder.of(
                (pos, state) -> new ContainerPackagerBlockEntity(IndTwins.SUPERCOMPRESSED_CONTAINER_PACKAGER_BE.get(), pos, state),
                SUPERCOMPRESSED_CONTAINER_PACKAGER.get()).build(null));

    // Pumping Station: 8x / 24x the flow per RPM, 8x / 32x the stress.
    public static final Machine<PumpingStationBlock, PumpingStationBlockEntity> COMPRESSED_PUMPING_STATION = WorkshopMachines.register(
        "compressed_pumping_station",
        p -> new PumpingStationBlock(p, CompressionTier.COMPRESSED, () -> IndTwins.COMPRESSED_PUMPING_STATION.type().get()),
        PumpingStationBlockEntity::new, WorkshopMachines.properties(MapColor.COLOR_BLUE));

    public static final Machine<PumpingStationBlock, PumpingStationBlockEntity> SUPERCOMPRESSED_PUMPING_STATION = WorkshopMachines.register(
        "supercompressed_pumping_station",
        p -> new PumpingStationBlock(p, CompressionTier.SUPER, () -> IndTwins.SUPERCOMPRESSED_PUMPING_STATION.type().get()),
        PumpingStationBlockEntity::new, WorkshopMachines.properties(MapColor.COLOR_PINK));

    private IndTwins() {}

    /** Loads the class (the registrations above happen in its static initialiser). */
    public static void init() {}

    /** In {@code commonSetup}'s {@code enqueueWork}. */
    public static void commonSetup() {
        WorkshopMachines.stress(COMPRESSED_PUMPING_STATION.block(),
            PumpingStationBlockEntity.STRESS_IMPACT * CompressionTier.COMPRESSED.stressFactor(), false);
        WorkshopMachines.stress(SUPERCOMPRESSED_PUMPING_STATION.block(),
            PumpingStationBlockEntity.STRESS_IMPACT * CompressionTier.SUPER.stressFactor(), false);
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        ProductionPortBlockEntity.registerPortCapabilities(event, COMPRESSED_LINE_FEEDER_BE.get());
        ProductionPortBlockEntity.registerPortCapabilities(event, SUPERCOMPRESSED_LINE_FEEDER_BE.get());
        CargoPackagerBlockEntity.registerCargoCapabilities(event, COMPRESSED_CONTAINER_PACKAGER_BE.get());
        CargoPackagerBlockEntity.registerCargoCapabilities(event, SUPERCOMPRESSED_CONTAINER_PACKAGER_BE.get());
    }

    public static List<DeferredItem<? extends Item>> tabItems() {
        return List.of(COMPRESSED_LINE_FEEDER_ITEM, SUPERCOMPRESSED_LINE_FEEDER_ITEM, COMPRESSED_CONTAINER_PACKAGER_ITEM,
            SUPERCOMPRESSED_CONTAINER_PACKAGER_ITEM, COMPRESSED_PUMPING_STATION.item(), SUPERCOMPRESSED_PUMPING_STATION.item());
    }
}
