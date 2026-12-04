package com.more_recipes.even_more_recipes.network;

import static com.more_recipes.even_more_recipes.CreateEvenMoreRecipes.BLOCKS;
import static com.more_recipes.even_more_recipes.CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES;
import static com.more_recipes.even_more_recipes.CreateEvenMoreRecipes.ITEMS;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.network.crate.CargoCrateItem;
import com.more_recipes.even_more_recipes.network.crate.CargoPackagerBlock;
import com.more_recipes.even_more_recipes.network.crate.CargoPackagerBlockEntity;
import com.more_recipes.even_more_recipes.network.frogport.CargoFrogportBlock;
import com.more_recipes.even_more_recipes.network.frogport.CargoFrogportBlockEntity;
import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.network.monitor.NetworkMonitorBlock;
import com.more_recipes.even_more_recipes.network.monitor.NetworkMonitorBlockEntity;
import com.more_recipes.even_more_recipes.network.monitor.NetworkMonitorDisplaySource;
import com.more_recipes.even_more_recipes.network.port.ProductionPortBlock;
import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.api.registry.CreateRegistries;
import net.neoforged.neoforge.registries.DeferredRegister;
import com.more_recipes.even_more_recipes.network.port.ProductionPortBlockEntity;
import com.more_recipes.even_more_recipes.network.postbox.CargoPostboxBlock;
import com.simibubi.create.content.logistics.packagerLink.LogisticallyLinkedBlockItem;
import com.more_recipes.even_more_recipes.network.postbox.CargoPostboxBlockEntity;
import com.simibubi.create.content.logistics.packagePort.PackagePortItem;
import com.simibubi.create.content.processing.sequenced.SequencedAssemblyItem;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * The Network tier: logistics blocks crafted with the teal Network Mechanism (sequenced assembly on a Parallel
 * Mechanism). They make Create's package network keep up with the Parallel machines: Cargo Crates (27-slot packages)
 * and the heavy lane that carries them, the Production Port, the Smart Logistics Node and the Network Monitor.
 * No Compressed versions. Loading this class adds its entries to the shared registers.
 */
public final class NetworkTier {

    // Network Mechanism (recipe/sequenced_assembly/network_mechanism.json).
    public static final DeferredItem<Item> NETWORK_MECHANISM = ITEMS.registerSimpleItem("network_mechanism");
    public static final DeferredItem<SequencedAssemblyItem> INCOMPLETE_NETWORK_MECHANISM = ITEMS.registerItem(
        "incomplete_network_mechanism", SequencedAssemblyItem::new, new Item.Properties().stacksTo(1));

    // Cargo Crate: a 27-slot package (see crate/CargoCrates).
    public static final DeferredItem<CargoCrateItem> CARGO_CRATE = ITEMS.registerItem(
        "cargo_crate", CargoCrateItem::new, new Item.Properties().stacksTo(1));

    // Cargo Packager: a Compressed Packager that packs Cargo Crates.
    public static final DeferredBlock<CargoPackagerBlock> CARGO_PACKAGER = BLOCKS.registerBlock(
        "cargo_packager",
        CargoPackagerBlock::new,
        BlockBehaviour.Properties.ofFullCopy(Blocks.GOLD_BLOCK)
            .noOcclusion()
            .isRedstoneConductor((state, level, pos) -> false)
            .mapColor(MapColor.COLOR_CYAN)
            .sound(SoundType.NETHERITE_BLOCK));

    public static final DeferredItem<BlockItem> CARGO_PACKAGER_ITEM = ITEMS.registerSimpleBlockItem(CARGO_PACKAGER);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CargoPackagerBlockEntity>> CARGO_PACKAGER_BE =
        BLOCK_ENTITY_TYPES.register("cargo_packager",
            () -> BlockEntityType.Builder.of(
                (pos, state) -> new CargoPackagerBlockEntity(NetworkTier.CARGO_PACKAGER_BE.get(), pos, state),
                CARGO_PACKAGER.get()).build(null));

    // Reinforced Chain: connects chain conveyors with a longer, faster link that carries crates (see chain/ReinforcedChains).
    public static final DeferredItem<Item> REINFORCED_CHAIN = ITEMS.registerSimpleItem("reinforced_chain");

    // Cargo Frogport: a frogport that carries Cargo Crates, with a 24-block reach and a faster throw.
    public static final DeferredBlock<CargoFrogportBlock> CARGO_FROGPORT = BLOCKS.registerBlock(
        "cargo_frogport",
        CargoFrogportBlock::new,
        BlockBehaviour.Properties.ofFullCopy(Blocks.GOLD_BLOCK)
            .noOcclusion()
            .mapColor(MapColor.COLOR_CYAN)
            .sound(SoundType.NETHERITE_BLOCK));

    // PackagePortItem asks the client for the target picked on a chain conveyor once the block is placed.
    public static final DeferredItem<PackagePortItem> CARGO_FROGPORT_ITEM = ITEMS.registerItem(
        "cargo_frogport", props -> new PackagePortItem(CARGO_FROGPORT.get(), props));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CargoFrogportBlockEntity>> CARGO_FROGPORT_BE =
        BLOCK_ENTITY_TYPES.register("cargo_frogport",
            () -> BlockEntityType.Builder.of(
                (pos, state) -> new CargoFrogportBlockEntity(NetworkTier.CARGO_FROGPORT_BE.get(), pos, state),
                CARGO_FROGPORT.get()).build(null));

    // Cargo Postbox: a train-station postbox that holds Cargo Crates (see postbox/CargoPostboxes).
    public static final DeferredBlock<CargoPostboxBlock> CARGO_POSTBOX = BLOCKS.registerBlock(
        "cargo_postbox",
        CargoPostboxBlock::new,
        BlockBehaviour.Properties.ofFullCopy(Blocks.STRIPPED_SPRUCE_WOOD).mapColor(MapColor.COLOR_CYAN));

    public static final DeferredItem<PackagePortItem> CARGO_POSTBOX_ITEM = ITEMS.registerItem(
        "cargo_postbox", props -> new PackagePortItem(CARGO_POSTBOX.get(), props));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CargoPostboxBlockEntity>> CARGO_POSTBOX_BE =
        BLOCK_ENTITY_TYPES.register("cargo_postbox",
            () -> BlockEntityType.Builder.of(
                (pos, state) -> new CargoPostboxBlockEntity(NetworkTier.CARGO_POSTBOX_BE.get(), pos, state),
                CARGO_POSTBOX.get()).build(null));

    // Production Port: a packager that keeps the machine it faces supplied from its network (see port/).
    public static final DeferredBlock<ProductionPortBlock> PRODUCTION_PORT = BLOCKS.registerBlock(
        "production_port",
        ProductionPortBlock::new,
        BlockBehaviour.Properties.ofFullCopy(Blocks.GOLD_BLOCK)
            .noOcclusion()
            .isRedstoneConductor((state, level, pos) -> false)
            .mapColor(MapColor.COLOR_CYAN)
            .sound(SoundType.NETHERITE_BLOCK));

    /** Tuned to a network like a Factory Gauge: click a Stock Link or Stock Ticker with it before placing. */
    public static final DeferredItem<LogisticallyLinkedBlockItem> PRODUCTION_PORT_ITEM = ITEMS.registerItem(
        "production_port", props -> new LogisticallyLinkedBlockItem(PRODUCTION_PORT.get(), props));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ProductionPortBlockEntity>> PRODUCTION_PORT_BE =
        BLOCK_ENTITY_TYPES.register("production_port",
            () -> BlockEntityType.Builder.of(
                (pos, state) -> new ProductionPortBlockEntity(NetworkTier.PRODUCTION_PORT_BE.get(), pos, state),
                PRODUCTION_PORT.get()).build(null));

    // Network Monitor: a desk tuned to a network; a Display Link on it shows ports, orders or a summary.
    public static final DeferredBlock<NetworkMonitorBlock> NETWORK_MONITOR = BLOCKS.registerBlock(
        "network_monitor",
        NetworkMonitorBlock::new,
        BlockBehaviour.Properties.ofFullCopy(Blocks.ANDESITE)
            .noOcclusion()
            .mapColor(MapColor.COLOR_CYAN)
            .sound(SoundType.WOOD));

    public static final DeferredItem<LogisticallyLinkedBlockItem> NETWORK_MONITOR_ITEM = ITEMS.registerItem(
        "network_monitor", props -> new LogisticallyLinkedBlockItem(NETWORK_MONITOR.get(), props));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<NetworkMonitorBlockEntity>> NETWORK_MONITOR_BE =
        BLOCK_ENTITY_TYPES.register("network_monitor",
            () -> BlockEntityType.Builder.of(
                (pos, state) -> new NetworkMonitorBlockEntity(NetworkTier.NETWORK_MONITOR_BE.get(), pos, state),
                NETWORK_MONITOR.get()).build(null));

    public static final DeferredRegister<DisplaySource> DISPLAY_SOURCES =
        DeferredRegister.create(CreateRegistries.DISPLAY_SOURCE, CreateEvenMoreRecipes.MODID);

    public static final DeferredHolder<DisplaySource, NetworkMonitorDisplaySource> NETWORK_MONITOR_SOURCE =
        DISPLAY_SOURCES.register("network_monitor", NetworkMonitorDisplaySource::new);

    private NetworkTier() {}

    /** Called from the mod constructor. */
    public static void register(IEventBus modEventBus) {
        DISPLAY_SOURCES.register(modEventBus);
    }

    /** Called inside commonSetup's enqueueWork. */
    public static void commonSetup() {
        DisplaySource.BY_BLOCK.add(NETWORK_MONITOR.get(), NETWORK_MONITOR_SOURCE.get());
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        CargoPackagerBlockEntity.registerCargoCapabilities(event, CARGO_PACKAGER_BE.get());
        CargoFrogportBlockEntity.registerCargoCapabilities(event, CARGO_FROGPORT_BE.get());
        CargoPostboxBlockEntity.registerCargoCapabilities(event, CARGO_POSTBOX_BE.get());
        ProductionPortBlockEntity.registerPortCapabilities(event, PRODUCTION_PORT_BE.get());
    }

    public static List<DeferredItem<? extends Item>> tabItems() {
        List<DeferredItem<? extends Item>> items = new ArrayList<>();
        items.add(NETWORK_MECHANISM);
        items.add(CARGO_PACKAGER_ITEM);
        items.add(REINFORCED_CHAIN);
        items.add(CARGO_FROGPORT_ITEM);
        items.add(CARGO_POSTBOX_ITEM);
        items.add(PRODUCTION_PORT_ITEM);
        items.add(NETWORK_MONITOR_ITEM);
        items.add(com.more_recipes.even_more_recipes.logistics_node.LogisticsNodes.SMART_ITEM);
        return items;
    }
}
