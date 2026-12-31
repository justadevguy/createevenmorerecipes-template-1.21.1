package com.more_recipes.even_more_recipes.trolley;

import static com.more_recipes.even_more_recipes.CreateEvenMoreRecipes.BLOCKS;
import static com.more_recipes.even_more_recipes.CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES;
import static com.more_recipes.even_more_recipes.CreateEvenMoreRecipes.ITEMS;
import static com.more_recipes.even_more_recipes.CreateEvenMoreRecipes.MODID;

import java.util.List;

import com.mojang.serialization.Codec;
import com.more_recipes.even_more_recipes.logistics2.Logistics2;
import com.more_recipes.even_more_recipes.millworks.pneumatic.PneumaticNetwork;
import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.api.stress.BlockStressValues;

import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.fluids.SimpleFluidContent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Overhead Trolleys, chats 1 and 2: the Overhead Rail, Rail Switch, Trolley Depot, Loading Station, Drive Wheel and the
 * Trolley item (chat 1); the Addressed Station, Package Stop, Trolley Buffer, Signal Block, Rail Booster, Rail Brake and
 * Trolley Detector (chat 2). They are lane 2 of the Millworks Pneumatic Tube engine ({@code millworks/pneumatic}: network,
 * routing, flights, saving, client drawing); this package only adds the parts and their rules. Notes:
 * {@code guide/systems/trolley.md}.
 */
public final class Trolleys {

    /** Most trolleys in flight on one line (Frontier rail; the other tiers are in {@link RailTier}). */
    public static final int MAX_TROLLEYS = RailTier.FRONTIER.trolleys;
    /** Fastest a trolley runs on a Frontier rail, in blocks per tick (a Create chain at 256 RPM moves 0.71). */
    public static final float FRONTIER_SPEED = RailTier.FRONTIER.speed;
    /** No trolley runs faster than this on a route of Blazesteel rail or slower (the Drive Wheel's cap), even the Express Trolley. */
    public static final float BASE_HARD_SPEED = 4.0f;
    /** The same limit on a route that has a Cryosteel rail: the tube engine's top speed (8); only Rail Boosters get past the Drive Wheel's 4. The Hyper Trolley (5 x 1.6) reaches it. */
    public static final float HARD_SPEED = 8.0f;
    /** Speed of a trolley rolling downhill with no Drive Wheel running, in blocks per tick. */
    public static final float GRAVITY_SPEED = 0.3f;
    /** A gravity route must lose at least one block of height per this many parts (and never climb). */
    public static final int GRAVITY_SLOPE = 8;
    /** Stress of the Drive Wheel in SU per RPM. */
    public static final double WHEEL_STRESS = 4.0;
    /** Cargo slots of the Frontier trolley. */
    public static final int FRONTIER_SLOTS = 9;
    /** Express Trolley: few slots, {@code EXPRESS_FACTOR} times the rail's speed cap (never above {@link #HARD_SPEED}). */
    public static final int EXPRESS_SLOTS = 3;
    public static final float EXPRESS_FACTOR = 1.5f;
    /** Cargo Crate Trolley: slots that take packages and Cargo Crates only. */
    public static final int CRATE_SLOTS = 6;
    /** Compressed Trolley: slots. */
    public static final int COMPRESSED_SLOTS = 27;

    /** Cryosteel Trolley: slots (Cryosteel rail only). */
    public static final int CRYOSTEEL_SLOTS = 54;
    /** Hyper Trolley: slots and speed factor (5 x 1.6 = 8 on a Cryosteel rail, the engine's top speed; Cryosteel rail only). */
    public static final int HYPER_SLOTS = 2;
    public static final float HYPER_FACTOR = 1.6f;
    /** Trolley Bearing: added to the trolley's speed factor per tier (Bearing II twice, III three times). */
    public static final float BEARING_BONUS = 0.25f;
    /** Trolley Rack: cargo slots added per tier (Rack II twice, III three times). */
    public static final int RACK_SLOTS = 3;
    /** Self-Drive Motor: blocks per tick a trolley drives itself at (a Drive Wheel at 32 RPM); a faster Drive Wheel still wins. */
    public static final float MOTOR_SPEED = 0.5f;

    /** Freight Trolley: slots and speed factor (Titanium rail). */
    public static final int FREIGHT_SLOTS = 45;
    public static final float FREIGHT_FACTOR = 0.75f;
    /** Hopper Trolley: slots (Steel rail) and the stacks it drops under each rail part it passes. */
    public static final int HOPPER_SLOTS = 18;
    public static final int HOPPER_STACKS = 2;
    /** Vault Dock: ticks between rounds and stacks per round; the Compressed one. */
    public static final int DOCK_INTERVAL = 8;
    public static final int DOCK_STACKS = 32;
    public static final int COMPRESSED_DOCK_INTERVAL = 4;
    public static final int COMPRESSED_DOCK_STACKS = 128;
    /** Fluid Dock: mB per round and ticks between rounds. */
    public static final int FLUID_DOCK_PER_ROUND = 16000;
    public static final int FLUID_DOCK_INTERVAL = 5;
    /** Floor Grabber: blocks it reaches down and stacks per round. */
    public static final int GRABBER_DEPTH = 4;
    public static final int GRABBER_STACKS = 4;

    /** Tanker Trolleys: tank size in mB (Bronze rail; Titanium rail; Steel rail, hot and cold fluids). */
    public static final int TANKER_CAPACITY = 4000;
    public static final int COMPRESSED_TANKER_CAPACITY = 16000;
    public static final int INSULATED_TANKER_CAPACITY = 8000;

    /** Trolley trains: the Tractor Trolley's own slots, wagons it pulls, speed lost per wagon; ticks between two rounds of a Coupler or Decoupling Yard. */
    public static final int TRACTOR_SLOTS = 3;
    public static final int MAX_WAGONS = 4;
    public static final float WAGON_DRAG = 0.1f;
    public static final int YARD_INTERVAL = 20;

    /** Ticks a Signal Block keeps between two trolleys. */
    public static final int HEADWAY = 20;
    /** Blocks per tick a powered Rail Booster adds to a passing trolley. */
    public static final float BOOST = 0.3f;
    /** Blocks per tick a Rail Brake slows a trolley to. */
    public static final float BRAKE_SPEED = 0.15f;
    /** Ticks a Trolley Detector's redstone pulse lasts. */
    public static final int PULSE = 8;
    /** Ticks a Fill Detector keeps the reading of the trolley that passed on its comparator output. */
    public static final int FILL_HOLD = 20;
    /** Merge Gate: ticks a trolley from the side that just passed waits for one from the other side. */
    public static final int MERGE_WAIT = 30;
    /** Line Monitor: ticks between two readings of the line. */
    public static final int MONITOR_REFRESH = 10;

    private static BlockBehaviour.Properties props(MapColor colour, SoundType sound) {
        return BlockBehaviour.Properties.of().mapColor(colour).sound(sound).strength(2.0f, 6.0f).noOcclusion()
            .requiresCorrectToolForDrops();
    }

    public static final DeferredBlock<OverheadRailBlock> RAIL = BLOCKS.registerBlock("overhead_rail",
        props -> new OverheadRailBlock(props, RailTier.FRONTIER), props(MapColor.COLOR_GRAY, SoundType.COPPER));
    public static final DeferredBlock<OverheadRailBlock> BRONZE_RAIL = BLOCKS.registerBlock("bronze_overhead_rail",
        props -> new OverheadRailBlock(props, RailTier.BRONZE), props(MapColor.COLOR_ORANGE, SoundType.COPPER));
    public static final DeferredBlock<OverheadRailBlock> STEEL_RAIL = BLOCKS.registerBlock("steel_overhead_rail",
        props -> new OverheadRailBlock(props, RailTier.STEEL), props(MapColor.COLOR_LIGHT_GRAY, SoundType.NETHERITE_BLOCK));
    public static final DeferredBlock<OverheadRailBlock> TITANIUM_RAIL = BLOCKS.registerBlock("titanium_overhead_rail",
        props -> new OverheadRailBlock(props, RailTier.TITANIUM), props(MapColor.COLOR_LIGHT_BLUE, SoundType.NETHERITE_BLOCK));
    public static final DeferredBlock<OverheadRailBlock> BLAZESTEEL_RAIL = BLOCKS.registerBlock("blazesteel_overhead_rail",
        props -> new OverheadRailBlock(props, RailTier.BLAZESTEEL), props(MapColor.COLOR_RED, SoundType.NETHERITE_BLOCK));
    public static final DeferredBlock<OverheadRailBlock> COMPRESSED_RAIL = BLOCKS.registerBlock("compressed_overhead_rail",
        props -> new OverheadRailBlock(props, RailTier.COMPRESSED), props(MapColor.COLOR_LIGHT_BLUE, SoundType.NETHERITE_BLOCK));
    public static final DeferredBlock<OverheadRailBlock> CRYOSTEEL_RAIL = BLOCKS.registerBlock("cryosteel_overhead_rail",
        props -> new OverheadRailBlock(props, RailTier.CRYOSTEEL), props(MapColor.ICE, SoundType.NETHERITE_BLOCK));
    public static final DeferredBlock<SortingYardBlock> YARD =
        BLOCKS.registerBlock("sorting_yard", SortingYardBlock::new, props(MapColor.COLOR_GRAY, SoundType.COPPER));
    public static final DeferredBlock<RailSwitchBlock> SWITCH =
        BLOCKS.registerBlock("rail_switch", RailSwitchBlock::new, props(MapColor.COLOR_GRAY, SoundType.COPPER));
    public static final DeferredBlock<TrolleyDepotBlock> DEPOT =
        BLOCKS.registerBlock("trolley_depot", TrolleyDepotBlock::new, props(MapColor.COLOR_GRAY, SoundType.COPPER));
    public static final DeferredBlock<LoadingStationBlock> STATION =
        BLOCKS.registerBlock("loading_station", LoadingStationBlock::new, props(MapColor.COLOR_YELLOW, SoundType.COPPER));
    public static final DeferredBlock<DriveWheelBlock> WHEEL = BLOCKS.registerBlock("drive_wheel", DriveWheelBlock::new,
        props(MapColor.COLOR_GRAY, SoundType.NETHERITE_BLOCK).strength(3.5f, 6.0f));

    public static final DeferredBlock<AddressedStationBlock> ADDRESSED = BLOCKS.registerBlock("addressed_station",
        props -> new AddressedStationBlock(props, false), props(MapColor.COLOR_YELLOW, SoundType.COPPER));
    public static final DeferredBlock<AddressedStationBlock> PACKAGE_STOP = BLOCKS.registerBlock("package_stop",
        props -> new AddressedStationBlock(props, true), props(MapColor.COLOR_YELLOW, SoundType.COPPER));
    public static final DeferredBlock<TrolleyBufferBlock> BUFFER =
        BLOCKS.registerBlock("trolley_buffer", TrolleyBufferBlock::new, props(MapColor.COLOR_GRAY, SoundType.COPPER));
    public static final DeferredBlock<RailControlBlock> SIGNAL = BLOCKS.registerBlock("signal_block",
        props -> new RailControlBlock(props, ControlKind.SIGNAL), props(MapColor.COLOR_GRAY, SoundType.COPPER));
    public static final DeferredBlock<RailControlBlock> BOOSTER = BLOCKS.registerBlock("rail_booster",
        props -> new RailControlBlock(props, ControlKind.BOOSTER), props(MapColor.COLOR_GRAY, SoundType.COPPER));
    public static final DeferredBlock<RailControlBlock> BRAKE = BLOCKS.registerBlock("rail_brake",
        props -> new RailControlBlock(props, ControlKind.BRAKE), props(MapColor.COLOR_GRAY, SoundType.COPPER));
    public static final DeferredBlock<RailControlBlock> DETECTOR = BLOCKS.registerBlock("trolley_detector",
        props -> new RailControlBlock(props, ControlKind.DETECTOR), props(MapColor.COLOR_GRAY, SoundType.COPPER));

    public static final DeferredBlock<RailControlBlock> FILL_DETECTOR = BLOCKS.registerBlock("fill_detector",
        props -> new RailControlBlock(props, ControlKind.FILL), props(MapColor.COLOR_GRAY, SoundType.COPPER));
    public static final DeferredBlock<RailControlBlock> FLUID_DETECTOR = BLOCKS.registerBlock("fluid_detector",
        props -> new RailControlBlock(props, ControlKind.FLUID), props(MapColor.COLOR_GRAY, SoundType.COPPER));
    public static final DeferredBlock<RailCoverBlock> RAIL_COVER = BLOCKS.registerBlock("rail_cover", RailCoverBlock::new,
        props(MapColor.COLOR_GRAY, SoundType.COPPER));
    public static final DeferredBlock<WallHatchBlock> WALL_HATCH = BLOCKS.registerBlock("wall_hatch", WallHatchBlock::new,
        props(MapColor.COLOR_GRAY, SoundType.STONE));
    public static final DeferredBlock<TrolleyDisplayStandBlock> DISPLAY_STAND = BLOCKS.registerBlock("trolley_display_stand",
        TrolleyDisplayStandBlock::new, props(MapColor.COLOR_LIGHT_BLUE, SoundType.COPPER));
    public static final DeferredBlock<RailControlBlock> MERGE_GATE = BLOCKS.registerBlock("merge_gate",
        props -> new RailControlBlock(props, ControlKind.MERGE), props(MapColor.COLOR_GRAY, SoundType.COPPER));
    public static final DeferredBlock<RailControlBlock> CARGO_DETECTOR = BLOCKS.registerBlock("cargo_detector",
        props -> new RailControlBlock(props, ControlKind.CARGO), props(MapColor.COLOR_GRAY, SoundType.COPPER));
    public static final DeferredBlock<RailControlBlock> LINE_MONITOR = BLOCKS.registerBlock("line_monitor",
        props -> new RailControlBlock(props, ControlKind.MONITOR), props(MapColor.COLOR_GRAY, SoundType.COPPER));
    public static final DeferredBlock<OverflowSwitchBlock> OVERFLOW_SWITCH =
        BLOCKS.registerBlock("overflow_switch", OverflowSwitchBlock::new, props(MapColor.COLOR_GRAY, SoundType.COPPER));
    public static final DeferredBlock<RatioSwitchBlock> RATIO_SWITCH =
        BLOCKS.registerBlock("ratio_switch", RatioSwitchBlock::new, props(MapColor.COLOR_GRAY, SoundType.COPPER));
    public static final DeferredBlock<FilteredStationBlock> FILTERED = BLOCKS.registerBlock("filtered_station",
        FilteredStationBlock::new, props(MapColor.COLOR_YELLOW, SoundType.COPPER));
    public static final DeferredBlock<TierStationBlock> BRONZE_STATION = BLOCKS.registerBlock("bronze_loading_station",
        props -> new TierStationBlock(props, StationTier.BRONZE), props(MapColor.COLOR_ORANGE, SoundType.COPPER));
    public static final DeferredBlock<TierStationBlock> STEEL_STATION = BLOCKS.registerBlock("steel_loading_station",
        props -> new TierStationBlock(props, StationTier.STEEL), props(MapColor.COLOR_LIGHT_GRAY, SoundType.NETHERITE_BLOCK));
    public static final DeferredBlock<TierStationBlock> TITANIUM_STATION = BLOCKS.registerBlock("titanium_loading_station",
        props -> new TierStationBlock(props, StationTier.TITANIUM), props(MapColor.COLOR_LIGHT_BLUE, SoundType.NETHERITE_BLOCK));
    public static final DeferredBlock<TrolleyHangarBlock> HANGAR = BLOCKS.registerBlock("trolley_hangar", TrolleyHangarBlock::new,
        props(MapColor.COLOR_LIGHT_BLUE, SoundType.NETHERITE_BLOCK));
    public static final DeferredBlock<TransshipmentDockBlock> DOCK = BLOCKS.registerBlock("transshipment_dock",
        TransshipmentDockBlock::new, props(MapColor.COLOR_ORANGE, SoundType.COPPER));

    public static final DeferredBlock<FluidStationBlock> FLUID_STATION = BLOCKS.registerBlock("fluid_station",
        props -> new FluidStationBlock(props, false), props(MapColor.COLOR_ORANGE, SoundType.COPPER));
    public static final DeferredBlock<FluidStationBlock> ADDRESSED_FLUID_STATION = BLOCKS.registerBlock("addressed_fluid_station",
        props -> new FluidStationBlock(props, true), props(MapColor.COLOR_ORANGE, SoundType.COPPER));

    public static final DeferredBlock<UpgradeBenchBlock> UPGRADE_BENCH = BLOCKS.registerBlock("upgrade_bench", UpgradeBenchBlock::new,
        props(MapColor.COLOR_PURPLE, SoundType.COPPER));

    public static final DeferredBlock<WorkshopBlock> ASSEMBLER = BLOCKS.registerBlock("trolley_assembler",
        props -> new WorkshopBlock(props, StationMode.LOAD, false, () -> Trolleys.ASSEMBLER_BE.get()), props(MapColor.COLOR_ORANGE, SoundType.COPPER));
    public static final DeferredBlock<WorkshopBlock> AUTO_PAINTER = BLOCKS.registerBlock("auto_painter",
        props -> new WorkshopBlock(props, StationMode.LOAD, true, () -> Trolleys.AUTO_PAINTER_BE.get()), props(MapColor.COLOR_MAGENTA, SoundType.COPPER));
    public static final DeferredBlock<WorkshopBlock> PROGRAMMER = BLOCKS.registerBlock("route_programmer",
        props -> new WorkshopBlock(props, StationMode.LOAD, true, () -> Trolleys.PROGRAMMER_BE.get()), props(MapColor.COLOR_LIGHT_BLUE, SoundType.COPPER));
    public static final DeferredBlock<WorkshopBlock> DUMPER = BLOCKS.registerBlock("cargo_dumper",
        props -> new WorkshopBlock(props, StationMode.UNLOAD, false, () -> Trolleys.DUMPER_BE.get()), props(MapColor.COLOR_RED, SoundType.COPPER));
    public static final DeferredBlock<WorkshopBlock> BULK_LOADER = BLOCKS.registerBlock("bulk_loader",
        props -> new WorkshopBlock(props, StationMode.LOAD, false, () -> Trolleys.BULK_LOADER_BE.get()), props(MapColor.COLOR_BLUE, SoundType.COPPER));
    public static final DeferredBlock<WorkshopBlock> INSERTER = BLOCKS.registerBlock("trolley_inserter",
        props -> new WorkshopBlock(props, StationMode.LOAD, false, () -> Trolleys.INSERTER_BE.get()), props(MapColor.COLOR_GREEN, SoundType.COPPER));
    public static final DeferredBlock<WorkshopBlock> EJECTOR = BLOCKS.registerBlock("trolley_ejector",
        props -> new WorkshopBlock(props, StationMode.LOAD, false, () -> Trolleys.EJECTOR_BE.get()), props(MapColor.COLOR_BROWN, SoundType.COPPER));

    public static final DeferredBlock<ServiceBayBlock> SERVICE_BAY = BLOCKS.registerBlock("trolley_service_bay", ServiceBayBlock::new,
        props(MapColor.COLOR_GREEN, SoundType.COPPER));
    public static final DeferredBlock<LubricatorArmBlock> LUBRICATOR = BLOCKS.registerBlock("lubricator_arm", LubricatorArmBlock::new,
        props(MapColor.COLOR_YELLOW, SoundType.COPPER));
    public static final DeferredBlock<RailControlBlock> WEAR_DETECTOR = BLOCKS.registerBlock("wear_detector",
        props -> new RailControlBlock(props, ControlKind.WEAR), props(MapColor.COLOR_GRAY, SoundType.COPPER));

    public static final DeferredBlock<DispatchControllerBlock> DISPATCH = BLOCKS.registerBlock("dispatch_controller",
        DispatchControllerBlock::new, props(MapColor.COLOR_PURPLE, SoundType.COPPER));
    public static final DeferredBlock<DemandStationBlock> DEMAND = BLOCKS.registerBlock("demand_station",
        DemandStationBlock::new, props(MapColor.COLOR_ORANGE, SoundType.COPPER));
    public static final DeferredBlock<ParkingYardBlock> PARKING = BLOCKS.registerBlock("parking_yard",
        ParkingYardBlock::new, props(MapColor.COLOR_CYAN, SoundType.COPPER));
    public static final DeferredBlock<RailControlBlock> DISPATCH_MONITOR = BLOCKS.registerBlock("dispatch_monitor",
        props -> new RailControlBlock(props, ControlKind.DISPATCH), props(MapColor.COLOR_PURPLE, SoundType.COPPER));

    public static final DeferredBlock<FreightRequesterBlock> REQUESTER = BLOCKS.registerBlock("freight_requester",
        FreightRequesterBlock::new, props(MapColor.COLOR_PURPLE, SoundType.COPPER));
    public static final DeferredBlock<OrderStationBlock> STOCK_STATION = BLOCKS.registerBlock("stock_loading_station",
        props -> new OrderStationBlock(props, StationMode.LOAD, () -> Trolleys.STOCK_STATION_BE.get()), props(MapColor.COLOR_ORANGE, SoundType.COPPER));
    public static final DeferredBlock<OrderStationBlock> RESTOCK_STATION = BLOCKS.registerBlock("restock_station",
        props -> new OrderStationBlock(props, StationMode.UNLOAD, () -> Trolleys.RESTOCK_STATION_BE.get()), props(MapColor.COLOR_GREEN, SoundType.COPPER));
    public static final DeferredBlock<FreightBoardBlock> FREIGHT_BOARD = BLOCKS.registerBlock("freight_board",
        FreightBoardBlock::new, props(MapColor.COLOR_BROWN, SoundType.COPPER));
    public static final DeferredBlock<AddressSwitchBlock> ADDRESS_SWITCH = BLOCKS.registerBlock("address_switch",
        AddressSwitchBlock::new, props(MapColor.COLOR_YELLOW, SoundType.COPPER));

    public static final DeferredBlock<WorkshopBlock> GAUGE_STATION = BLOCKS.registerBlock("gauge_station",
        props -> new WorkshopBlock(props, StationMode.UNLOAD, false, () -> Trolleys.GAUGE_BE.get()), props(MapColor.COLOR_CYAN, SoundType.COPPER));
    public static final DeferredBlock<BatchStationBlock> BATCH_STATION = BLOCKS.registerBlock("batch_station",
        BatchStationBlock::new, props(MapColor.COLOR_LIGHT_BLUE, SoundType.COPPER));
    public static final DeferredBlock<CrossDockBlock> CROSS_DOCK = BLOCKS.registerBlock("cross_dock",
        CrossDockBlock::new, props(MapColor.COLOR_MAGENTA, SoundType.COPPER));
    public static final DeferredBlock<WorkshopBlock> WAREHOUSE = BLOCKS.registerBlock("overflow_warehouse",
        props -> new WorkshopBlock(props, StationMode.UNLOAD, false, () -> Trolleys.WAREHOUSE_BE.get()), props(MapColor.COLOR_GRAY, SoundType.COPPER));
    public static final DeferredBlock<ShortageAlarmBlock> SHORTAGE_ALARM = BLOCKS.registerBlock("shortage_alarm",
        ShortageAlarmBlock::new, props(MapColor.COLOR_RED, SoundType.COPPER));

    public static final DeferredBlock<WaypointPostBlock> WAYPOINT =
        BLOCKS.registerBlock("waypoint_post", WaypointPostBlock::new, props(MapColor.COLOR_RED, SoundType.COPPER));
    public static final DeferredBlock<TimetableDepotBlock> TIMETABLE =
        BLOCKS.registerBlock("timetable_depot", TimetableDepotBlock::new, props(MapColor.COLOR_GRAY, SoundType.COPPER));
    public static final DeferredBlock<RailCallButtonBlock> CALL_BUTTON = BLOCKS.registerBlock("rail_call_button",
        RailCallButtonBlock::new, props(MapColor.COLOR_YELLOW, SoundType.STONE).strength(1.0f, 3.0f));

    public static final DeferredBlock<TrolleyPainterBlock> PAINTER = BLOCKS.registerBlock("trolley_painter",
        TrolleyPainterBlock::new, props(MapColor.COLOR_LIGHT_BLUE, SoundType.COPPER));
    public static final DeferredBlock<ColourSorterBlock> SORTER =
        BLOCKS.registerBlock("colour_sorter", ColourSorterBlock::new, props(MapColor.COLOR_PURPLE, SoundType.COPPER));
    public static final DeferredBlock<RouteCopierBlock> COPIER = BLOCKS.registerBlock("route_copier", RouteCopierBlock::new,
        props(MapColor.COLOR_BROWN, SoundType.COPPER));
    public static final DeferredBlock<StationBellBlock> BELL = BLOCKS.registerBlock("station_bell", StationBellBlock::new,
        props(MapColor.GOLD, SoundType.METAL).strength(1.5f, 4.0f));

    public static final DeferredItem<BlockItem> RAIL_ITEM = ITEMS.registerSimpleBlockItem(RAIL);
    public static final DeferredItem<BlockItem> BRONZE_RAIL_ITEM = ITEMS.registerSimpleBlockItem(BRONZE_RAIL);
    public static final DeferredItem<BlockItem> STEEL_RAIL_ITEM = ITEMS.registerSimpleBlockItem(STEEL_RAIL);
    public static final DeferredItem<BlockItem> TITANIUM_RAIL_ITEM = ITEMS.registerSimpleBlockItem(TITANIUM_RAIL);
    public static final DeferredItem<BlockItem> BLAZESTEEL_RAIL_ITEM = ITEMS.registerSimpleBlockItem(BLAZESTEEL_RAIL);
    public static final DeferredItem<BlockItem> CRYOSTEEL_RAIL_ITEM = ITEMS.registerSimpleBlockItem(CRYOSTEEL_RAIL);
    public static final DeferredItem<BlockItem> YARD_ITEM = ITEMS.registerSimpleBlockItem(YARD);
    public static final DeferredItem<BlockItem> SWITCH_ITEM = ITEMS.registerSimpleBlockItem(SWITCH);
    public static final DeferredItem<BlockItem> DEPOT_ITEM = ITEMS.registerSimpleBlockItem(DEPOT);
    public static final DeferredItem<BlockItem> STATION_ITEM = ITEMS.registerSimpleBlockItem(STATION);
    public static final DeferredItem<BlockItem> WHEEL_ITEM = ITEMS.registerSimpleBlockItem(WHEEL);
    public static final DeferredItem<BlockItem> ADDRESSED_ITEM = ITEMS.registerSimpleBlockItem(ADDRESSED);
    public static final DeferredItem<BlockItem> PACKAGE_STOP_ITEM = ITEMS.registerSimpleBlockItem(PACKAGE_STOP);
    public static final DeferredItem<BlockItem> BUFFER_ITEM = ITEMS.registerSimpleBlockItem(BUFFER);
    public static final DeferredItem<BlockItem> SIGNAL_ITEM = ITEMS.registerSimpleBlockItem(SIGNAL);
    public static final DeferredItem<BlockItem> BOOSTER_ITEM = ITEMS.registerSimpleBlockItem(BOOSTER);
    public static final DeferredItem<BlockItem> BRAKE_ITEM = ITEMS.registerSimpleBlockItem(BRAKE);
    public static final DeferredItem<BlockItem> DETECTOR_ITEM = ITEMS.registerSimpleBlockItem(DETECTOR);
    public static final DeferredItem<BlockItem> WAYPOINT_ITEM = ITEMS.registerSimpleBlockItem(WAYPOINT);
    public static final DeferredItem<BlockItem> TIMETABLE_ITEM = ITEMS.registerSimpleBlockItem(TIMETABLE);
    public static final DeferredItem<BlockItem> CALL_BUTTON_ITEM = ITEMS.registerSimpleBlockItem(CALL_BUTTON);
    public static final DeferredItem<BlockItem> PAINTER_ITEM = ITEMS.registerSimpleBlockItem(PAINTER);
    public static final DeferredItem<BlockItem> SORTER_ITEM = ITEMS.registerSimpleBlockItem(SORTER);
    public static final DeferredItem<BlockItem> COPIER_ITEM = ITEMS.registerSimpleBlockItem(COPIER);
    public static final DeferredItem<BlockItem> BELL_ITEM = ITEMS.registerSimpleBlockItem(BELL);
    public static final DeferredItem<BlockItem> COMPRESSED_RAIL_ITEM = ITEMS.registerSimpleBlockItem(COMPRESSED_RAIL);
    public static final DeferredItem<BlockItem> FLUID_DETECTOR_ITEM = ITEMS.registerSimpleBlockItem(FLUID_DETECTOR);
    public static final DeferredItem<BlockItem> RAIL_COVER_ITEM = ITEMS.registerSimpleBlockItem(RAIL_COVER);
    public static final DeferredItem<BlockItem> WALL_HATCH_ITEM = ITEMS.registerSimpleBlockItem(WALL_HATCH);
    public static final DeferredItem<BlockItem> DISPLAY_STAND_ITEM = ITEMS.registerSimpleBlockItem(DISPLAY_STAND);
    public static final DeferredItem<BlockItem> FILL_DETECTOR_ITEM = ITEMS.registerSimpleBlockItem(FILL_DETECTOR);
    public static final DeferredItem<BlockItem> MERGE_GATE_ITEM = ITEMS.registerSimpleBlockItem(MERGE_GATE);
    public static final DeferredItem<BlockItem> CARGO_DETECTOR_ITEM = ITEMS.registerSimpleBlockItem(CARGO_DETECTOR);
    public static final DeferredItem<BlockItem> LINE_MONITOR_ITEM = ITEMS.registerSimpleBlockItem(LINE_MONITOR);
    public static final DeferredItem<BlockItem> OVERFLOW_SWITCH_ITEM = ITEMS.registerSimpleBlockItem(OVERFLOW_SWITCH);
    public static final DeferredItem<BlockItem> RATIO_SWITCH_ITEM = ITEMS.registerSimpleBlockItem(RATIO_SWITCH);
    public static final DeferredItem<BlockItem> FILTERED_ITEM = ITEMS.registerSimpleBlockItem(FILTERED);
    public static final DeferredItem<BlockItem> BRONZE_STATION_ITEM = ITEMS.registerSimpleBlockItem(BRONZE_STATION);
    public static final DeferredItem<BlockItem> STEEL_STATION_ITEM = ITEMS.registerSimpleBlockItem(STEEL_STATION);
    public static final DeferredItem<BlockItem> TITANIUM_STATION_ITEM = ITEMS.registerSimpleBlockItem(TITANIUM_STATION);
    public static final DeferredItem<BlockItem> HANGAR_ITEM = ITEMS.registerSimpleBlockItem(HANGAR);
    public static final DeferredItem<BlockItem> DOCK_ITEM = ITEMS.registerSimpleBlockItem(DOCK);
    public static final DeferredItem<BlockItem> FLUID_STATION_ITEM = ITEMS.registerSimpleBlockItem(FLUID_STATION);
    public static final DeferredItem<BlockItem> ADDRESSED_FLUID_STATION_ITEM = ITEMS.registerSimpleBlockItem(ADDRESSED_FLUID_STATION);
    public static final DeferredItem<BlockItem> UPGRADE_BENCH_ITEM = ITEMS.registerSimpleBlockItem(UPGRADE_BENCH);
    public static final DeferredItem<BlockItem> SERVICE_BAY_ITEM = ITEMS.registerSimpleBlockItem(SERVICE_BAY);
    public static final DeferredItem<BlockItem> LUBRICATOR_ITEM = ITEMS.registerSimpleBlockItem(LUBRICATOR);
    public static final DeferredItem<BlockItem> WEAR_DETECTOR_ITEM = ITEMS.registerSimpleBlockItem(WEAR_DETECTOR);
    public static final DeferredItem<BlockItem> DISPATCH_ITEM = ITEMS.registerSimpleBlockItem(DISPATCH);
    public static final DeferredItem<BlockItem> DEMAND_ITEM = ITEMS.registerSimpleBlockItem(DEMAND);
    public static final DeferredItem<BlockItem> PARKING_ITEM = ITEMS.registerSimpleBlockItem(PARKING);
    public static final DeferredItem<BlockItem> DISPATCH_MONITOR_ITEM = ITEMS.registerSimpleBlockItem(DISPATCH_MONITOR);
    public static final DeferredItem<BlockItem> REQUESTER_ITEM = ITEMS.registerSimpleBlockItem(REQUESTER);
    public static final DeferredItem<BlockItem> STOCK_STATION_ITEM = ITEMS.registerSimpleBlockItem(STOCK_STATION);
    public static final DeferredItem<BlockItem> RESTOCK_STATION_ITEM = ITEMS.registerSimpleBlockItem(RESTOCK_STATION);
    public static final DeferredItem<BlockItem> FREIGHT_BOARD_ITEM = ITEMS.registerSimpleBlockItem(FREIGHT_BOARD);
    public static final DeferredItem<BlockItem> ADDRESS_SWITCH_ITEM = ITEMS.registerSimpleBlockItem(ADDRESS_SWITCH);
    public static final DeferredItem<BlockItem> GAUGE_STATION_ITEM = ITEMS.registerSimpleBlockItem(GAUGE_STATION);
    public static final DeferredItem<BlockItem> BATCH_STATION_ITEM = ITEMS.registerSimpleBlockItem(BATCH_STATION);
    public static final DeferredItem<BlockItem> CROSS_DOCK_ITEM = ITEMS.registerSimpleBlockItem(CROSS_DOCK);
    public static final DeferredItem<BlockItem> WAREHOUSE_ITEM = ITEMS.registerSimpleBlockItem(WAREHOUSE);
    public static final DeferredItem<BlockItem> SHORTAGE_ALARM_ITEM = ITEMS.registerSimpleBlockItem(SHORTAGE_ALARM);
    public static final DeferredItem<ReturnStampItem> RETURN_STAMP = ITEMS.registerItem("return_stamp",
        props -> new ReturnStampItem(props.stacksTo(1)));
    public static final DeferredItem<OrderTicketItem> ORDER_TICKET = ITEMS.registerItem("order_ticket",
        props -> new OrderTicketItem(props.stacksTo(1)));
    public static final DeferredItem<PriorityTagItem> PRIORITY_TAG = ITEMS.registerItem("priority_tag", PriorityTagItem::new);
    public static final DeferredItem<BlockItem> ASSEMBLER_ITEM = ITEMS.registerSimpleBlockItem(ASSEMBLER);
    public static final DeferredItem<BlockItem> AUTO_PAINTER_ITEM = ITEMS.registerSimpleBlockItem(AUTO_PAINTER);
    public static final DeferredItem<BlockItem> PROGRAMMER_ITEM = ITEMS.registerSimpleBlockItem(PROGRAMMER);
    public static final DeferredItem<BlockItem> DUMPER_ITEM = ITEMS.registerSimpleBlockItem(DUMPER);
    public static final DeferredItem<BlockItem> BULK_LOADER_ITEM = ITEMS.registerSimpleBlockItem(BULK_LOADER);
    public static final DeferredItem<BlockItem> INSERTER_ITEM = ITEMS.registerSimpleBlockItem(INSERTER);
    public static final DeferredItem<BlockItem> EJECTOR_ITEM = ITEMS.registerSimpleBlockItem(EJECTOR);
    public static final DeferredItem<MaintenanceKitItem> MAINTENANCE_KIT = ITEMS.registerItem("trolley_maintenance_kit",
        props -> new MaintenanceKitItem(props.stacksTo(16)));
    public static final DeferredItem<RouteCardItem> ROUTE_CARD = ITEMS.registerItem("route_card", RouteCardItem::new);
    public static final DeferredItem<TrolleyItem> TROLLEY =
        ITEMS.registerItem("trolley", props -> new TrolleyItem(props, FRONTIER_SLOTS));
    public static final DeferredItem<TrolleyItem> EXPRESS_TROLLEY = ITEMS.registerItem("express_trolley",
        props -> new TrolleyItem(props, EXPRESS_SLOTS, RailTier.BRONZE, EXPRESS_FACTOR, TrolleyItem.Kind.GENERAL));
    public static final DeferredItem<TrolleyItem> CRATE_TROLLEY = ITEMS.registerItem("cargo_crate_trolley",
        props -> new TrolleyItem(props, CRATE_SLOTS, RailTier.STEEL, 1.0f, TrolleyItem.Kind.PACKAGES));
    public static final DeferredItem<TrolleyItem> COMPRESSED_TROLLEY = ITEMS.registerItem("compressed_trolley",
        props -> new TrolleyItem(props, COMPRESSED_SLOTS, RailTier.TITANIUM, 1.0f, TrolleyItem.Kind.GENERAL));
    public static final DeferredItem<TrolleyItem> CRYOSTEEL_TROLLEY = ITEMS.registerItem("cryosteel_trolley",
        props -> new TrolleyItem(props, CRYOSTEEL_SLOTS, RailTier.CRYOSTEEL, 1.0f, TrolleyItem.Kind.GENERAL));
    public static final DeferredItem<TrolleyItem> HYPER_TROLLEY = ITEMS.registerItem("hyper_trolley",
        props -> new TrolleyItem(props, HYPER_SLOTS, RailTier.CRYOSTEEL, HYPER_FACTOR, TrolleyItem.Kind.GENERAL));
    public static final DeferredItem<TankerTrolleyItem> TANKER_TROLLEY = ITEMS.registerItem("tanker_trolley",
        props -> new TankerTrolleyItem(props, TankerKind.TANKER, RailTier.BRONZE));
    public static final DeferredItem<TankerTrolleyItem> COMPRESSED_TANKER_TROLLEY = ITEMS.registerItem("compressed_tanker_trolley",
        props -> new TankerTrolleyItem(props, TankerKind.COMPRESSED, RailTier.TITANIUM));
    public static final DeferredItem<TankerTrolleyItem> INSULATED_TANKER_TROLLEY = ITEMS.registerItem("insulated_tanker_trolley",
        props -> new TankerTrolleyItem(props, TankerKind.INSULATED, RailTier.STEEL));

    public static final DeferredItem<TrolleyUpgradeItem> BEARING_UPGRADE = ITEMS.registerItem("trolley_bearing",
        props -> new TrolleyUpgradeItem(props, TrolleyUpgrade.BEARING));
    public static final DeferredItem<TrolleyUpgradeItem> RACK_UPGRADE = ITEMS.registerItem("trolley_rack",
        props -> new TrolleyUpgradeItem(props, TrolleyUpgrade.RACK));
    public static final DeferredItem<TrolleyUpgradeItem> LOCK_UPGRADE = ITEMS.registerItem("trolley_lock",
        props -> new TrolleyUpgradeItem(props, TrolleyUpgrade.LOCK));

    public static final DeferredItem<TrolleyUpgradeItem> BEARING_II_UPGRADE = ITEMS.registerItem("trolley_bearing_ii",
        props -> new TrolleyUpgradeItem(props, TrolleyUpgrade.BEARING_II));
    public static final DeferredItem<TrolleyUpgradeItem> BEARING_III_UPGRADE = ITEMS.registerItem("trolley_bearing_iii",
        props -> new TrolleyUpgradeItem(props, TrolleyUpgrade.BEARING_III));
    public static final DeferredItem<TrolleyUpgradeItem> RACK_II_UPGRADE = ITEMS.registerItem("trolley_rack_ii",
        props -> new TrolleyUpgradeItem(props, TrolleyUpgrade.RACK_II));
    public static final DeferredItem<TrolleyUpgradeItem> RACK_III_UPGRADE = ITEMS.registerItem("trolley_rack_iii",
        props -> new TrolleyUpgradeItem(props, TrolleyUpgrade.RACK_III));
    public static final DeferredItem<TrolleyUpgradeItem> PLATE_UPGRADE = ITEMS.registerItem("trolley_address_plate",
        props -> new TrolleyUpgradeItem(props, TrolleyUpgrade.ADDRESS_PLATE));
    public static final DeferredItem<CargoFilterItem> FILTER_UPGRADE = ITEMS.registerItem("trolley_cargo_filter", CargoFilterItem::new);
    public static final DeferredItem<TrolleyUpgradeItem> MOTOR_UPGRADE = ITEMS.registerItem("self_drive_motor",
        props -> new TrolleyUpgradeItem(props, TrolleyUpgrade.SELF_DRIVE));
    public static final DeferredItem<UpgradeTemplateItem> UPGRADE_TEMPLATE = ITEMS.registerItem("upgrade_template", UpgradeTemplateItem::new);

    public static final DeferredItem<TrolleyUpgradeItem> SEALED_BEARING_UPGRADE = ITEMS.registerItem("sealed_bearing",
        props -> new TrolleyUpgradeItem(props, TrolleyUpgrade.SEALED_BEARING));

    /** The upgrades a trolley carries: a bit mask of {@link TrolleyUpgrade#bit()}. */
    public static final DeferredRegister.DataComponents COMPONENTS =
        DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, MODID);
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> UPGRADES =
        COMPONENTS.registerComponentType("trolley_upgrades", b -> b.persistent(Codec.INT).networkSynchronized(ByteBufCodecs.VAR_INT));

    /** A trolley's odometer, wear and lubrication. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<TrolleyCondition>> CONDITION =
        COMPONENTS.registerComponentType("trolley_condition",
            b -> b.persistent(TrolleyCondition.CODEC).networkSynchronized(TrolleyCondition.STREAM_CODEC));

    /** The address of a trolley's Address Plate. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<String>> PLATE =
        COMPONENTS.registerComponentType("trolley_plate", b -> b.persistent(Codec.STRING).networkSynchronized(ByteBufCodecs.STRING_UTF8));
    /** The filter of a Cargo Filter upgrade, on the item and on the trolley that has it. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<CargoFilter>> FILTER =
        COMPONENTS.registerComponentType("trolley_filter", b -> b.persistent(CargoFilter.CODEC).networkSynchronized(CargoFilter.STREAM_CODEC));
    /** The upgrades an Upgrade Template remembers. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<UpgradeSetup>> SETUP =
        COMPONENTS.registerComponentType("trolley_setup", b -> b.persistent(UpgradeSetup.CODEC).networkSynchronized(UpgradeSetup.STREAM_CODEC));

    /** The fluid a Tanker Trolley carries (also its fluid-handler item capability's storage). */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<SimpleFluidContent>> TANK =
        COMPONENTS.registerComponentType("trolley_tank", b -> b.persistent(SimpleFluidContent.CODEC).networkSynchronized(SimpleFluidContent.STREAM_CODEC));

    /** The stops of a Route Card, or the stops a trolley still has to visit. */
    /** An Order Ticket's network and items. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<TrolleyOrder>> ORDER =
        COMPONENTS.registerComponentType("trolley_order", b -> b.persistent(TrolleyOrder.CODEC).networkSynchronized(TrolleyOrder.STREAM_CODEC));

    /** The level of a Priority Tag, or of the tag put on a trolley (1 to 3). */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> PRIORITY =
        COMPONENTS.registerComponentType("trolley_priority", b -> b.persistent(Codec.INT).networkSynchronized(ByteBufCodecs.VAR_INT));

    /** The station a stamped trolley returns to once emptied (Return Stamp). */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<net.minecraft.core.BlockPos>> RETURN =
        COMPONENTS.registerComponentType("trolley_return",
            b -> b.persistent(net.minecraft.core.BlockPos.CODEC).networkSynchronized(net.minecraft.core.BlockPos.STREAM_CODEC));

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<RouteData>> ROUTE =
        COMPONENTS.registerComponentType("trolley_route", b -> b.persistent(RouteData.CODEC).networkSynchronized(RouteData.STREAM_CODEC));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<RailPartBlockEntity>> RAIL_BE =
        BLOCK_ENTITY_TYPES.register("overhead_rail", () -> BlockEntityType.Builder.of(
            (pos, state) -> new RailPartBlockEntity(Trolleys.RAIL_BE.get(), pos, state), RAIL.get(), BRONZE_RAIL.get(),
            STEEL_RAIL.get(), TITANIUM_RAIL.get(), COMPRESSED_RAIL.get(), BLAZESTEEL_RAIL.get(), CRYOSTEEL_RAIL.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<RailPartBlockEntity>> COVER_BE =
        BLOCK_ENTITY_TYPES.register("rail_cover", () -> BlockEntityType.Builder.of(
            (pos, state) -> new RailPartBlockEntity(Trolleys.COVER_BE.get(), pos, state), RAIL_COVER.get(), WALL_HATCH.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TrolleyDisplayStandBlockEntity>> STAND_BE =
        BLOCK_ENTITY_TYPES.register("trolley_display_stand", () -> BlockEntityType.Builder.of(
            (pos, state) -> new TrolleyDisplayStandBlockEntity(Trolleys.STAND_BE.get(), pos, state), DISPLAY_STAND.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<RailSwitchBlockEntity>> SWITCH_BE =
        BLOCK_ENTITY_TYPES.register("rail_switch", () -> BlockEntityType.Builder.of(
            (pos, state) -> new RailSwitchBlockEntity(Trolleys.SWITCH_BE.get(), pos, state), SWITCH.get()).build(null));
    // ---- Trolley trains (Trolley Automation chat 8) -------------------------------------------------------------

    public static final DeferredItem<TrolleyItem> TRACTOR_TROLLEY = ITEMS.registerItem("tractor_trolley",
        props -> new TrolleyItem(props, TRACTOR_SLOTS));
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<ItemContainerContents>> TRAIN =
        COMPONENTS.registerComponentType("trolley_train",
            b -> b.persistent(ItemContainerContents.CODEC).networkSynchronized(ItemContainerContents.STREAM_CODEC));

    public static final DeferredBlock<TrainYardBlock> COUPLER = BLOCKS.registerBlock("trolley_coupler",
        props -> new TrainYardBlock(props, false), props(MapColor.COLOR_YELLOW, SoundType.COPPER));
    public static final DeferredBlock<TrainYardBlock> DECOUPLING_YARD = BLOCKS.registerBlock("decoupling_yard",
        props -> new TrainYardBlock(props, true), props(MapColor.COLOR_ORANGE, SoundType.COPPER));
    public static final DeferredBlock<TrainStationBlock> TRAIN_STATION = BLOCKS.registerBlock("train_station",
        TrainStationBlock::new, props(MapColor.COLOR_YELLOW, SoundType.COPPER));
    public static final DeferredBlock<RailControlBlock> TRAIN_SIGNAL = BLOCKS.registerBlock("train_signal",
        props -> new RailControlBlock(props, ControlKind.TRAIN_SIGNAL), props(MapColor.COLOR_GRAY, SoundType.COPPER));
    public static final DeferredBlock<RailControlBlock> TRAIN_BOARD = BLOCKS.registerBlock("train_board",
        props -> new RailControlBlock(props, ControlKind.TRAIN_BOARD), props(MapColor.COLOR_GRAY, SoundType.COPPER));

    public static final DeferredItem<BlockItem> COUPLER_ITEM = ITEMS.registerSimpleBlockItem(COUPLER);
    public static final DeferredItem<BlockItem> DECOUPLING_YARD_ITEM = ITEMS.registerSimpleBlockItem(DECOUPLING_YARD);
    public static final DeferredItem<BlockItem> TRAIN_STATION_ITEM = ITEMS.registerSimpleBlockItem(TRAIN_STATION);
    public static final DeferredItem<BlockItem> TRAIN_SIGNAL_ITEM = ITEMS.registerSimpleBlockItem(TRAIN_SIGNAL);
    public static final DeferredItem<BlockItem> TRAIN_BOARD_ITEM = ITEMS.registerSimpleBlockItem(TRAIN_BOARD);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TrainYardBlockEntity>> YARD_TRAIN_BE =
        BLOCK_ENTITY_TYPES.register("train_yard", () -> BlockEntityType.Builder.<TrainYardBlockEntity>of(
            (pos, state) -> new TrainYardBlockEntity(Trolleys.YARD_TRAIN_BE.get(), pos, state), COUPLER.get(),
            DECOUPLING_YARD.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<LoadingStationBlockEntity>> TRAIN_STATION_BE =
        BLOCK_ENTITY_TYPES.register("train_station", () -> BlockEntityType.Builder.<LoadingStationBlockEntity>of(
            (pos, state) -> new TrainStationBlockEntity(Trolleys.TRAIN_STATION_BE.get(), pos, state), TRAIN_STATION.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TrolleyDepotBlockEntity>> DEPOT_BE =
        BLOCK_ENTITY_TYPES.register("trolley_depot", () -> BlockEntityType.Builder.of(
            (pos, state) -> new TrolleyDepotBlockEntity(Trolleys.DEPOT_BE.get(), pos, state), DEPOT.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<LoadingStationBlockEntity>> STATION_BE =
        BLOCK_ENTITY_TYPES.register("loading_station", () -> BlockEntityType.Builder.of(
            (pos, state) -> new LoadingStationBlockEntity(Trolleys.STATION_BE.get(), pos, state), STATION.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<DriveWheelBlockEntity>> WHEEL_BE =
        BLOCK_ENTITY_TYPES.register("drive_wheel", () -> BlockEntityType.Builder.of(
            (pos, state) -> new DriveWheelBlockEntity(Trolleys.WHEEL_BE.get(), pos, state), WHEEL.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AddressedStationBlockEntity>> ADDRESSED_BE =
        BLOCK_ENTITY_TYPES.register("addressed_station", () -> BlockEntityType.Builder.of(
            (pos, state) -> new AddressedStationBlockEntity(Trolleys.ADDRESSED_BE.get(), pos, state), ADDRESSED.get(),
            PACKAGE_STOP.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TrolleyBufferBlockEntity>> BUFFER_BE =
        BLOCK_ENTITY_TYPES.register("trolley_buffer", () -> BlockEntityType.Builder.of(
            (pos, state) -> new TrolleyBufferBlockEntity(Trolleys.BUFFER_BE.get(), pos, state), BUFFER.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SortingYardBlockEntity>> YARD_BE =
        BLOCK_ENTITY_TYPES.register("sorting_yard", () -> BlockEntityType.Builder.of(
            (pos, state) -> new SortingYardBlockEntity(Trolleys.YARD_BE.get(), pos, state), YARD.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<RailControlBlockEntity>> CONTROL_BE =
        BLOCK_ENTITY_TYPES.register("rail_control", () -> BlockEntityType.Builder.of(
            (pos, state) -> new RailControlBlockEntity(Trolleys.CONTROL_BE.get(), pos, state), SIGNAL.get(), BOOSTER.get(),
            BRAKE.get(), DETECTOR.get(), TRAIN_SIGNAL.get(), TRAIN_BOARD.get(), WEAR_DETECTOR.get(), FILL_DETECTOR.get(), MERGE_GATE.get(), CARGO_DETECTOR.get(), LINE_MONITOR.get(), FLUID_DETECTOR.get(), DISPATCH_MONITOR.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<DispatchControllerBlockEntity>> DISPATCH_BE =
        BLOCK_ENTITY_TYPES.register("dispatch_controller", () -> BlockEntityType.Builder.of(
            (pos, state) -> new DispatchControllerBlockEntity(Trolleys.DISPATCH_BE.get(), pos, state), DISPATCH.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<DemandStationBlockEntity>> DEMAND_BE =
        BLOCK_ENTITY_TYPES.register("demand_station", () -> BlockEntityType.Builder.of(
            (pos, state) -> new DemandStationBlockEntity(Trolleys.DEMAND_BE.get(), pos, state), DEMAND.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ParkingYardBlockEntity>> YARD_PARK_BE =
        BLOCK_ENTITY_TYPES.register("parking_yard", () -> BlockEntityType.Builder.of(
            (pos, state) -> new ParkingYardBlockEntity(Trolleys.YARD_PARK_BE.get(), pos, state), PARKING.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<WaypointPostBlockEntity>> WAYPOINT_BE =
        BLOCK_ENTITY_TYPES.register("waypoint_post", () -> BlockEntityType.Builder.of(
            (pos, state) -> new WaypointPostBlockEntity(Trolleys.WAYPOINT_BE.get(), pos, state), WAYPOINT.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TimetableDepotBlockEntity>> TIMETABLE_BE =
        BLOCK_ENTITY_TYPES.register("timetable_depot", () -> BlockEntityType.Builder.of(
            (pos, state) -> new TimetableDepotBlockEntity(Trolleys.TIMETABLE_BE.get(), pos, state), TIMETABLE.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ColourSorterBlockEntity>> SORTER_BE =
        BLOCK_ENTITY_TYPES.register("colour_sorter", () -> BlockEntityType.Builder.of(
            (pos, state) -> new ColourSorterBlockEntity(Trolleys.SORTER_BE.get(), pos, state), SORTER.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<RouteCopierBlockEntity>> COPIER_BE =
        BLOCK_ENTITY_TYPES.register("route_copier", () -> BlockEntityType.Builder.of(
            (pos, state) -> new RouteCopierBlockEntity(Trolleys.COPIER_BE.get(), pos, state), COPIER.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FilteredStationBlockEntity>> FILTERED_BE =
        BLOCK_ENTITY_TYPES.register("filtered_station", () -> BlockEntityType.Builder.of(
            (pos, state) -> new FilteredStationBlockEntity(Trolleys.FILTERED_BE.get(), pos, state), FILTERED.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<UpgradeBenchBlockEntity>> UPGRADE_BENCH_BE =
        BLOCK_ENTITY_TYPES.register("upgrade_bench", () -> BlockEntityType.Builder.of(
            (pos, state) -> new UpgradeBenchBlockEntity(Trolleys.UPGRADE_BENCH_BE.get(), pos, state), UPGRADE_BENCH.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TrolleyAssemblerBlockEntity>> ASSEMBLER_BE =
        BLOCK_ENTITY_TYPES.register("trolley_assembler", () -> BlockEntityType.Builder.of(
            (pos, state) -> new TrolleyAssemblerBlockEntity(Trolleys.ASSEMBLER_BE.get(), pos, state), ASSEMBLER.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AutoPainterBlockEntity>> AUTO_PAINTER_BE =
        BLOCK_ENTITY_TYPES.register("auto_painter", () -> BlockEntityType.Builder.of(
            (pos, state) -> new AutoPainterBlockEntity(Trolleys.AUTO_PAINTER_BE.get(), pos, state), AUTO_PAINTER.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<RouteProgrammerBlockEntity>> PROGRAMMER_BE =
        BLOCK_ENTITY_TYPES.register("route_programmer", () -> BlockEntityType.Builder.of(
            (pos, state) -> new RouteProgrammerBlockEntity(Trolleys.PROGRAMMER_BE.get(), pos, state), PROGRAMMER.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CargoDumperBlockEntity>> DUMPER_BE =
        BLOCK_ENTITY_TYPES.register("cargo_dumper", () -> BlockEntityType.Builder.of(
            (pos, state) -> new CargoDumperBlockEntity(Trolleys.DUMPER_BE.get(), pos, state), DUMPER.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BulkLoaderBlockEntity>> BULK_LOADER_BE =
        BLOCK_ENTITY_TYPES.register("bulk_loader", () -> BlockEntityType.Builder.of(
            (pos, state) -> new BulkLoaderBlockEntity(Trolleys.BULK_LOADER_BE.get(), pos, state), BULK_LOADER.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TrolleyInserterBlockEntity>> INSERTER_BE =
        BLOCK_ENTITY_TYPES.register("trolley_inserter", () -> BlockEntityType.Builder.of(
            (pos, state) -> new TrolleyInserterBlockEntity(Trolleys.INSERTER_BE.get(), pos, state), INSERTER.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TrolleyEjectorBlockEntity>> EJECTOR_BE =
        BLOCK_ENTITY_TYPES.register("trolley_ejector", () -> BlockEntityType.Builder.of(
            (pos, state) -> new TrolleyEjectorBlockEntity(Trolleys.EJECTOR_BE.get(), pos, state), EJECTOR.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ServiceBayBlockEntity>> SERVICE_BAY_BE =
        BLOCK_ENTITY_TYPES.register("trolley_service_bay", () -> BlockEntityType.Builder.of(
            (pos, state) -> new ServiceBayBlockEntity(Trolleys.SERVICE_BAY_BE.get(), pos, state), SERVICE_BAY.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<LubricatorArmBlockEntity>> LUBRICATOR_BE =
        BLOCK_ENTITY_TYPES.register("lubricator_arm", () -> BlockEntityType.Builder.of(
            (pos, state) -> new LubricatorArmBlockEntity(Trolleys.LUBRICATOR_BE.get(), pos, state), LUBRICATOR.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TierStationBlockEntity>> TIER_STATION_BE =
        BLOCK_ENTITY_TYPES.register("tier_loading_station", () -> BlockEntityType.Builder.of(
            (pos, state) -> new TierStationBlockEntity(Trolleys.TIER_STATION_BE.get(), pos, state), BRONZE_STATION.get(),
            STEEL_STATION.get(), TITANIUM_STATION.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FluidStationBlockEntity>> FLUID_STATION_BE =
        BLOCK_ENTITY_TYPES.register("fluid_station", () -> BlockEntityType.Builder.of(
            (pos, state) -> new FluidStationBlockEntity(Trolleys.FLUID_STATION_BE.get(), pos, state), FLUID_STATION.get(),
            ADDRESSED_FLUID_STATION.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TrolleyHangarBlockEntity>> HANGAR_BE =
        BLOCK_ENTITY_TYPES.register("trolley_hangar", () -> BlockEntityType.Builder.of(
            (pos, state) -> new TrolleyHangarBlockEntity(Trolleys.HANGAR_BE.get(), pos, state), HANGAR.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TransshipmentDockBlockEntity>> DOCK_BE =
        BLOCK_ENTITY_TYPES.register("transshipment_dock", () -> BlockEntityType.Builder.of(
            (pos, state) -> new TransshipmentDockBlockEntity(Trolleys.DOCK_BE.get(), pos, state), DOCK.get()).build(null));

    // ---- Bulk freight (Trolley Automation chat 7) ---------------------------------------------------------------

    public static final DeferredItem<TrolleyItem> FREIGHT_TROLLEY = ITEMS.registerItem("freight_trolley",
        props -> new TrolleyItem(props, FREIGHT_SLOTS, RailTier.TITANIUM, FREIGHT_FACTOR, TrolleyItem.Kind.GENERAL));
    public static final DeferredItem<HopperTrolleyItem> HOPPER_TROLLEY = ITEMS.registerItem("hopper_trolley", HopperTrolleyItem::new);

    public static final DeferredBlock<VaultDockBlock> VAULT_DOCK = BLOCKS.registerBlock("vault_dock",
        props -> new VaultDockBlock(props, false), props(MapColor.COLOR_LIGHT_BLUE, SoundType.NETHERITE_BLOCK));
    public static final DeferredBlock<VaultDockBlock> COMPRESSED_VAULT_DOCK = BLOCKS.registerBlock("compressed_vault_dock",
        props -> new VaultDockBlock(props, true), props(MapColor.COLOR_BLUE, SoundType.NETHERITE_BLOCK));
    public static final DeferredBlock<FluidDockBlock> FLUID_DOCK = BLOCKS.registerBlock("fluid_dock", FluidDockBlock::new,
        props(MapColor.COLOR_CYAN, SoundType.NETHERITE_BLOCK));
    public static final DeferredBlock<WorkshopBlock> FLOOR_GRABBER = BLOCKS.registerBlock("floor_grabber",
        props -> new WorkshopBlock(props, StationMode.LOAD, false, () -> Trolleys.GRABBER_BE.get()), props(MapColor.COLOR_BROWN, SoundType.COPPER));

    public static final DeferredItem<BlockItem> VAULT_DOCK_ITEM = ITEMS.registerSimpleBlockItem(VAULT_DOCK);
    public static final DeferredItem<BlockItem> COMPRESSED_VAULT_DOCK_ITEM = ITEMS.registerSimpleBlockItem(COMPRESSED_VAULT_DOCK);
    public static final DeferredItem<BlockItem> FLUID_DOCK_ITEM = ITEMS.registerSimpleBlockItem(FLUID_DOCK);
    public static final DeferredItem<BlockItem> FLOOR_GRABBER_ITEM = ITEMS.registerSimpleBlockItem(FLOOR_GRABBER);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<VaultDockBlockEntity>> VAULT_DOCK_BE =
        BLOCK_ENTITY_TYPES.register("vault_dock", () -> BlockEntityType.Builder.<VaultDockBlockEntity>of(
            (pos, state) -> new VaultDockBlockEntity(Trolleys.VAULT_DOCK_BE.get(), pos, state), VAULT_DOCK.get(),
            COMPRESSED_VAULT_DOCK.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FluidDockBlockEntity>> FLUID_DOCK_BE =
        BLOCK_ENTITY_TYPES.register("fluid_dock", () -> BlockEntityType.Builder.<FluidDockBlockEntity>of(
            (pos, state) -> new FluidDockBlockEntity(Trolleys.FLUID_DOCK_BE.get(), pos, state), FLUID_DOCK.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<LoadingStationBlockEntity>> GRABBER_BE =
        BLOCK_ENTITY_TYPES.register("floor_grabber", () -> BlockEntityType.Builder.<LoadingStationBlockEntity>of(
            (pos, state) -> new FloorGrabberBlockEntity(Trolleys.GRABBER_BE.get(), pos, state), FLOOR_GRABBER.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<OverflowSwitchBlockEntity>> OVERFLOW_BE =
        BLOCK_ENTITY_TYPES.register("overflow_switch", () -> BlockEntityType.Builder.of(
            (pos, state) -> new OverflowSwitchBlockEntity(Trolleys.OVERFLOW_BE.get(), pos, state), OVERFLOW_SWITCH.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<RatioSwitchBlockEntity>> RATIO_BE =
        BLOCK_ENTITY_TYPES.register("ratio_switch", () -> BlockEntityType.Builder.of(
            (pos, state) -> new RatioSwitchBlockEntity(Trolleys.RATIO_BE.get(), pos, state), RATIO_SWITCH.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FreightRequesterBlockEntity>> REQUESTER_BE =
        BLOCK_ENTITY_TYPES.register("freight_requester", () -> BlockEntityType.Builder.<FreightRequesterBlockEntity>of(
            (pos, state) -> new FreightRequesterBlockEntity(Trolleys.REQUESTER_BE.get(), pos, state), REQUESTER.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<LoadingStationBlockEntity>> STOCK_STATION_BE =
        BLOCK_ENTITY_TYPES.register("stock_loading_station", () -> BlockEntityType.Builder.<LoadingStationBlockEntity>of(
            (pos, state) -> new StockStationBlockEntity(Trolleys.STOCK_STATION_BE.get(), pos, state), STOCK_STATION.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<LoadingStationBlockEntity>> RESTOCK_STATION_BE =
        BLOCK_ENTITY_TYPES.register("restock_station", () -> BlockEntityType.Builder.<LoadingStationBlockEntity>of(
            (pos, state) -> new RestockStationBlockEntity(Trolleys.RESTOCK_STATION_BE.get(), pos, state), RESTOCK_STATION.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FreightBoardBlockEntity>> BOARD_BE =
        BLOCK_ENTITY_TYPES.register("freight_board", () -> BlockEntityType.Builder.<FreightBoardBlockEntity>of(
            (pos, state) -> new FreightBoardBlockEntity(Trolleys.BOARD_BE.get(), pos, state), FREIGHT_BOARD.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AddressSwitchBlockEntity>> ADDRESS_SWITCH_BE =
        BLOCK_ENTITY_TYPES.register("address_switch", () -> BlockEntityType.Builder.<AddressSwitchBlockEntity>of(
            (pos, state) -> new AddressSwitchBlockEntity(Trolleys.ADDRESS_SWITCH_BE.get(), pos, state), ADDRESS_SWITCH.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<LoadingStationBlockEntity>> GAUGE_BE =
        BLOCK_ENTITY_TYPES.register("gauge_station", () -> BlockEntityType.Builder.<LoadingStationBlockEntity>of(
            (pos, state) -> new GaugeStationBlockEntity(Trolleys.GAUGE_BE.get(), pos, state), GAUGE_STATION.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<LoadingStationBlockEntity>> BATCH_BE =
        BLOCK_ENTITY_TYPES.register("batch_station", () -> BlockEntityType.Builder.<LoadingStationBlockEntity>of(
            (pos, state) -> new BatchStationBlockEntity(Trolleys.BATCH_BE.get(), pos, state), BATCH_STATION.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CrossDockBlockEntity>> CROSS_DOCK_BE =
        BLOCK_ENTITY_TYPES.register("cross_dock", () -> BlockEntityType.Builder.<CrossDockBlockEntity>of(
            (pos, state) -> new CrossDockBlockEntity(Trolleys.CROSS_DOCK_BE.get(), pos, state), CROSS_DOCK.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<LoadingStationBlockEntity>> WAREHOUSE_BE =
        BLOCK_ENTITY_TYPES.register("overflow_warehouse", () -> BlockEntityType.Builder.<LoadingStationBlockEntity>of(
            (pos, state) -> new OverflowWarehouseBlockEntity(Trolleys.WAREHOUSE_BE.get(), pos, state), WAREHOUSE.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ShortageAlarmBlockEntity>> ALARM_BE =
        BLOCK_ENTITY_TYPES.register("shortage_alarm", () -> BlockEntityType.Builder.<ShortageAlarmBlockEntity>of(
            (pos, state) -> new ShortageAlarmBlockEntity(Trolleys.ALARM_BE.get(), pos, state), SHORTAGE_ALARM.get()).build(null));

    public static final DeferredHolder<DisplaySource, RouteDisplaySource> ROUTE_SOURCE =
        Logistics2.DISPLAY_SOURCES.register("route", RouteDisplaySource::new);
    public static final DeferredHolder<DisplaySource, TrolleyDisplaySource> DISPLAY_SOURCE =
        Logistics2.DISPLAY_SOURCES.register("trolley", TrolleyDisplaySource::new);

    private Trolleys() {}

    /** Loading the class adds the blocks, items and block entity types to our registers. */
    public static void init(IEventBus modEventBus) {
        COMPONENTS.register(modEventBus);
        java.util.Objects.requireNonNull(TrolleyCondition.WEAR_RULE); // registers the gamerule before a world loads
        TrolleyDecor.init();
        TrolleyPlatforms.init();
    }

    /** Called inside commonSetup's enqueueWork. */
    public static void commonSetup() {
        BlockStressValues.IMPACTS.register(WHEEL.get(), () -> WHEEL_STRESS);
        DisplaySource.BY_BLOCK.add(DETECTOR.get(), DISPLAY_SOURCE.get());
        DisplaySource.BY_BLOCK.add(STATION.get(), DISPLAY_SOURCE.get());
        DisplaySource.BY_BLOCK.add(ADDRESSED.get(), DISPLAY_SOURCE.get());
        DisplaySource.BY_BLOCK.add(PACKAGE_STOP.get(), DISPLAY_SOURCE.get());
        for (DeferredBlock<? extends Block> block : List.of(FILL_DETECTOR, FLUID_DETECTOR, MERGE_GATE, CARGO_DETECTOR, LINE_MONITOR, FILTERED, BRONZE_STATION, STEEL_STATION, TITANIUM_STATION, DOCK, UPGRADE_BENCH,
            FLUID_STATION, ADDRESSED_FLUID_STATION, SERVICE_BAY, LUBRICATOR, WEAR_DETECTOR,
            ASSEMBLER, AUTO_PAINTER, PROGRAMMER, DUMPER, BULK_LOADER, INSERTER, EJECTOR, DISPATCH, DEMAND, DISPATCH_MONITOR,
            REQUESTER, STOCK_STATION, RESTOCK_STATION, FREIGHT_BOARD,
            GAUGE_STATION, BATCH_STATION, CROSS_DOCK, WAREHOUSE, SHORTAGE_ALARM,
            VAULT_DOCK, COMPRESSED_VAULT_DOCK, FLUID_DOCK, FLOOR_GRABBER, COUPLER, DECOUPLING_YARD, TRAIN_STATION, TRAIN_BOARD))
            DisplaySource.BY_BLOCK.add(block.get(), DISPLAY_SOURCE.get());
        for (DeferredBlock<? extends Block> block : List.of(STATION, ADDRESSED, PACKAGE_STOP, DEPOT, BUFFER, TIMETABLE, WAYPOINT,
            FILTERED, BRONZE_STATION, STEEL_STATION, TITANIUM_STATION, HANGAR, DOCK, UPGRADE_BENCH, FLUID_STATION, ADDRESSED_FLUID_STATION,
            SERVICE_BAY, ASSEMBLER, AUTO_PAINTER, PROGRAMMER, DUMPER, BULK_LOADER, INSERTER, EJECTOR, DEMAND, PARKING, STOCK_STATION, RESTOCK_STATION,
            GAUGE_STATION, BATCH_STATION, CROSS_DOCK, WAREHOUSE, VAULT_DOCK, COMPRESSED_VAULT_DOCK, FLUID_DOCK, FLOOR_GRABBER, COUPLER, DECOUPLING_YARD, TRAIN_STATION))
            DisplaySource.BY_BLOCK.add(block.get(), ROUTE_SOURCE.get());
        NeoForge.EVENT_BUS.addListener(TrolleyUpgradeEvents::onAnvil);
        NeoForge.EVENT_BUS.addListener(TrolleyUpgradeEvents::onTaken);
    }

    public static List<DeferredItem<? extends Item>> tabItems() {
        return List.of(RAIL_ITEM, SWITCH_ITEM, DEPOT_ITEM, STATION_ITEM, WHEEL_ITEM, TROLLEY, ADDRESSED_ITEM, PACKAGE_STOP_ITEM,
            BUFFER_ITEM, SIGNAL_ITEM, BOOSTER_ITEM, BRAKE_ITEM, DETECTOR_ITEM, BRONZE_RAIL_ITEM, STEEL_RAIL_ITEM, TITANIUM_RAIL_ITEM,
            BLAZESTEEL_RAIL_ITEM, CRYOSTEEL_RAIL_ITEM, EXPRESS_TROLLEY, CRATE_TROLLEY, COMPRESSED_TROLLEY, CRYOSTEEL_TROLLEY, HYPER_TROLLEY,
            BEARING_UPGRADE, BEARING_II_UPGRADE, BEARING_III_UPGRADE, RACK_UPGRADE, RACK_II_UPGRADE, RACK_III_UPGRADE, LOCK_UPGRADE,
            PLATE_UPGRADE, FILTER_UPGRADE, MOTOR_UPGRADE, UPGRADE_TEMPLATE, UPGRADE_BENCH_ITEM, YARD_ITEM, ROUTE_CARD, WAYPOINT_ITEM, TIMETABLE_ITEM, CALL_BUTTON_ITEM,
            TrolleyDecor.GANTRY_SUPPORT_ITEM, TrolleyDecor.PLATFORM_CANOPY_ITEM, TrolleyDecor.STATION_SIGN_ITEM,
            TrolleyDecor.HANGING_LANTERN_ITEM, PAINTER_ITEM, SORTER_ITEM, COPIER_ITEM, BELL_ITEM, FILTERED_ITEM, DOCK_ITEM,
            BRONZE_STATION_ITEM, STEEL_STATION_ITEM, TITANIUM_STATION_ITEM, HANGAR_ITEM, FILL_DETECTOR_ITEM, OVERFLOW_SWITCH_ITEM, RATIO_SWITCH_ITEM, MERGE_GATE_ITEM, CARGO_DETECTOR_ITEM,
            LINE_MONITOR_ITEM, TANKER_TROLLEY, COMPRESSED_TANKER_TROLLEY, INSULATED_TANKER_TROLLEY, FLUID_STATION_ITEM,
            ADDRESSED_FLUID_STATION_ITEM, FLUID_DETECTOR_ITEM, COMPRESSED_RAIL_ITEM, RAIL_COVER_ITEM, WALL_HATCH_ITEM, DISPLAY_STAND_ITEM,
            TrolleyPlatforms.FLOOR_ITEM, TrolleyPlatforms.EDGE_ITEM, TrolleyPlatforms.RAILING_ITEM,
            SERVICE_BAY_ITEM, LUBRICATOR_ITEM, WEAR_DETECTOR_ITEM, MAINTENANCE_KIT, SEALED_BEARING_UPGRADE,
            ASSEMBLER_ITEM, AUTO_PAINTER_ITEM, PROGRAMMER_ITEM, DUMPER_ITEM, BULK_LOADER_ITEM, INSERTER_ITEM, EJECTOR_ITEM,
            DISPATCH_ITEM, DEMAND_ITEM, PARKING_ITEM, DISPATCH_MONITOR_ITEM, PRIORITY_TAG,
            ORDER_TICKET, REQUESTER_ITEM, STOCK_STATION_ITEM, RESTOCK_STATION_ITEM, FREIGHT_BOARD_ITEM, ADDRESS_SWITCH_ITEM,
            GAUGE_STATION_ITEM, BATCH_STATION_ITEM, CROSS_DOCK_ITEM, WAREHOUSE_ITEM, SHORTAGE_ALARM_ITEM, RETURN_STAMP,
            VAULT_DOCK_ITEM, COMPRESSED_VAULT_DOCK_ITEM, FLUID_DOCK_ITEM, FLOOR_GRABBER_ITEM, FREIGHT_TROLLEY, HOPPER_TROLLEY,
            TRACTOR_TROLLEY, COUPLER_ITEM, DECOUPLING_YARD_ITEM, TRAIN_STATION_ITEM, TRAIN_SIGNAL_ITEM, TRAIN_BOARD_ITEM);
    }

    /** The item of an upgrade. */
    static Item upgradeItem(TrolleyUpgrade upgrade) {
        return (switch (upgrade) {
            case BEARING -> BEARING_UPGRADE;
            case BEARING_II -> BEARING_II_UPGRADE;
            case BEARING_III -> BEARING_III_UPGRADE;
            case RACK -> RACK_UPGRADE;
            case RACK_II -> RACK_II_UPGRADE;
            case RACK_III -> RACK_III_UPGRADE;
            case LOCK -> LOCK_UPGRADE;
            case ADDRESS_PLATE -> PLATE_UPGRADE;
            case CARGO_FILTER -> FILTER_UPGRADE;
            case SELF_DRIVE -> MOTOR_UPGRADE;
            case SEALED_BEARING -> SEALED_BEARING_UPGRADE;
        }).get();
    }

    /** Cargo slots a Rack adds (null = no Rack). */
    static int rackSlots(TrolleyUpgrade rack) {
        return rack == null ? 0 : rack.tier() * RACK_SLOTS;
    }

    /** Every trolley kind (the client tints them with the trolley's paint). */
    public static List<DeferredItem<? extends TrolleyItem>> trolleyItems() {
        return plusKit(List.of(TROLLEY, EXPRESS_TROLLEY, CRATE_TROLLEY, COMPRESSED_TROLLEY, CRYOSTEEL_TROLLEY, HYPER_TROLLEY,
            TANKER_TROLLEY, COMPRESSED_TANKER_TROLLEY, INSULATED_TANKER_TROLLEY, FREIGHT_TROLLEY, HOPPER_TROLLEY,
            TRACTOR_TROLLEY));
    }

    /** The mod's own trolleys and those of tools/tables/trolleys_table.py. */
    private static List<DeferredItem<? extends TrolleyItem>> plusKit(List<DeferredItem<? extends TrolleyItem>> own) {
        List<DeferredItem<? extends TrolleyItem>> all = new java.util.ArrayList<>(own);
        all.addAll(com.more_recipes.even_more_recipes.trolley.kit.TrolleyKit.trolleys());
        return all;
    }

    /** The Tanker Trolleys are fluid-handler items (Create's spouts, drains and pipes can fill and empty them). */
    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerItem(Capabilities.FluidHandler.ITEM, (stack, ctx) -> TankerTrolleyItem.handler(stack),
            TANKER_TROLLEY.get(), COMPRESSED_TANKER_TROLLEY.get(), INSULATED_TANKER_TROLLEY.get());
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, LUBRICATOR_BE.get(), (be, side) -> be.fluidHandler());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, INSERTER_BE.get(), (be, side) -> be.itemHandler());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, EJECTOR_BE.get(), (be, side) -> be.itemHandler());
    }

    /**
     * Blocks per tick a trolley launches at: the line's Drive Wheel (|RPM| / 64, cap 4) or, with none running, gravity
     * ({@link #GRAVITY_SPEED}) on a route that never climbs and drops at least one block per {@link #GRAVITY_SLOPE}
     * parts; never above the lowest rail cap on the route (times the trolley's {@link TrolleyItem#speedFactorOf}, at most
     * {@link #HARD_SPEED}). A Self-Drive Motor gives at least {@link #MOTOR_SPEED} on any route. 0 = it cannot move.
     */
    static float launchSpeed(Level level, PneumaticNetwork network, PneumaticNetwork.Plan plan, ItemStack trolley) {
        float cap = effectiveCap(plan.cap(), trolley);
        float drive = network.speed(level);
        if (TrolleyItem.hasUpgrade(trolley, TrolleyUpgrade.SELF_DRIVE))
            drive = Math.max(drive, MOTOR_SPEED);
        if (drive > 0)
            return conditioned(level, plan.cap(), Math.min(drive, cap), trolley);
        int ups = 0;
        int downs = 0;
        for (byte step : plan.route()) {
            Direction dir = Direction.from3DDataValue(step);
            if (dir == Direction.UP)
                ups++;
            else if (dir == Direction.DOWN)
                downs++;
        }
        if (ups == 0 && downs > 0 && downs * GRAVITY_SLOPE >= plan.route().length)
            return conditioned(level, plan.cap(), Math.min(GRAVITY_SPEED, cap), trolley);
        return 0;
    }

    /** A speed after the trolley's wear and lubrication; the hard limit of the route still holds. */
    public static float conditioned(Level level, float railCap, float speed, ItemStack trolley) {
        float factor = TrolleyCondition.of(trolley).speedFactor(TrolleyCondition.wearOn(level));
        float hard = railCap > BASE_HARD_SPEED && railCap != Float.MAX_VALUE ? HARD_SPEED : BASE_HARD_SPEED;
        return Math.min(hard, speed * factor);
    }

    /** A route's rail cap for one trolley: no rail on the route = Frontier speed; the trolley's factor applies; never above {@link #BASE_HARD_SPEED} ({@link #HARD_SPEED} with a Cryosteel rail). */
    public static float effectiveCap(float railCap, ItemStack trolley) {
        float cap = railCap == Float.MAX_VALUE ? FRONTIER_SPEED : railCap;
        cap *= TrolleyItem.speedFactorOf(trolley);
        return Math.min(cap, railCap > BASE_HARD_SPEED && railCap != Float.MAX_VALUE ? HARD_SPEED : BASE_HARD_SPEED);
    }
}
