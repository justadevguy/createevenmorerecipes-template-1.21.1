package com.more_recipes.even_more_recipes.travel.station;

import static com.more_recipes.even_more_recipes.CreateEvenMoreRecipes.BLOCKS;
import static com.more_recipes.even_more_recipes.CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES;
import static com.more_recipes.even_more_recipes.CreateEvenMoreRecipes.ITEMS;
import java.util.ArrayList;
import java.util.List;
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

/** Fast Travel chat 11: route map table, waypoint signpost, tickets, turnstile and station announcer. */
public final class Stations {

    public static final String TEXT = "createevenmorerecipes.station.";

    private static BlockBehaviour.Properties props(MapColor color, SoundType sound) {
        return BlockBehaviour.Properties.of().mapColor(color).sound(sound).strength(2.0f, 6.0f).noOcclusion();
    }

    public static final DeferredBlock<RouteMapTableBlock> MAP_TABLE = BLOCKS.registerBlock("route_map_table",
        RouteMapTableBlock::new, props(MapColor.WOOD, SoundType.WOOD));
    public static final DeferredBlock<WaypointSignpostBlock> SIGNPOST = BLOCKS.registerBlock("waypoint_signpost",
        WaypointSignpostBlock::new, props(MapColor.WOOD, SoundType.WOOD));
    public static final DeferredBlock<TurnstileBlock> TURNSTILE = BLOCKS.registerBlock("turnstile",
        TurnstileBlock::new, props(MapColor.METAL, SoundType.METAL).requiresCorrectToolForDrops());
    public static final DeferredBlock<StationAnnouncerBlock> ANNOUNCER = BLOCKS.registerBlock("station_announcer",
        StationAnnouncerBlock::new, props(MapColor.COLOR_ORANGE, SoundType.COPPER).requiresCorrectToolForDrops());

    private static final List<DeferredItem<BlockItem>> BLOCK_ITEMS = List.of(
        ITEMS.registerSimpleBlockItem(MAP_TABLE), ITEMS.registerSimpleBlockItem(SIGNPOST),
        ITEMS.registerSimpleBlockItem(TURNSTILE), ITEMS.registerSimpleBlockItem(ANNOUNCER));

    public static final DeferredItem<Item> TICKET = ITEMS.registerSimpleItem("ticket");
    public static final DeferredItem<PassItem> PUNCHED_TICKET =
        ITEMS.registerItem("punched_ticket", PassItem::new, new Item.Properties());
    public static final DeferredItem<PassItem> SEASON_PASS =
        ITEMS.registerItem("season_pass", PassItem::new, new Item.Properties().stacksTo(1));
    public static final DeferredItem<TicketPunchItem> PUNCH =
        ITEMS.registerItem("ticket_punch", TicketPunchItem::new, new Item.Properties().stacksTo(1));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SignpostBlockEntity>> SIGNPOST_BE =
        BLOCK_ENTITY_TYPES.register("waypoint_signpost", () -> BlockEntityType.Builder.of(
            (pos, state) -> new SignpostBlockEntity(Stations.SIGNPOST_BE.get(), pos, state), SIGNPOST.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TurnstileBlockEntity>> TURNSTILE_BE =
        BLOCK_ENTITY_TYPES.register("turnstile", () -> BlockEntityType.Builder.of(
            (pos, state) -> new TurnstileBlockEntity(Stations.TURNSTILE_BE.get(), pos, state), TURNSTILE.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AnnouncerBlockEntity>> ANNOUNCER_BE =
        BLOCK_ENTITY_TYPES.register("station_announcer", () -> BlockEntityType.Builder.of(
            (pos, state) -> new AnnouncerBlockEntity(Stations.ANNOUNCER_BE.get(), pos, state), ANNOUNCER.get()).build(null));

    private Stations() {}

    /** Loading the class adds everything to our registers. */
    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(RouteMapPackets::register);
    }

    public static List<DeferredItem<? extends Item>> tabItems() {
        List<DeferredItem<? extends Item>> items = new ArrayList<>(BLOCK_ITEMS);
        items.addAll(List.of(TICKET, PUNCHED_TICKET, PUNCH, SEASON_PASS));
        return items;
    }
}
