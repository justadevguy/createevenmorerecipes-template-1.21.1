package com.more_recipes.even_more_recipes.travel;

import com.more_recipes.even_more_recipes.travel.flight.Flight;
import com.more_recipes.even_more_recipes.travel.rail.Rails;
import static com.more_recipes.even_more_recipes.CreateEvenMoreRecipes.BLOCKS;
import static com.more_recipes.even_more_recipes.CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES;
import static com.more_recipes.even_more_recipes.CreateEvenMoreRecipes.ITEMS;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.logistics2.Logistics2;
import com.more_recipes.even_more_recipes.travel.launch.Launchers;
import com.more_recipes.even_more_recipes.travel.rope.Ropeways;
import com.more_recipes.even_more_recipes.travel.station.Stations;
import com.more_recipes.even_more_recipes.travel.walk.Walks;
import com.more_recipes.even_more_recipes.travel.water.Waterways;
import com.more_recipes.even_more_recipes.travel.wear.Wearables;
import com.more_recipes.even_more_recipes.travel.zip.Ziplines;
import com.more_recipes.even_more_recipes.trolley.RailPartBlockEntity;
import com.simibubi.create.api.behaviour.display.DisplaySource;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Fast travel (guide/systems/fast-travel.md). Rider seats on the Overhead Rails; {@link Ziplines} holds the cables. */
public final class Travel {

    public static final DeferredRegister<EntityType<?>> ENTITIES =
        DeferredRegister.create(Registries.ENTITY_TYPE, CreateEvenMoreRecipes.MODID);

    private static BlockBehaviour.Properties props() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).sound(SoundType.COPPER).strength(2.0f, 6.0f)
            .noOcclusion().requiresCorrectToolForDrops();
    }

    public static final DeferredBlock<BoardingStationBlock> BOARDING_STATION =
        BLOCKS.registerBlock("boarding_station", BoardingStationBlock::new, props());
    public static final DeferredBlock<RiderCallButtonBlock> CALL_BUTTON =
        BLOCKS.registerBlock("rider_call_button", RiderCallButtonBlock::new, props());

    public static final DeferredBlock<RiderSwitchBlock> SWITCH =
        BLOCKS.registerBlock("rider_switch", RiderSwitchBlock::new, props());
    public static final DeferredItem<BlockItem> SWITCH_ITEM = ITEMS.registerSimpleBlockItem(SWITCH);
    public static final DeferredItem<BlockItem> BOARDING_STATION_ITEM = ITEMS.registerSimpleBlockItem(BOARDING_STATION);
    public static final DeferredItem<BlockItem> CALL_BUTTON_ITEM = ITEMS.registerSimpleBlockItem(CALL_BUTTON);

    public static final DeferredItem<RiderSeatItem> TROLLEY_SEAT = seat(SeatTier.TROLLEY);
    public static final DeferredItem<RiderSeatItem> EXPRESS_SEAT = seat(SeatTier.EXPRESS);
    public static final DeferredItem<RiderSeatItem> TITANIUM_SEAT = seat(SeatTier.TITANIUM);
    public static final DeferredItem<RiderSeatItem> TANDEM_SEAT = seat(SeatTier.TANDEM);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BoardingStationBlockEntity>> BOARDING_BE =
        BLOCK_ENTITY_TYPES.register("boarding_station", () -> BlockEntityType.Builder.of(
            (pos, state) -> new BoardingStationBlockEntity(Travel.BOARDING_BE.get(), pos, state), BOARDING_STATION.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<RailPartBlockEntity>> SWITCH_BE =
        BLOCK_ENTITY_TYPES.register("rider_switch", () -> BlockEntityType.Builder.of(
            (pos, state) -> new RailPartBlockEntity(Travel.SWITCH_BE.get(), pos, state), SWITCH.get()).build(null));

    public static final DeferredHolder<EntityType<?>, EntityType<RiderSeatEntity>> SEAT_ENTITY =
        ENTITIES.register("rider_seat", () -> EntityType.Builder.<RiderSeatEntity>of(RiderSeatEntity::new, MobCategory.MISC)
            .sized(0.6f, 0.1f)
            .clientTrackingRange(10)
            .updateInterval(20)
            .build("rider_seat"));

    public static final DeferredHolder<DisplaySource, RiderDisplaySource> DEPARTURE_BOARD =
        Logistics2.DISPLAY_SOURCES.register("departure_board", RiderDisplaySource::new);

    private Travel() {}

    private static DeferredItem<RiderSeatItem> seat(SeatTier tier) {
        return ITEMS.registerItem(tier.id, props -> new RiderSeatItem(props, tier), new Item.Properties().stacksTo(1));
    }

    /** Loading the class adds the blocks, items and block entity type to our registers. */
    public static void init(IEventBus modEventBus) {
        ENTITIES.register(modEventBus);
        modEventBus.addListener(RiderPackets::register);
        Ziplines.init(modEventBus);
        Ropeways.init(modEventBus);
        Rails.init();
        TravelKit.init(modEventBus);
        Launchers.init();
        Walks.init();
        Waterways.init();
        Wearables.init();
        Flight.init(modEventBus);
        Stations.init(modEventBus);
    }

    /** Called inside commonSetup's enqueueWork. */
    public static void commonSetup() {
        DisplaySource.BY_BLOCK.add(BOARDING_STATION.get(), DEPARTURE_BOARD.get());
        Ziplines.commonSetup();
        Ropeways.commonSetup();
        Launchers.commonSetup();
        Walks.commonSetup();
        TravelKit.commonSetup();
        Waterways.commonSetup();
    }

    public static List<DeferredItem<? extends Item>> tabItems() {
        List<DeferredItem<? extends Item>> items = new ArrayList<>(
            List.of(TROLLEY_SEAT, EXPRESS_SEAT, TITANIUM_SEAT, TANDEM_SEAT, BOARDING_STATION_ITEM, CALL_BUTTON_ITEM,
                SWITCH_ITEM));
        items.addAll(Ziplines.tabItems());
        items.addAll(Ropeways.tabItems());
        items.addAll(Rails.tabItems());
        items.addAll(Launchers.tabItems());
        items.addAll(Flight.tabItems());
        items.addAll(Walks.tabItems());
        items.addAll(Waterways.tabItems());
        items.addAll(Wearables.tabItems());
        items.addAll(Stations.tabItems());
        items.addAll(TravelKit.tabItems());
        return items;
    }
}
