package com.more_recipes.even_more_recipes.supply;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.logistics2.inline.InlineBlockEntity;
import com.more_recipes.even_more_recipes.logistics2.link.RankedLinkBlock;
import com.more_recipes.even_more_recipes.supply.tracking.*;
import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.api.registry.CreateRegistries;
import com.simibubi.create.content.logistics.packagerLink.LogisticallyLinkedBlockItem;
import com.simibubi.create.content.logistics.packagerLink.PackagerLinkBlockEntity;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import com.mojang.serialization.Codec;
import net.neoforged.neoforge.fluids.SimpleFluidContent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.List;
import java.util.stream.Stream;
import com.more_recipes.even_more_recipes.supply.control.ControlCentre;
import com.more_recipes.even_more_recipes.supply.contracts.Contracts;
import com.more_recipes.even_more_recipes.supply.contracts.DeliveryDockBlockEntity;
import com.more_recipes.even_more_recipes.supply.tracking.LostOfficeBlock;
import com.more_recipes.even_more_recipes.supply.tracking.LostOfficeBlockEntity;
import com.more_recipes.even_more_recipes.supply.tracking.ScanPostBlock;
import com.more_recipes.even_more_recipes.supply.tracking.ScanPostBlockEntity;
import com.more_recipes.even_more_recipes.supply.tracking.TrackingDisplaySources;
import com.more_recipes.even_more_recipes.supply.tracking.TrackingPackets;
import com.more_recipes.even_more_recipes.supply.tracking.TrackingTabletItem;
import com.simibubi.create.AllBlocks;

import static com.more_recipes.even_more_recipes.CreateEvenMoreRecipes.BLOCKS;
import static com.more_recipes.even_more_recipes.CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES;
import static com.more_recipes.even_more_recipes.CreateEvenMoreRecipes.ITEMS;

/** Supply Chain: fluids as stock on Create's logistics network (guide {@code guide/systems/supply-chain.md}). */
public final class SupplyChain {

    private static final DeferredRegister.DataComponents COMPONENTS =
        DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, CreateEvenMoreRecipes.MODID);
    private static final DeferredRegister<DisplaySource> DISPLAY_SOURCES =
        DeferredRegister.create(CreateRegistries.DISPLAY_SOURCE, CreateEvenMoreRecipes.MODID);

    /** The fluid of a stand-in or a marker (amount 1: only the fluid and its components matter). */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<SimpleFluidContent>> FLUID =
        COMPONENTS.registerComponentType("stock_fluid",
            builder -> builder.persistent(SimpleFluidContent.CODEC).networkSynchronized(SimpleFluidContent.STREAM_CODEC));

    /** The virtual entry a fluid has in a network's stock summary (count = mB). Never a physical item. */
    public static final DeferredItem<FluidStockItem> FLUID_STOCK = ITEMS.registerItem(
        "fluid_stock", FluidStockItem::new, new Item.Properties().stacksTo(1));

    /** Set to a fluid and put in a Factory Gauge or Dispensing Tap to name that fluid. */
    public static final DeferredItem<FluidMarkerItem> FLUID_MARKER = ITEMS.registerItem(
        "fluid_marker", FluidMarkerItem::new);

    public static final DeferredBlock<RankedLinkBlock> FLUID_STOCK_LINK = BLOCKS.registerBlock(
        "fluid_stock_link",
        props -> new RankedLinkBlock(props, 0, () -> SupplyChain.FLUID_STOCK_LINK_BE.get()),
        BlockBehaviour.Properties.ofFullCopy(net.minecraft.world.level.block.Blocks.COPPER_BLOCK).noOcclusion()
            .mapColor(MapColor.COLOR_LIGHT_BLUE).sound(SoundType.COPPER));

    /** Rank -1, like the Priority Stock Link: its tank is drawn from first. */
    public static final DeferredBlock<RankedLinkBlock> COMPRESSED_FLUID_STOCK_LINK = BLOCKS.registerBlock(
        "compressed_fluid_stock_link",
        props -> new RankedLinkBlock(props, -1, () -> SupplyChain.FLUID_STOCK_LINK_BE.get()),
        BlockBehaviour.Properties.ofFullCopy(net.minecraft.world.level.block.Blocks.COPPER_BLOCK).noOcclusion()
            .mapColor(MapColor.COLOR_PURPLE).sound(SoundType.COPPER));
    public static final DeferredItem<LogisticallyLinkedBlockItem> COMPRESSED_FLUID_STOCK_LINK_ITEM = ITEMS.registerItem(
        "compressed_fluid_stock_link",
        props -> new LogisticallyLinkedBlockItem(COMPRESSED_FLUID_STOCK_LINK.get(), props));
    public static final DeferredItem<LogisticallyLinkedBlockItem> FLUID_STOCK_LINK_ITEM = ITEMS.registerItem(
        "fluid_stock_link", props -> new LogisticallyLinkedBlockItem(FLUID_STOCK_LINK.get(), props));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PackagerLinkBlockEntity>> FLUID_STOCK_LINK_BE =
        BLOCK_ENTITY_TYPES.register("fluid_stock_link",
            () -> BlockEntityType.Builder.<PackagerLinkBlockEntity>of(
                (pos, state) -> new FluidStockLinkBlockEntity(SupplyChain.FLUID_STOCK_LINK_BE.get(), pos, state),
                FLUID_STOCK_LINK.get(), COMPRESSED_FLUID_STOCK_LINK.get()).build(null));

    public static final DeferredBlock<DispensingTapBlock> DISPENSING_TAP = BLOCKS.registerBlock(
        "dispensing_tap", DispensingTapBlock::new,
        BlockBehaviour.Properties.ofFullCopy(net.minecraft.world.level.block.Blocks.COPPER_BLOCK).noOcclusion()
            .mapColor(MapColor.COLOR_ORANGE).sound(SoundType.COPPER));

    public static final DeferredBlock<DispensingTapBlock> COMPRESSED_DISPENSING_TAP = BLOCKS.registerBlock(
        "compressed_dispensing_tap", DispensingTapBlock::new,
        BlockBehaviour.Properties.ofFullCopy(net.minecraft.world.level.block.Blocks.COPPER_BLOCK).noOcclusion());
    public static final DeferredItem<LogisticallyLinkedBlockItem> COMPRESSED_DISPENSING_TAP_ITEM = ITEMS.registerItem(
        "compressed_dispensing_tap",
        props -> new LogisticallyLinkedBlockItem(COMPRESSED_DISPENSING_TAP.get(), props));
    public static final DeferredItem<LogisticallyLinkedBlockItem> DISPENSING_TAP_ITEM = ITEMS.registerItem(
        "dispensing_tap", props -> new LogisticallyLinkedBlockItem(DISPENSING_TAP.get(), props));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<DispensingTapBlockEntity>> DISPENSING_TAP_BE =
        BLOCK_ENTITY_TYPES.register("dispensing_tap",
            () -> BlockEntityType.Builder.of(
                (pos, state) -> new DispensingTapBlockEntity(SupplyChain.DISPENSING_TAP_BE.get(), pos, state),
                DISPENSING_TAP.get(), COMPRESSED_DISPENSING_TAP.get()).build(null));

    public static final DeferredBlock<TankFarmBoardBlock> TANK_FARM_BOARD = BLOCKS.registerBlock(
        "tank_farm_board", TankFarmBoardBlock::new,
        BlockBehaviour.Properties.ofFullCopy(net.minecraft.world.level.block.Blocks.COPPER_BLOCK).noOcclusion()
            .mapColor(MapColor.COLOR_CYAN).sound(SoundType.COPPER));

    public static final DeferredItem<LogisticallyLinkedBlockItem> TANK_FARM_BOARD_ITEM = ITEMS.registerItem(
        "tank_farm_board", props -> new LogisticallyLinkedBlockItem(TANK_FARM_BOARD.get(), props));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TankFarmBoardBlockEntity>> TANK_FARM_BOARD_BE =
        BLOCK_ENTITY_TYPES.register("tank_farm_board",
            () -> BlockEntityType.Builder.of(
                (pos, state) -> new TankFarmBoardBlockEntity(SupplyChain.TANK_FARM_BOARD_BE.get(), pos, state),
                TANK_FARM_BOARD.get()).build(null));

    public static final DeferredHolder<DisplaySource, TankFarmDisplaySource> TANK_FARM_SOURCE =
        DISPLAY_SOURCES.register("tank_farm", TankFarmDisplaySource::new);

    /** A tracked package's number (guide: Tracking). */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> TRACKING_NUMBER =
        COMPONENTS.registerComponentType("tracking_number",
            builder -> builder.persistent(Codec.INT).networkSynchronized(ByteBufCodecs.VAR_INT));

    /** 1 to 3: jumps lower boxes in a packager's exit queue. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> PACKAGE_PRIORITY =
        COMPONENTS.registerComponentType("package_priority",
            builder -> builder.persistent(Codec.INT).networkSynchronized(ByteBufCodecs.VAR_INT));

    public static final DeferredItem<TrackingTabletItem> TRACKING_TABLET = ITEMS.registerItem(
        "tracking_tablet", TrackingTabletItem::new, new Item.Properties().stacksTo(1));

    public static final DeferredBlock<ScanPostBlock> SCAN_POST = BLOCKS.registerBlock(
        "scan_post", ScanPostBlock::new,
        BlockBehaviour.Properties.ofFullCopy(net.minecraft.world.level.block.Blocks.COPPER_BLOCK).noOcclusion()
            .mapColor(MapColor.COLOR_YELLOW).sound(SoundType.COPPER));

    public static final DeferredItem<net.minecraft.world.item.BlockItem> SCAN_POST_ITEM =
        ITEMS.registerSimpleBlockItem(SCAN_POST);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ScanPostBlockEntity>> SCAN_POST_BE =
        BLOCK_ENTITY_TYPES.register("scan_post",
            () -> BlockEntityType.Builder.of(
                (pos, state) -> new ScanPostBlockEntity(SupplyChain.SCAN_POST_BE.get(), pos, state),
                SCAN_POST.get()).build(null));

    public static final DeferredBlock<LostOfficeBlock> LOST_OFFICE = BLOCKS.registerBlock(
        "lost_package_office", LostOfficeBlock::new,
        BlockBehaviour.Properties.ofFullCopy(net.minecraft.world.level.block.Blocks.COPPER_BLOCK).noOcclusion()
            .mapColor(MapColor.COLOR_BROWN).sound(SoundType.COPPER));

    public static final DeferredItem<net.minecraft.world.item.BlockItem> LOST_OFFICE_ITEM =
        ITEMS.registerSimpleBlockItem(LOST_OFFICE);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<LostOfficeBlockEntity>> LOST_OFFICE_BE =
        BLOCK_ENTITY_TYPES.register("lost_package_office",
            () -> BlockEntityType.Builder.of(
                (pos, state) -> new LostOfficeBlockEntity(SupplyChain.LOST_OFFICE_BE.get(), pos, state),
                LOST_OFFICE.get()).build(null));

    public static final DeferredHolder<DisplaySource, TrackingDisplaySources.LastScan> SCAN_POST_SOURCE =
        DISPLAY_SOURCES.register("scan_post", TrackingDisplaySources.LastScan::new);

    public static final DeferredHolder<DisplaySource, TrackingDisplaySources.Overdue> LOST_OFFICE_SOURCE =
        DISPLAY_SOURCES.register("lost_package_office", TrackingDisplaySources.Overdue::new);

    private SupplyChain() {}

    /** Called from the mod constructor; loading this class adds the entries above to the shared registers in time. */
    public static void register(IEventBus modEventBus) {
        COMPONENTS.register(modEventBus);
        DISPLAY_SOURCES.register(modEventBus);
        modEventBus.addListener(TrackingPackets::register);
        ControlCentre.register(modEventBus);
        Contracts.register(modEventBus);
        com.more_recipes.even_more_recipes.util.board.Boards.register(modEventBus);
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        InlineBlockEntity.registerCapabilities(event, SCAN_POST_BE.get());
        LostOfficeBlockEntity.registerCapabilities(event, LOST_OFFICE_BE.get());
        DeliveryDockBlockEntity.registerCapabilities(event);
    }

    /** Called inside commonSetup's enqueueWork. */
    public static void commonSetup() {
        ControlCentre.commonSetup();
        Contracts.commonSetup();
        com.more_recipes.even_more_recipes.util.board.Boards.commonSetup();
        DisplaySource.BY_BLOCK.add(TANK_FARM_BOARD.get(), TANK_FARM_SOURCE.get());
        DisplaySource.BY_BLOCK.add(SCAN_POST.get(), SCAN_POST_SOURCE.get());
        DisplaySource.BY_BLOCK.add(LOST_OFFICE.get(), LOST_OFFICE_SOURCE.get());
    }

    public static List<DeferredItem<? extends Item>> tabItems() {
        return Stream.concat(Stream.of(COMPRESSED_FLUID_STOCK_LINK_ITEM, COMPRESSED_DISPENSING_TAP_ITEM, FLUID_STOCK_LINK_ITEM, FLUID_MARKER, DISPENSING_TAP_ITEM, TANK_FARM_BOARD_ITEM,
            TRACKING_TABLET, SCAN_POST_ITEM, LOST_OFFICE_ITEM), Stream.of(ControlCentre.tabItems(), Contracts.tabItems(),
            com.more_recipes.even_more_recipes.util.board.Boards.tabItems()).flatMap(java.util.List::stream))
            .<DeferredItem<? extends Item>>map(item -> item).toList();
    }
}
