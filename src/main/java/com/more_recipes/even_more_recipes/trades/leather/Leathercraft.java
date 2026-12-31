package com.more_recipes.even_more_recipes.trades.leather;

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
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CarpetBlock;
import net.minecraft.world.level.block.FireBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Chat 2 of the Trades update (Workshop Machines): leather and woodcraft. Six Andesite-tier Workshop-base benches: the Saddler's
 * Bench (Leather Horse Armor, Name Tag, Saddle Rack), the Hide Scraper (Scraped Hide + Fat Scrap, feeding the Tanning Vat and the
 * Rendering Vat through recipes of those machines), the Basket Weaver's Bench (Wicker Strips and wicker goods), the Brush Maker
 * (Bristle Tufts, Brush, Broom, Bristle Mat), the Wheelwright's Bench (Wooden and Shod Wheels, Cart Wheel, Wheelbarrow) and the
 * Lampwright's Bench (Lantern, Soul Lantern, Paper Lantern, Candle Lantern), plus nine decor blocks. The numbers are constants of
 * {@code tools/trades/gen_trades_leather.py} (lang, JEI and the guide quote them): change both. See {@code guide/systems/trades.md}.
 */
public final class Leathercraft {

    public static final WorkshopRecipeType SADDLERY = WorkshopRecipeType.create("saddlery", Saddlery::new);
    public static final WorkshopRecipeType FLESHING = WorkshopRecipeType.create("fleshing", Fleshing::new);
    public static final WorkshopRecipeType BASKET_WEAVING = WorkshopRecipeType.create("basket_weaving", BasketWeaving::new);
    public static final WorkshopRecipeType BRUSH_MAKING = WorkshopRecipeType.create("brush_making", BrushMaking::new);
    public static final WorkshopRecipeType WHEELWRIGHTING = WorkshopRecipeType.create("wheelwrighting", Wheelwrighting::new);
    public static final WorkshopRecipeType LAMPWRIGHTING = WorkshopRecipeType.create("lampwrighting", Lampwrighting::new);

    // ---- Recipe classes and block entities (one tiny class each) ----------------------------------------------------------
    public static final class Saddlery extends TradeRecipe {
        public Saddlery(ProcessingRecipeParams params) { super(SADDLERY, params, 9, 0); }
    }

    public static final class Fleshing extends TradeRecipe {
        public Fleshing(ProcessingRecipeParams params) { super(FLESHING, params, 1, 0); }
    }

    public static final class BasketWeaving extends TradeRecipe {
        public BasketWeaving(ProcessingRecipeParams params) { super(BASKET_WEAVING, params, 9, 0); }
    }

    public static final class BrushMaking extends TradeRecipe {
        public BrushMaking(ProcessingRecipeParams params) { super(BRUSH_MAKING, params, 9, 0); }
    }

    public static final class Wheelwrighting extends TradeRecipe {
        public Wheelwrighting(ProcessingRecipeParams params) { super(WHEELWRIGHTING, params, 9, 0); }
    }

    public static final class Lampwrighting extends TradeRecipe {
        public Lampwrighting(ProcessingRecipeParams params) { super(LAMPWRIGHTING, params, 9, 0); }
    }

    /** Stress per RPM of every bench (the Hide Scraper's blades are heavier). */
    public static final double STRESS = 4, SCRAPER_STRESS = 6;
    public static final MachineLayout SCRAPER_LAYOUT = MachineLayout.items(1, 9);
    public static final MachineLayout BENCH_LAYOUT = MachineLayout.items(3, 9);

    public static final class SaddleryBE extends TradeBlockEntity {
        public SaddleryBE(BlockEntityType<?> type, BlockPos pos, BlockState state) { super(type, pos, state, BENCH_LAYOUT); }
        @Override protected IRecipeTypeInfo recipeTypeInfo() { return SADDLERY; }
    }

    public static final class FleshingBE extends TradeBlockEntity {
        public FleshingBE(BlockEntityType<?> type, BlockPos pos, BlockState state) { super(type, pos, state, SCRAPER_LAYOUT); }
        @Override protected IRecipeTypeInfo recipeTypeInfo() { return FLESHING; }
    }

    public static final class BasketWeavingBE extends TradeBlockEntity {
        public BasketWeavingBE(BlockEntityType<?> type, BlockPos pos, BlockState state) { super(type, pos, state, BENCH_LAYOUT); }
        @Override protected IRecipeTypeInfo recipeTypeInfo() { return BASKET_WEAVING; }
    }

    public static final class BrushMakingBE extends TradeBlockEntity {
        public BrushMakingBE(BlockEntityType<?> type, BlockPos pos, BlockState state) { super(type, pos, state, BENCH_LAYOUT); }
        @Override protected IRecipeTypeInfo recipeTypeInfo() { return BRUSH_MAKING; }
    }

    public static final class WheelwrightingBE extends TradeBlockEntity {
        public WheelwrightingBE(BlockEntityType<?> type, BlockPos pos, BlockState state) { super(type, pos, state, BENCH_LAYOUT); }
        @Override protected IRecipeTypeInfo recipeTypeInfo() { return WHEELWRIGHTING; }
    }

    public static final class LampwrightingBE extends TradeBlockEntity {
        public LampwrightingBE(BlockEntityType<?> type, BlockPos pos, BlockState state) { super(type, pos, state, BENCH_LAYOUT); }
        @Override protected IRecipeTypeInfo recipeTypeInfo() { return LAMPWRIGHTING; }
    }

    // ---- Machines ----------------------------------------------------------------------------------------------------------
    public static final Machine<TradeBlock, SaddleryBE> SADDLERS_BENCH = WorkshopMachines.register("saddlers_bench",
        p -> new TradeBlock(p, () -> Leathercraft.SADDLERS_BENCH.type().get()), SaddleryBE::new, WorkshopMachines.properties(MapColor.COLOR_BROWN));
    public static final Machine<TradeBlock, FleshingBE> HIDE_SCRAPER = WorkshopMachines.register("hide_scraper",
        p -> new TradeBlock(p, () -> Leathercraft.HIDE_SCRAPER.type().get()), FleshingBE::new, WorkshopMachines.properties(MapColor.WOOD));
    public static final Machine<TradeBlock, BasketWeavingBE> BASKET_WEAVERS_BENCH = WorkshopMachines.register("basket_weavers_bench",
        p -> new TradeBlock(p, () -> Leathercraft.BASKET_WEAVERS_BENCH.type().get()), BasketWeavingBE::new, WorkshopMachines.properties(MapColor.SAND));
    public static final Machine<TradeBlock, BrushMakingBE> BRUSH_MAKER = WorkshopMachines.register("brush_maker",
        p -> new TradeBlock(p, () -> Leathercraft.BRUSH_MAKER.type().get()), BrushMakingBE::new, WorkshopMachines.properties(MapColor.WOOD));
    public static final Machine<TradeBlock, WheelwrightingBE> WHEELWRIGHTS_BENCH = WorkshopMachines.register("wheelwrights_bench",
        p -> new TradeBlock(p, () -> Leathercraft.WHEELWRIGHTS_BENCH.type().get()), WheelwrightingBE::new, WorkshopMachines.properties(MapColor.WOOD));
    public static final Machine<TradeBlock, LampwrightingBE> LAMPWRIGHTS_BENCH = WorkshopMachines.register("lampwrights_bench",
        p -> new TradeBlock(p, () -> Leathercraft.LAMPWRIGHTS_BENCH.type().get()), LampwrightingBE::new, WorkshopMachines.properties(MapColor.COLOR_ORANGE));

    // ---- Items -------------------------------------------------------------------------------------------------------------
    public static final DeferredItem<Item> WICKER_STRIP = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("wicker_strip");
    public static final DeferredItem<Item> BRISTLE_TUFT = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("bristle_tuft");
    public static final DeferredItem<Item> SCRAPED_HIDE = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("scraped_hide");
    public static final DeferredItem<Item> FAT_SCRAP = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("fat_scrap");
    public static final DeferredItem<Item> WOODEN_WHEEL = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("wooden_wheel");
    public static final DeferredItem<Item> SHOD_WHEEL = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("shod_wheel");

    // ---- Decor -------------------------------------------------------------------------------------------------------------
    private static final List<DeferredItem<BlockItem>> BLOCK_ITEMS = new ArrayList<>();
    private static final VoxelShape BASKET = Block.box(2, 0, 2, 14, 12, 14);
    private static final VoxelShape BROOM = Block.box(5, 0, 5, 11, 16, 11);
    private static final VoxelShape CART_WHEEL_SHAPE = Block.box(0.5, 0, 0.5, 15.5, 3.5, 15.5);
    private static final VoxelShape SADDLE_RACK_SHAPE = Block.box(1, 0, 4.5, 15, 16, 11.5);
    private static final VoxelShape HIDE_RACK_SHAPE = Block.box(1, 0, 7, 15, 16, 9);
    private static final VoxelShape PAPER_LANTERN_SHAPE = Block.box(4, 0, 4, 12, 14, 12);
    private static final VoxelShape CANDLE_LANTERN_SHAPE = Block.box(5, 0, 5, 11, 11, 11);

    public static final DeferredBlock<Block> WICKER_WEAVE = block("wicker_weave", Block::new,
        BlockBehaviour.Properties.of().mapColor(MapColor.SAND).strength(0.6f).sound(SoundType.GRASS));
    public static final DeferredBlock<ShapedBlock> WICKER_BASKET = block("wicker_basket", p -> new ShapedBlock(p, BASKET),
        BlockBehaviour.Properties.of().mapColor(MapColor.SAND).strength(0.5f).sound(SoundType.GRASS).noOcclusion());
    public static final DeferredBlock<CarpetBlock> BRISTLE_MAT = block("bristle_mat", CarpetBlock::new,
        BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BROWN).strength(0.2f).sound(SoundType.GRASS).pushReaction(PushReaction.DESTROY));
    public static final DeferredBlock<ShapedBlock> BROOM_BLOCK = block("broom", p -> new ShapedBlock(p, BROOM),
        BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(0.4f).sound(SoundType.WOOD).noOcclusion());
    public static final DeferredBlock<ShapedBlock> CART_WHEEL = block("cart_wheel", p -> new ShapedBlock(p, CART_WHEEL_SHAPE),
        BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(1.0f).sound(SoundType.WOOD).noOcclusion());
    public static final DeferredBlock<ShapedBlock> SADDLE_RACK = block("saddle_rack", p -> new ShapedBlock(p, SADDLE_RACK_SHAPE),
        BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(1.0f).sound(SoundType.WOOD).noOcclusion());
    public static final DeferredBlock<ShapedBlock> HIDE_RACK = block("hide_rack", p -> new ShapedBlock(p, HIDE_RACK_SHAPE),
        BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(1.0f).sound(SoundType.WOOD).noOcclusion());
    public static final DeferredBlock<ShapedBlock> PAPER_LANTERN = block("paper_lantern", p -> new ShapedBlock(p, PAPER_LANTERN_SHAPE),
        BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_YELLOW).strength(0.3f).sound(SoundType.WOOL).noOcclusion().lightLevel(s -> 14));
    public static final DeferredBlock<ShapedBlock> CANDLE_LANTERN = block("candle_lantern", p -> new ShapedBlock(p, CANDLE_LANTERN_SHAPE),
        BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(1.0f).sound(SoundType.LANTERN).noOcclusion().lightLevel(s -> 12));

    static {
        WorkshopMachines.armPoint("saddlers_bench", SADDLERS_BENCH.block());
        WorkshopMachines.armPoint("hide_scraper", HIDE_SCRAPER.block());
        WorkshopMachines.armPoint("basket_weavers_bench", BASKET_WEAVERS_BENCH.block());
        WorkshopMachines.armPoint("brush_maker", BRUSH_MAKER.block());
        WorkshopMachines.armPoint("wheelwrights_bench", WHEELWRIGHTS_BENCH.block());
        WorkshopMachines.armPoint("lampwrights_bench", LAMPWRIGHTS_BENCH.block());
    }

    private Leathercraft() {}

    private static <T extends Block> DeferredBlock<T> block(String id, Function<BlockBehaviour.Properties, T> factory,
                                                            BlockBehaviour.Properties properties) {
        DeferredBlock<T> block = CreateEvenMoreRecipes.BLOCKS.registerBlock(id, factory, properties);
        BLOCK_ITEMS.add(CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(block));
        return block;
    }

    /** The six benches, in the order of the guide. */
    public static List<Machine<TradeBlock, ? extends TradeBlockEntity>> machines() {
        return List.of(SADDLERS_BENCH, HIDE_SCRAPER, BASKET_WEAVERS_BENCH, BRUSH_MAKER, WHEELWRIGHTS_BENCH, LAMPWRIGHTS_BENCH);
    }

    /** Called from {@code Trades.init()}: loading the class registers everything above. */
    public static void init() {}

    /** In {@code commonSetup}'s {@code enqueueWork}: stress, Display Sources, burning decor. */
    public static void commonSetup() {
        for (Machine<TradeBlock, ? extends TradeBlockEntity> m : machines()) {
            WorkshopMachines.stress(m.block(), m == HIDE_SCRAPER ? SCRAPER_STRESS : STRESS, false);
            DisplaySource.BY_BLOCK.add(m.block().get(), Workshop.MACHINE_DISPLAY_SOURCE.get());
        }
        FireBlock fire = (FireBlock) Blocks.FIRE;
        for (Block b : List.of(WICKER_WEAVE.get(), WICKER_BASKET.get(), BRISTLE_MAT.get(), BROOM_BLOCK.get(), PAPER_LANTERN.get()))
            fire.setFlammable(b, 60, 60);
        for (Block b : List.of(CART_WHEEL.get(), SADDLE_RACK.get(), HIDE_RACK.get()))
            fire.setFlammable(b, 5, 20);
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        for (Machine<TradeBlock, ? extends TradeBlockEntity> m : machines())
            WorkshopMachineBlockEntity.registerCapabilities(event, m.type().get());
    }

    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        for (Machine<TradeBlock, ? extends TradeBlockEntity> m : machines())
            items.add(m.stack());
        for (DeferredItem<? extends Item> item : List.of(WICKER_STRIP, BRISTLE_TUFT, SCRAPED_HIDE, FAT_SCRAP, WOODEN_WHEEL, SHOD_WHEEL))
            items.add(item.toStack());
        for (DeferredItem<BlockItem> item : BLOCK_ITEMS)
            items.add(item.toStack());
        return items;
    }
}
