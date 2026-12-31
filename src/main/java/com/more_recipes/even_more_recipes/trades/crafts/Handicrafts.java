package com.more_recipes.even_more_recipes.trades.crafts;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.frontier2.textile.ShapedBlock;
import com.more_recipes.even_more_recipes.trades.TradeBlock;
import com.more_recipes.even_more_recipes.trades.TradeBlockEntity;
import com.more_recipes.even_more_recipes.trades.TradeRecipe;
import com.more_recipes.even_more_recipes.workshop.Workshop;
import com.more_recipes.even_more_recipes.workshop.machine.MachineLayout;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.Machine;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopRecipeType;
import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.content.processing.recipe.ProcessingRecipeParams;
import com.simibubi.create.foundation.recipe.IRecipeTypeInfo;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Chat 6 of the Trades update (Workshop Machines): crafts. Five Andesite-tier benches (Candle Dipper, Wax Press, Tincture Press,
 * Toolwright's Bench, Scribe's Desk) and the Brass Watchmaker's Bench, plus eleven items (Beeswax, Herbal Tincture, Parchment,
 * Quill, Ink Pot, Scroll, Watch Movement, Pocket Watch, Scythe, Billhook, Pitchfork), the Clockwork Timer and three decor blocks.
 * The numbers are constants of {@code tools/trades/gen_trades_crafts.py} (lang, JEI and the guide quote them): change both.
 * See {@code guide/systems/trades.md}.
 */
public final class Handicrafts {

    public static final WorkshopRecipeType CANDLE_DIPPING = WorkshopRecipeType.create("candle_dipping", CandleDipping::new);
    public static final WorkshopRecipeType WAX_PRESSING = WorkshopRecipeType.create("wax_pressing", WaxPressing::new);
    public static final WorkshopRecipeType TINCTURE_PRESSING = WorkshopRecipeType.create("tincture_pressing", TincturePressing::new);
    public static final WorkshopRecipeType TOOLWRIGHTING = WorkshopRecipeType.create("toolwrighting", Toolwrighting::new);
    public static final WorkshopRecipeType SCRIBING = WorkshopRecipeType.create("scribing", Scribing::new);
    public static final WorkshopRecipeType WATCHMAKING = WorkshopRecipeType.create("watchmaking", Watchmaking::new);

    public static final class CandleDipping extends TradeRecipe {
        public CandleDipping(ProcessingRecipeParams params) { super(CANDLE_DIPPING, params, 9, 0); }
    }

    public static final class WaxPressing extends TradeRecipe {
        public WaxPressing(ProcessingRecipeParams params) { super(WAX_PRESSING, params, 9, 0); }
    }

    public static final class TincturePressing extends TradeRecipe {
        public TincturePressing(ProcessingRecipeParams params) { super(TINCTURE_PRESSING, params, 9, 1); }
    }

    public static final class Toolwrighting extends TradeRecipe {
        public Toolwrighting(ProcessingRecipeParams params) { super(TOOLWRIGHTING, params, 9, 0); }
    }

    public static final class Scribing extends TradeRecipe {
        public Scribing(ProcessingRecipeParams params) { super(SCRIBING, params, 9, 0); }
    }

    public static final class Watchmaking extends TradeRecipe {
        public Watchmaking(ProcessingRecipeParams params) { super(WATCHMAKING, params, 9, 0); }
    }

    /** Stress per RPM of the benches (the Watchmaker's Bench is lightest, the Wax Press and Toolwright's Bench heavy) and the timer. */
    public static final double STRESS = 4, HEAVY_STRESS = 6, WATCH_STRESS = 2, TIMER_STRESS = 1;
    public static final MachineLayout BENCH_LAYOUT = MachineLayout.items(3, 9);
    public static final MachineLayout WET_LAYOUT = MachineLayout.items(3, 9).withInputTank(2000);

    public static final class CandleDippingBE extends TradeBlockEntity {
        public CandleDippingBE(BlockEntityType<?> type, BlockPos pos, BlockState state) { super(type, pos, state, BENCH_LAYOUT); }
        @Override protected IRecipeTypeInfo recipeTypeInfo() { return CANDLE_DIPPING; }
    }

    public static final class WaxPressingBE extends TradeBlockEntity {
        public WaxPressingBE(BlockEntityType<?> type, BlockPos pos, BlockState state) { super(type, pos, state, BENCH_LAYOUT); }
        @Override protected IRecipeTypeInfo recipeTypeInfo() { return WAX_PRESSING; }
    }

    public static final class TincturePressingBE extends TradeBlockEntity {
        public TincturePressingBE(BlockEntityType<?> type, BlockPos pos, BlockState state) { super(type, pos, state, WET_LAYOUT); }
        @Override protected IRecipeTypeInfo recipeTypeInfo() { return TINCTURE_PRESSING; }
    }

    public static final class ToolwrightingBE extends TradeBlockEntity {
        public ToolwrightingBE(BlockEntityType<?> type, BlockPos pos, BlockState state) { super(type, pos, state, BENCH_LAYOUT); }
        @Override protected IRecipeTypeInfo recipeTypeInfo() { return TOOLWRIGHTING; }
    }

    public static final class ScribingBE extends TradeBlockEntity {
        public ScribingBE(BlockEntityType<?> type, BlockPos pos, BlockState state) { super(type, pos, state, BENCH_LAYOUT); }
        @Override protected IRecipeTypeInfo recipeTypeInfo() { return SCRIBING; }
    }

    public static final class WatchmakingBE extends TradeBlockEntity {
        public WatchmakingBE(BlockEntityType<?> type, BlockPos pos, BlockState state) { super(type, pos, state, BENCH_LAYOUT); }
        @Override protected IRecipeTypeInfo recipeTypeInfo() { return WATCHMAKING; }
    }

    // ---- Machines ----------------------------------------------------------------------------------------------------------
    public static final Machine<TradeBlock, CandleDippingBE> CANDLE_DIPPER = WorkshopMachines.register("candle_dipper",
        p -> new TradeBlock(p, () -> Handicrafts.CANDLE_DIPPER.type().get()), CandleDippingBE::new, WorkshopMachines.properties(MapColor.TERRACOTTA_YELLOW));
    public static final Machine<TradeBlock, WaxPressingBE> WAX_PRESS = WorkshopMachines.register("wax_press",
        p -> new TradeBlock(p, () -> Handicrafts.WAX_PRESS.type().get()), WaxPressingBE::new, WorkshopMachines.properties(MapColor.COLOR_YELLOW));
    public static final Machine<TradeBlock, TincturePressingBE> TINCTURE_PRESS = WorkshopMachines.register("tincture_press",
        p -> new TradeBlock(p, () -> Handicrafts.TINCTURE_PRESS.type().get()), TincturePressingBE::new, WorkshopMachines.properties(MapColor.COLOR_GREEN));
    public static final Machine<TradeBlock, ToolwrightingBE> TOOLWRIGHTS_BENCH = WorkshopMachines.register("toolwrights_bench",
        p -> new TradeBlock(p, () -> Handicrafts.TOOLWRIGHTS_BENCH.type().get()), ToolwrightingBE::new, WorkshopMachines.properties(MapColor.METAL));
    public static final Machine<TradeBlock, ScribingBE> SCRIBES_DESK = WorkshopMachines.register("scribes_desk",
        p -> new TradeBlock(p, () -> Handicrafts.SCRIBES_DESK.type().get()), ScribingBE::new, WorkshopMachines.properties(MapColor.WOOD));
    public static final Machine<TradeBlock, WatchmakingBE> WATCHMAKERS_BENCH = WorkshopMachines.register("watchmakers_bench",
        p -> new TradeBlock(p, () -> Handicrafts.WATCHMAKERS_BENCH.type().get()), WatchmakingBE::new, WorkshopMachines.properties(MapColor.GOLD));

    // ---- Items -------------------------------------------------------------------------------------------------------------
    private static DeferredItem<Item> simple(String id) { return CreateEvenMoreRecipes.ITEMS.registerSimpleItem(id); }

    public static final DeferredItem<Item> BEESWAX = simple("beeswax");
    public static final DeferredItem<Item> HERBAL_TINCTURE = simple("herbal_tincture");
    public static final DeferredItem<Item> PARCHMENT = simple("parchment");
    public static final DeferredItem<Item> QUILL = simple("quill");
    public static final DeferredItem<Item> INK_POT = simple("ink_pot");
    public static final DeferredItem<Item> SCROLL = simple("scroll");
    public static final DeferredItem<Item> WATCH_MOVEMENT = simple("watch_movement");
    public static final DeferredItem<PocketWatchItem> POCKET_WATCH = CreateEvenMoreRecipes.ITEMS.registerItem("pocket_watch",
        PocketWatchItem::new, new Item.Properties().stacksTo(1));
    public static final DeferredItem<ScytheItem> SCYTHE = CreateEvenMoreRecipes.ITEMS.registerItem("scythe", ScytheItem::new, new Item.Properties());
    public static final DeferredItem<BillhookItem> BILLHOOK = CreateEvenMoreRecipes.ITEMS.registerItem("billhook", BillhookItem::new, new Item.Properties());
    public static final DeferredItem<PitchforkItem> PITCHFORK = CreateEvenMoreRecipes.ITEMS.registerItem("pitchfork", PitchforkItem::new, new Item.Properties());

    // ---- Blocks ------------------------------------------------------------------------------------------------------------
    private static final List<DeferredItem<BlockItem>> BLOCK_ITEMS = new ArrayList<>();
    private static final VoxelShape HANGING_SCROLL = Block.box(2, 1, 14, 14, 15, 16);
    private static final VoxelShape TOOL_RACK = Block.box(0, 4, 12, 16, 14, 16);

    public static final DeferredBlock<ClockworkTimerBlock> CLOCKWORK_TIMER = block("clockwork_timer", ClockworkTimerBlock::new,
        BlockBehaviour.Properties.of().mapColor(MapColor.GOLD).strength(2.0f).sound(SoundType.METAL).noOcclusion());
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ClockworkTimerBlockEntity>> CLOCKWORK_TIMER_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("clockwork_timer", () -> BlockEntityType.Builder.of(
            (pos, state) -> new ClockworkTimerBlockEntity(Handicrafts.CLOCKWORK_TIMER_BE.get(), pos, state), CLOCKWORK_TIMER.get()).build(null));
    public static final DeferredBlock<Block> BEESWAX_BLOCK = block("beeswax_block", Block::new,
        BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_YELLOW).strength(0.6f).sound(SoundType.HONEY_BLOCK));
    public static final DeferredBlock<ShapedBlock> HANGING_SCROLL_BLOCK = block("hanging_scroll", p -> new ShapedBlock(p, HANGING_SCROLL),
        BlockBehaviour.Properties.of().mapColor(MapColor.SAND).strength(0.3f).sound(SoundType.WOOL).noOcclusion().ignitedByLava());
    public static final DeferredBlock<ShapedBlock> TOOL_RACK_BLOCK = block("tool_rack", p -> new ShapedBlock(p, TOOL_RACK),
        BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(1.0f).sound(SoundType.WOOD).noOcclusion().ignitedByLava());

    static {
        WorkshopMachines.armPoint("candle_dipper", CANDLE_DIPPER.block());
        WorkshopMachines.armPoint("wax_press", WAX_PRESS.block());
        WorkshopMachines.armPoint("tincture_press", TINCTURE_PRESS.block());
        WorkshopMachines.armPoint("toolwrights_bench", TOOLWRIGHTS_BENCH.block());
        WorkshopMachines.armPoint("scribes_desk", SCRIBES_DESK.block());
        WorkshopMachines.armPoint("watchmakers_bench", WATCHMAKERS_BENCH.block());
    }

    private Handicrafts() {}

    private static <T extends Block> DeferredBlock<T> block(String id, Function<BlockBehaviour.Properties, T> factory,
                                                            BlockBehaviour.Properties properties) {
        DeferredBlock<T> block = CreateEvenMoreRecipes.BLOCKS.registerBlock(id, factory, properties);
        BLOCK_ITEMS.add(CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(block));
        return block;
    }

    /** The six benches, in the order of the guide. */
    public static List<Machine<TradeBlock, ? extends TradeBlockEntity>> machines() {
        return List.of(CANDLE_DIPPER, WAX_PRESS, TINCTURE_PRESS, TOOLWRIGHTS_BENCH, SCRIBES_DESK, WATCHMAKERS_BENCH);
    }

    /** Called from {@code Trades.init()}: loading the class registers everything above. */
    public static void init() {}

    /** In {@code commonSetup}'s {@code enqueueWork}: stress values and Display Sources. */
    public static void commonSetup() {
        for (Machine<TradeBlock, ? extends TradeBlockEntity> m : machines()) {
            WorkshopMachines.stress(m.block(), m == WATCHMAKERS_BENCH ? WATCH_STRESS : m == WAX_PRESS || m == TOOLWRIGHTS_BENCH ? HEAVY_STRESS : STRESS, false);
            DisplaySource.BY_BLOCK.add(m.block().get(), Workshop.MACHINE_DISPLAY_SOURCE.get());
        }
        WorkshopMachines.stress(CLOCKWORK_TIMER, TIMER_STRESS, false);
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        for (Machine<TradeBlock, ? extends TradeBlockEntity> m : machines())
            WorkshopMachineBlockEntity.registerCapabilities(event, m.type().get());
    }

    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        for (Machine<TradeBlock, ? extends TradeBlockEntity> m : machines())
            items.add(m.stack());
        for (DeferredItem<? extends Item> item : List.of(BEESWAX, HERBAL_TINCTURE, PARCHMENT, QUILL, INK_POT, SCROLL, WATCH_MOVEMENT,
                POCKET_WATCH, SCYTHE, BILLHOOK, PITCHFORK))
            items.add(item.toStack());
        for (DeferredItem<BlockItem> item : BLOCK_ITEMS)
            items.add(item.toStack());
        return items;
    }
}
