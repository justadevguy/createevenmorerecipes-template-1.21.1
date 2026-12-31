package com.more_recipes.even_more_recipes.logistics2;

import static com.more_recipes.even_more_recipes.CreateEvenMoreRecipes.BLOCKS;
import static com.more_recipes.even_more_recipes.CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES;
import static com.more_recipes.even_more_recipes.CreateEvenMoreRecipes.ITEMS;

import java.util.List;
import java.util.UUID;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.advanced_logistics.TooltipBlockItem;
import com.more_recipes.even_more_recipes.logistics2.fluid.CanisterPackagerBlock;
import com.more_recipes.even_more_recipes.logistics2.fluid.FluidPackagerBlockEntity;
import com.more_recipes.even_more_recipes.logistics2.fluid.TankDisplaySource;
import com.more_recipes.even_more_recipes.logistics2.fluid.TankLevelGaugeBlock;
import com.more_recipes.even_more_recipes.logistics2.fluid.TankLevelGaugeBlockEntity;
import com.more_recipes.even_more_recipes.logistics2.fluid.TankPortBlockEntity;
import com.more_recipes.even_more_recipes.logistics2.inline.InlineBlockEntity;
import com.more_recipes.even_more_recipes.logistics2.link.RankedLinkBlock;
import com.more_recipes.even_more_recipes.logistics2.locker.ParcelLockerBlock;
import com.more_recipes.even_more_recipes.logistics2.locker.ParcelLockerBlockEntity;
import com.more_recipes.even_more_recipes.logistics2.orders.OrderReaderBlock;
import com.more_recipes.even_more_recipes.logistics2.orders.OrderReaderBlockEntity;
import com.more_recipes.even_more_recipes.logistics2.orders.OrderRemoteItem;
import com.more_recipes.even_more_recipes.logistics2.orders.OrderSlipData;
import com.more_recipes.even_more_recipes.logistics2.orders.OrderSlipItem;
import com.more_recipes.even_more_recipes.logistics2.relabeler.AddressRelabelerBlock;
import com.more_recipes.even_more_recipes.logistics2.relabeler.AddressRelabelerBlockEntity;
import com.more_recipes.even_more_recipes.logistics2.scanner.PackageScannerBlock;
import com.more_recipes.even_more_recipes.logistics2.scanner.PackageScannerBlockEntity;
import com.more_recipes.even_more_recipes.logistics2.scanner.PackageScannerSources;
import com.more_recipes.even_more_recipes.logistics2.manifold.SortingManifoldBlock;
import com.more_recipes.even_more_recipes.logistics2.manifold.SortingManifoldBlockEntity;
import com.more_recipes.even_more_recipes.logistics2.sensor.StockSensorBlock;
import com.more_recipes.even_more_recipes.logistics2.sensor.StockSensorBlockEntity;
import com.more_recipes.even_more_recipes.logistics2.sensor.StockSensorDisplaySource;
import com.simibubi.create.api.registry.CreateRegistries;
import com.simibubi.create.content.logistics.packagePort.PackagePortItem;
import com.simibubi.create.content.logistics.packagerLink.LogisticallyLinkedBlockItem;
import com.simibubi.create.content.logistics.packagerLink.PackagerLinkBlockEntity;
import com.simibubi.create.api.behaviour.display.DisplaySource;

import com.mojang.serialization.Codec;

import net.minecraft.core.UUIDUtil;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/**
 * Logistics II, chats 1 to 3; chat 4 (package tubes) is in {@code tube/PackageTubes}, chat 5 in {@code gateway/LogisticsGateways}
 * (Network Gateway) and {@code cannon/PackageCannons} (Package Cannons, Landing Net) (chat 2 is the middle of this class: relabeler, scanner, locker, orders; chat 3 the end:
 * Fluid Packager, Tank Port, Tank Level Gauge, in {@code fluid/}). Chat 1: Priority Link and Reserve Link (Stock Links that are asked first / last), Stock Sensor (network
 * stock to redstone), Sorting Manifold (a one-block multi-filter splitter). The Switch Node and Balancer Node are
 * Logistics Nodes and live in {@code logistics_node/} ({@code LogisticsNodes.SWITCH_ITEM}, {@code BALANCER_ITEM}).
 * Notes: {@code guide/systems/logistics2.md}.
 */
public final class Logistics2 {

    // Priority Link: asked before every other link (see link/LinkRanking).
    public static final DeferredBlock<RankedLinkBlock> PRIORITY_LINK = BLOCKS.registerBlock(
        "priority_link",
        props -> new RankedLinkBlock(props, -1, () -> Logistics2.PRIORITY_LINK_BE.get()),
        BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).mapColor(MapColor.GOLD).sound(SoundType.NETHERITE_BLOCK));

    public static final DeferredItem<LogisticallyLinkedBlockItem> PRIORITY_LINK_ITEM = ITEMS.registerItem(
        "priority_link", props -> new LogisticallyLinkedBlockItem(PRIORITY_LINK.get(), props));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PackagerLinkBlockEntity>> PRIORITY_LINK_BE =
        BLOCK_ENTITY_TYPES.register("priority_link",
            () -> BlockEntityType.Builder.of(
                (pos, state) -> new PackagerLinkBlockEntity(Logistics2.PRIORITY_LINK_BE.get(), pos, state),
                PRIORITY_LINK.get()).build(null));

    // Reserve Link: asked after every other link.
    public static final DeferredBlock<RankedLinkBlock> RESERVE_LINK = BLOCKS.registerBlock(
        "reserve_link",
        props -> new RankedLinkBlock(props, 1, () -> Logistics2.RESERVE_LINK_BE.get()),
        BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).mapColor(MapColor.COLOR_GRAY).sound(SoundType.NETHERITE_BLOCK));

    public static final DeferredItem<LogisticallyLinkedBlockItem> RESERVE_LINK_ITEM = ITEMS.registerItem(
        "reserve_link", props -> new LogisticallyLinkedBlockItem(RESERVE_LINK.get(), props));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PackagerLinkBlockEntity>> RESERVE_LINK_BE =
        BLOCK_ENTITY_TYPES.register("reserve_link",
            () -> BlockEntityType.Builder.of(
                (pos, state) -> new PackagerLinkBlockEntity(Logistics2.RESERVE_LINK_BE.get(), pos, state),
                RESERVE_LINK.get()).build(null));

    // Stock Sensor: tuned to a network like a Factory Gauge; gives redstone for the stock of one item.
    public static final DeferredBlock<StockSensorBlock> STOCK_SENSOR = BLOCKS.registerBlock(
        "stock_sensor",
        StockSensorBlock::new,
        BlockBehaviour.Properties.ofFullCopy(Blocks.ANDESITE).noOcclusion().mapColor(MapColor.TERRACOTTA_BLUE)
            .sound(SoundType.NETHERITE_BLOCK).lightLevel(state -> state.getValue(StockSensorBlock.POWERED) ? 5 : 0));

    public static final DeferredItem<LogisticallyLinkedBlockItem> STOCK_SENSOR_ITEM = ITEMS.registerItem(
        "stock_sensor", props -> new LogisticallyLinkedBlockItem(STOCK_SENSOR.get(), props));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<StockSensorBlockEntity>> STOCK_SENSOR_BE =
        BLOCK_ENTITY_TYPES.register("stock_sensor",
            () -> BlockEntityType.Builder.of(
                (pos, state) -> new StockSensorBlockEntity(Logistics2.STOCK_SENSOR_BE.get(), pos, state),
                STOCK_SENSOR.get()).build(null));

    public static final DeferredRegister<DisplaySource> DISPLAY_SOURCES =
        DeferredRegister.create(CreateRegistries.DISPLAY_SOURCE, CreateEvenMoreRecipes.MODID);

    public static final DeferredHolder<DisplaySource, StockSensorDisplaySource> STOCK_SENSOR_SOURCE =
        DISPLAY_SOURCES.register("stock_sensor", StockSensorDisplaySource::new);

    // Sorting Manifold: a one-block splitter with a filter on every face.
    public static final DeferredBlock<SortingManifoldBlock> SORTING_MANIFOLD = BLOCKS.registerBlock(
        "sorting_manifold",
        SortingManifoldBlock::new,
        BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).mapColor(MapColor.TERRACOTTA_YELLOW).sound(SoundType.NETHERITE_BLOCK));

    public static final DeferredItem<TooltipBlockItem> SORTING_MANIFOLD_ITEM = ITEMS.registerItem(
        "sorting_manifold", props -> new TooltipBlockItem(SORTING_MANIFOLD.get(), props));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SortingManifoldBlockEntity>> SORTING_MANIFOLD_BE =
        BLOCK_ENTITY_TYPES.register("sorting_manifold",
            () -> BlockEntityType.Builder.of(
                (pos, state) -> new SortingManifoldBlockEntity(Logistics2.SORTING_MANIFOLD_BE.get(), pos, state),
                SORTING_MANIFOLD.get()).build(null));

    // ---- Chat 2: Address Relabeler, Package Scanner, Parcel Locker, Order Slip / Reader / Remote ----

    public static final DeferredRegister.DataComponents COMPONENTS =
        DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, CreateEvenMoreRecipes.MODID);

    /** The order saved on an Order Slip. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<OrderSlipData>> ORDER_SLIP_DATA =
        COMPONENTS.registerComponentType("order_slip", b -> b
            .persistent(OrderSlipData.CODEC).networkSynchronized(OrderSlipData.STREAM_CODEC));

    /** The network an Order Remote is tuned to. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<UUID>> ORDER_REMOTE_NETWORK =
        COMPONENTS.registerComponentType("order_remote_network", b -> b
            .persistent(UUIDUtil.CODEC).networkSynchronized(UUIDUtil.STREAM_CODEC));

    /** The bank slot an Order Remote sends next. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> ORDER_REMOTE_SELECTED =
        COMPONENTS.registerComponentType("order_remote_selected", b -> b
            .persistent(Codec.INT).networkSynchronized(ByteBufCodecs.VAR_INT));

    // Address Relabeler: packages pass through and leave with a new address.
    public static final DeferredBlock<AddressRelabelerBlock> ADDRESS_RELABELER = BLOCKS.registerBlock(
        "address_relabeler",
        AddressRelabelerBlock::new,
        BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).mapColor(MapColor.COLOR_ORANGE).sound(SoundType.NETHERITE_BLOCK));

    public static final DeferredItem<TooltipBlockItem> ADDRESS_RELABELER_ITEM = ITEMS.registerItem(
        "address_relabeler", props -> new TooltipBlockItem(ADDRESS_RELABELER.get(), props));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AddressRelabelerBlockEntity>> ADDRESS_RELABELER_BE =
        BLOCK_ENTITY_TYPES.register("address_relabeler",
            () -> BlockEntityType.Builder.of(
                (pos, state) -> new AddressRelabelerBlockEntity(Logistics2.ADDRESS_RELABELER_BE.get(), pos, state),
                ADDRESS_RELABELER.get()).build(null));

    // Package Scanner: reports the packages that pass (redstone, Display Link).
    public static final DeferredBlock<PackageScannerBlock> PACKAGE_SCANNER = BLOCKS.registerBlock(
        "package_scanner",
        PackageScannerBlock::new,
        BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).mapColor(MapColor.COLOR_CYAN).sound(SoundType.NETHERITE_BLOCK)
            .lightLevel(state -> state.getValue(PackageScannerBlock.POWERED) ? 5 : 0));

    public static final DeferredItem<TooltipBlockItem> PACKAGE_SCANNER_ITEM = ITEMS.registerItem(
        "package_scanner", props -> new TooltipBlockItem(PACKAGE_SCANNER.get(), props));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PackageScannerBlockEntity>> PACKAGE_SCANNER_BE =
        BLOCK_ENTITY_TYPES.register("package_scanner",
            () -> BlockEntityType.Builder.of(
                (pos, state) -> new PackageScannerBlockEntity(Logistics2.PACKAGE_SCANNER_BE.get(), pos, state),
                PACKAGE_SCANNER.get()).build(null));

    public static final DeferredHolder<DisplaySource, PackageScannerSources.LastAddress> PACKAGE_SCANNER_LAST_SOURCE =
        DISPLAY_SOURCES.register("package_scanner_last", PackageScannerSources.LastAddress::new);

    public static final DeferredHolder<DisplaySource, PackageScannerSources.Count> PACKAGE_SCANNER_COUNT_SOURCE =
        DISPLAY_SOURCES.register("package_scanner_count", PackageScannerSources.Count::new);

    // Order Slip: a saved order on a card.
    public static final DeferredItem<OrderSlipItem> ORDER_SLIP = ITEMS.registerItem(
        "order_slip", OrderSlipItem::new, new Item.Properties().stacksTo(16));

    // Order Reader: sends the order of every slip that goes through it.
    public static final DeferredBlock<OrderReaderBlock> ORDER_READER = BLOCKS.registerBlock(
        "order_reader",
        OrderReaderBlock::new,
        BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).mapColor(MapColor.COLOR_PURPLE).sound(SoundType.NETHERITE_BLOCK));

    public static final DeferredItem<LogisticallyLinkedBlockItem> ORDER_READER_ITEM = ITEMS.registerItem(
        "order_reader", props -> new LogisticallyLinkedBlockItem(ORDER_READER.get(), props));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<OrderReaderBlockEntity>> ORDER_READER_BE =
        BLOCK_ENTITY_TYPES.register("order_reader",
            () -> BlockEntityType.Builder.of(
                (pos, state) -> new OrderReaderBlockEntity(Logistics2.ORDER_READER_BE.get(), pos, state),
                ORDER_READER.get()).build(null));

    // Order Remote: a handheld with a bank of slips.
    public static final DeferredItem<OrderRemoteItem> ORDER_REMOTE = ITEMS.registerItem(
        "order_remote", OrderRemoteItem::new, new Item.Properties().stacksTo(1));

    // Parcel Locker: a Compressed Frogport that belongs to one player (address = their name).
    public static final DeferredBlock<ParcelLockerBlock> PARCEL_LOCKER = BLOCKS.registerBlock(
        "parcel_locker",
        ParcelLockerBlock::new,
        BlockBehaviour.Properties.ofFullCopy(Blocks.GOLD_BLOCK).noOcclusion().mapColor(MapColor.COLOR_LIGHT_GREEN)
            .sound(SoundType.NETHERITE_BLOCK));

    // PackagePortItem asks the client for the target picked on a chain conveyor once the block is placed.
    public static final DeferredItem<PackagePortItem> PARCEL_LOCKER_ITEM = ITEMS.registerItem(
        "parcel_locker", props -> new PackagePortItem(PARCEL_LOCKER.get(), props));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ParcelLockerBlockEntity>> PARCEL_LOCKER_BE =
        BLOCK_ENTITY_TYPES.register("parcel_locker",
            () -> BlockEntityType.Builder.of(
                (pos, state) -> new ParcelLockerBlockEntity(Logistics2.PARCEL_LOCKER_BE.get(), pos, state),
                PARCEL_LOCKER.get()).build(null));

    // ---- Chat 3: fluids on the package network (Canisters as the carrier) ----

    // Fluid Packager: a packager on a tank that offers its fluid as filled Canisters.
    public static final DeferredBlock<CanisterPackagerBlock> FLUID_PACKAGER = BLOCKS.registerBlock(
        "fluid_packager",
        props -> new CanisterPackagerBlock(props, () -> Logistics2.FLUID_PACKAGER_BE.get(), true),
        BlockBehaviour.Properties.ofFullCopy(Blocks.GOLD_BLOCK).noOcclusion().isRedstoneConductor((state, level, pos) -> false)
            .mapColor(MapColor.COLOR_LIGHT_BLUE).sound(SoundType.NETHERITE_BLOCK));

    public static final DeferredItem<TooltipBlockItem> FLUID_PACKAGER_ITEM = ITEMS.registerItem(
        "fluid_packager", props -> new TooltipBlockItem(FLUID_PACKAGER.get(), props));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FluidPackagerBlockEntity>> FLUID_PACKAGER_BE =
        BLOCK_ENTITY_TYPES.register("fluid_packager",
            () -> BlockEntityType.Builder.of(
                (pos, state) -> new FluidPackagerBlockEntity(Logistics2.FLUID_PACKAGER_BE.get(), pos, state),
                FLUID_PACKAGER.get()).build(null));

    // Tank Port: empties received canisters into its tank and sends the empties back.
    public static final DeferredBlock<CanisterPackagerBlock> TANK_PORT = BLOCKS.registerBlock(
        "tank_port",
        props -> new CanisterPackagerBlock(props, () -> Logistics2.TANK_PORT_BE.get(), false),
        BlockBehaviour.Properties.ofFullCopy(Blocks.GOLD_BLOCK).noOcclusion().isRedstoneConductor((state, level, pos) -> false)
            .mapColor(MapColor.COLOR_ORANGE).sound(SoundType.NETHERITE_BLOCK));

    public static final DeferredItem<TooltipBlockItem> TANK_PORT_ITEM = ITEMS.registerItem(
        "tank_port", props -> new TooltipBlockItem(TANK_PORT.get(), props));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TankPortBlockEntity>> TANK_PORT_BE =
        BLOCK_ENTITY_TYPES.register("tank_port",
            () -> BlockEntityType.Builder.of(
                (pos, state) -> new TankPortBlockEntity(Logistics2.TANK_PORT_BE.get(), pos, state),
                TANK_PORT.get()).build(null));

    // Tank Level Gauge: redstone and a Display Source for a tank; orders an Order Slip while it is low.
    public static final DeferredBlock<TankLevelGaugeBlock> TANK_LEVEL_GAUGE = BLOCKS.registerBlock(
        "tank_level_gauge",
        TankLevelGaugeBlock::new,
        BlockBehaviour.Properties.ofFullCopy(Blocks.COPPER_BLOCK).noOcclusion().mapColor(MapColor.COLOR_LIGHT_BLUE)
            .sound(SoundType.COPPER).lightLevel(state -> state.getValue(TankLevelGaugeBlock.POWERED) ? 5 : 0));

    public static final DeferredItem<LogisticallyLinkedBlockItem> TANK_LEVEL_GAUGE_ITEM = ITEMS.registerItem(
        "tank_level_gauge", props -> new LogisticallyLinkedBlockItem(TANK_LEVEL_GAUGE.get(), props));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TankLevelGaugeBlockEntity>> TANK_LEVEL_GAUGE_BE =
        BLOCK_ENTITY_TYPES.register("tank_level_gauge",
            () -> BlockEntityType.Builder.of(
                (pos, state) -> new TankLevelGaugeBlockEntity(Logistics2.TANK_LEVEL_GAUGE_BE.get(), pos, state),
                TANK_LEVEL_GAUGE.get()).build(null));

    public static final DeferredHolder<DisplaySource, TankDisplaySource> TANK_LEVEL_SOURCE =
        DISPLAY_SOURCES.register("tank_level", TankDisplaySource::new);

    private Logistics2() {}

    /** Whether the item places a Priority Link or Reserve Link. */
    public static boolean isRankedLinkItem(ItemStack stack) {
        return stack.is(PRIORITY_LINK_ITEM.get()) || stack.is(RESERVE_LINK_ITEM.get())
            || stack.is(com.more_recipes.even_more_recipes.supply.SupplyChain.FLUID_STOCK_LINK_ITEM.get());
    }

    /** Called from the mod constructor; loading this class adds the entries above to the shared registers in time. */
    public static void register(IEventBus modEventBus) {
        com.more_recipes.even_more_recipes.logistics2.tube.PackageTubes.init();
        com.more_recipes.even_more_recipes.logistics2.gateway.LogisticsGateways.init();
        com.more_recipes.even_more_recipes.logistics2.cannon.PackageCannons.init(modEventBus);
        COMPONENTS.register(modEventBus);
        DISPLAY_SOURCES.register(modEventBus);
    }

    /** Called inside commonSetup's enqueueWork. */
    public static void commonSetup() {
        DisplaySource.BY_BLOCK.add(STOCK_SENSOR.get(), STOCK_SENSOR_SOURCE.get());
        DisplaySource.BY_BLOCK.add(PACKAGE_SCANNER.get(), PACKAGE_SCANNER_LAST_SOURCE.get());
        DisplaySource.BY_BLOCK.add(PACKAGE_SCANNER.get(), PACKAGE_SCANNER_COUNT_SOURCE.get());
        DisplaySource.BY_BLOCK.add(FLUID_PACKAGER.get(), TANK_LEVEL_SOURCE.get());
        DisplaySource.BY_BLOCK.add(TANK_PORT.get(), TANK_LEVEL_SOURCE.get());
        DisplaySource.BY_BLOCK.add(TANK_LEVEL_GAUGE.get(), TANK_LEVEL_SOURCE.get());
        com.more_recipes.even_more_recipes.logistics2.tube.PackageTubes.commonSetup();
        com.more_recipes.even_more_recipes.logistics2.gateway.LogisticsGateways.commonSetup();
        com.more_recipes.even_more_recipes.logistics2.cannon.PackageCannons.commonSetup();
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        SortingManifoldBlockEntity.registerCapabilities(event, SORTING_MANIFOLD_BE.get());
        InlineBlockEntity.registerCapabilities(event, ADDRESS_RELABELER_BE.get());
        InlineBlockEntity.registerCapabilities(event, PACKAGE_SCANNER_BE.get());
        InlineBlockEntity.registerCapabilities(event, ORDER_READER_BE.get());
        ParcelLockerBlockEntity.registerLockerCapabilities(event, PARCEL_LOCKER_BE.get());
        FluidPackagerBlockEntity.registerFluidPackagerCapabilities(event, FLUID_PACKAGER_BE.get());
        TankPortBlockEntity.registerPortCapabilities(event, TANK_PORT_BE.get());
        com.more_recipes.even_more_recipes.logistics2.cannon.PackageCannons.registerCapabilities(event);
    }

    public static List<DeferredItem<? extends Item>> tabItems() {
        List<DeferredItem<? extends Item>> items = new java.util.ArrayList<>(List.of(PRIORITY_LINK_ITEM, RESERVE_LINK_ITEM, STOCK_SENSOR_ITEM, SORTING_MANIFOLD_ITEM,
            com.more_recipes.even_more_recipes.logistics_node.LogisticsNodes.SWITCH_ITEM,
            com.more_recipes.even_more_recipes.logistics_node.LogisticsNodes.BALANCER_ITEM,
            ADDRESS_RELABELER_ITEM, PACKAGE_SCANNER_ITEM, PARCEL_LOCKER_ITEM, ORDER_SLIP, ORDER_READER_ITEM, ORDER_REMOTE,
            FLUID_PACKAGER_ITEM, TANK_PORT_ITEM, TANK_LEVEL_GAUGE_ITEM));
        items.addAll(com.more_recipes.even_more_recipes.logistics2.tube.PackageTubes.tabItems());
        items.add(com.more_recipes.even_more_recipes.logistics2.gateway.LogisticsGateways.GATEWAY_ITEM);
        items.addAll(com.more_recipes.even_more_recipes.logistics2.cannon.PackageCannons.tabItems());
        return items;
    }
}
