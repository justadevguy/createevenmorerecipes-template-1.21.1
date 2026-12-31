package com.more_recipes.even_more_recipes.travel;

import static com.more_recipes.even_more_recipes.CreateEvenMoreRecipes.BLOCKS;
import static com.more_recipes.even_more_recipes.CreateEvenMoreRecipes.ITEMS;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

import com.more_recipes.even_more_recipes.travel.launch.CannonTier;
import com.more_recipes.even_more_recipes.travel.flight.Flight;
import com.more_recipes.even_more_recipes.travel.flight.FlightTank;
import com.more_recipes.even_more_recipes.travel.flight.GliderItem;
import com.more_recipes.even_more_recipes.travel.flight.JetpackItem;
import com.more_recipes.even_more_recipes.travel.launch.AngledLaunchPadBlock;
import com.more_recipes.even_more_recipes.travel.launch.LaunchCannonBlock;
import com.more_recipes.even_more_recipes.travel.launch.Launchers;
import com.more_recipes.even_more_recipes.travel.rail.BrakeRailBlock;
import com.more_recipes.even_more_recipes.travel.rail.CartCatcherRailBlock;
import com.more_recipes.even_more_recipes.travel.rail.CartDispenserRailBlock;
import com.more_recipes.even_more_recipes.travel.rail.SpeedRailBlock;
import com.more_recipes.even_more_recipes.travel.rail.TimedStationRailBlock;
import com.more_recipes.even_more_recipes.travel.rope.CarrierItem;
import com.more_recipes.even_more_recipes.travel.rope.CarrierTier;
import com.more_recipes.even_more_recipes.travel.walk.EscalatorBlock;
import com.more_recipes.even_more_recipes.travel.walk.Walks;
import com.more_recipes.even_more_recipes.travel.walk.WalkwayBlock;
import com.more_recipes.even_more_recipes.travel.wear.ClimbingBootsItem;
import com.more_recipes.even_more_recipes.travel.wear.SkatesItem;
import com.simibubi.create.api.stress.BlockStressValues;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.event.BlockEntityTypeAddBlocksEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import com.more_recipes.even_more_recipes.indlog.floor.GravityRollerBlock;

/**
 * The Fast Travel parts that tables write: rails, moving floors, launch cannons and pads, seats, ropeway carriers and
 * flight and wear gear. Entries: tools/tables/travel_table.py and gear_table.py; never call these by hand.
 */
public final class TravelKit {

    private static final List<DeferredItem<? extends Item>> ITEM_LIST = new ArrayList<>();
    private static final List<DeferredBlock<? extends Block>> WALKWAYS = new ArrayList<>();
    private static final List<DeferredBlock<? extends Block>> ESCALATORS = new ArrayList<>();
    private static final List<DeferredBlock<LaunchCannonBlock>> CANNONS = new ArrayList<>();
    private static final List<DeferredItem<? extends Item>> TANKS = new ArrayList<>();
    private static final Map<DeferredBlock<? extends Block>, Double> STRESS = new LinkedHashMap<>();

    private TravelKit() {}

    // ---- Rails --------------------------------------------------------------------------------------------------

    public static void speedRail(String id, float maxSpeed, double boost) {
        rail(id, p -> new SpeedRailBlock(p, maxSpeed, boost));
    }

    public static void brakeRail(String id, double crawl) {
        rail(id, p -> new BrakeRailBlock(p, crawl));
    }

    public static void stationRail(String id, int... seconds) {
        rail(id, p -> new TimedStationRailBlock(p, seconds));
    }

    public static void dispenserRail(String id) {
        rail(id, CartDispenserRailBlock::new);
    }

    public static void catcherRail(String id) {
        rail(id, CartCatcherRailBlock::new);
    }

    private static <B extends Block> void rail(String id, Function<BlockBehaviour.Properties, B> factory) {
        block(id, factory, BlockBehaviour.Properties.ofFullCopy(Blocks.POWERED_RAIL));
    }

    // ---- Moving floors and launchers ----------------------------------------------------------------------------

    public static void walkway(String id, double perRpm, double cap, double stress) {
        DeferredBlock<WalkwayBlock> block = block(id, p -> new WalkwayBlock(p, perRpm, cap), machine());
        WALKWAYS.add(block);
        STRESS.put(block, stress);
    }

    public static void escalator(String id, double perRpm, double cap, double stress) {
        DeferredBlock<EscalatorBlock> block = block(id, p -> new EscalatorBlock(p, perRpm, cap), machine());
        ESCALATORS.add(block);
        STRESS.put(block, stress);
    }

    private static final List<String> ROLLERS = new ArrayList<>();

    /** A Gravity Roller of its own speed. */
    public static void roller(String id, double speed) {
        block(id, p -> new GravityRollerBlock(p, speed), machine());
        ROLLERS.add(id);
    }

    /** Ids of the table rollers, for their Ponder scene. */
    public static List<String> rollers() {
        return ROLLERS;
    }

    public static void cannon(String id, double range, double maxSpeed, double stress) {
        CannonTier tier = new CannonTier(range, maxSpeed, stress);
        DeferredBlock<LaunchCannonBlock> block = block(id, p -> new LaunchCannonBlock(p, tier), machine());
        CANNONS.add(block);
        STRESS.put(block, stress);
    }

    /** `speeds`: {sideways, up} for each of the three strengths. */
    public static void pad(String id, double[][] speeds) {
        block(id, p -> new AngledLaunchPadBlock(p, speeds), machine());
    }

    private static BlockBehaviour.Properties machine() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(3, 6).sound(SoundType.METAL)
            .requiresCorrectToolForDrops().noOcclusion();
    }

    private static <B extends Block> DeferredBlock<B> block(String id, Function<BlockBehaviour.Properties, B> factory,
            BlockBehaviour.Properties properties) {
        DeferredBlock<B> block = BLOCKS.registerBlock(id, factory, properties);
        ITEM_LIST.add(ITEMS.registerSimpleBlockItem(block));
        return block;
    }

    // ---- Seats and carriers -------------------------------------------------------------------------------------

    public static void seat(String id, float speed, int riders) {
        SeatTier tier = new SeatTier(id, speed, riders);
        item(id, p -> new RiderSeatItem(p, tier), new Item.Properties().stacksTo(16));
    }

    public static void carrier(String id, float maxSpeed, int seats, boolean steelOnly, boolean cargo) {
        CarrierTier tier = new CarrierTier(id, maxSpeed, seats, steelOnly, cargo);
        item(id, p -> new CarrierItem(p, tier), new Item.Properties().stacksTo(16));
    }

    // ---- Flight and wear gear -----------------------------------------------------------------------------------

    public static void glider(String id, int durability, double drag, double maxSpeed, String repair) {
        GliderItem.Tier tier = new GliderItem.Tier(id, durability, drag, maxSpeed);
        ResourceLocation material = ResourceLocation.parse(repair);
        item(id, p -> new GliderItem(p, tier, () -> Ingredient.of(BuiltInRegistries.ITEM.get(material))),
            new Item.Properties());
    }

    public static void jetpack(String id, int capacity, double lift, double maxClimb, double push, double maxSpeed,
            boolean hovers, int defence) {
        JetpackItem.Tier tier = new JetpackItem.Tier(id, capacity, lift, maxClimb, push, maxSpeed, hovers);
        var material = Flight.material(id, defence);
        TANKS.add(item(id, p -> new JetpackItem(material, tier, p), new Item.Properties().stacksTo(1)));
    }

    public static void skates(String id, int durability, double road, double ground, double step) {
        SkatesItem.Tier tier = new SkatesItem.Tier(road, ground, step);
        item(id, p -> new SkatesItem(tier, p), new Item.Properties().durability(durability));
    }

    /** `surfaces`: a block tag, or "" for any wall. */
    public static void climbingBoots(String id, int durability, double speed, String surfaces) {
        TagKey<Block> tag = surfaces.isEmpty() ? null : TagKey.create(Registries.BLOCK, ResourceLocation.parse(surfaces));
        item(id, p -> new ClimbingBootsItem(speed, tag, p), new Item.Properties().durability(durability));
    }

    private static <I extends Item> DeferredItem<I> item(String id, Function<Item.Properties, I> factory,
            Item.Properties properties) {
        DeferredItem<I> item = ITEMS.registerItem(id, factory, properties);
        ITEM_LIST.add(item);
        return item;
    }

    // ---- Wiring -------------------------------------------------------------------------------------------------

    static void init(IEventBus modEventBus) {
        GeneratedTravel.init();
        modEventBus.addListener(TravelKit::addEntityBlocks);
        modEventBus.addListener(TravelKit::registerCapabilities);
    }

    private static void addEntityBlocks(BlockEntityTypeAddBlocksEvent event) {
        add(event, Walks.WALKWAY_BE.get(), WALKWAYS);
        add(event, Walks.ESCALATOR_BE.get(), ESCALATORS);
        add(event, Launchers.CANNON_BE.get(), CANNONS);
    }

    private static void add(BlockEntityTypeAddBlocksEvent event, BlockEntityType<?> type,
            List<? extends DeferredBlock<?>> blocks) {
        if (!blocks.isEmpty())
            event.modify(type, blocks.stream().map(DeferredBlock::get).toArray(Block[]::new));
    }

    private static void registerCapabilities(RegisterCapabilitiesEvent event) {
        for (var tank : TANKS)
            event.registerItem(Capabilities.FluidHandler.ITEM,
                (stack, ctx) -> new FlightTank.Handler(stack, ((FlightTank.Holder) stack.getItem()).capacity()),
                tank.get());
    }

    static void commonSetup() {
        STRESS.forEach((block, impact) -> BlockStressValues.IMPACTS.register(block.get(), () -> impact));
    }

    static List<DeferredItem<? extends Item>> tabItems() {
        return ITEM_LIST;
    }
}
