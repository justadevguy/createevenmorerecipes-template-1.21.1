package com.more_recipes.even_more_recipes.trades.clay;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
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
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Chat 3 of the Trades update (Workshop Machines): clay and stone. Six Andesite-tier Workshop-base benches: the Potter's Wheel
 * (unfired Pot / Urn / Jug), the Glaze Mill (Clay Slip, Glass Frit, Celadon / Cobalt / Ash Glaze; 2000 mB water tank), the Brick
 * Press (green bricks and roof tiles), the Cob Mixer (Cob Lump, Cob, Wattle and Daub; water tank), the Mosaic Tile Cutter (tesserae
 * and four mosaics) and the Stone Carver (Stone Column, Carved Relief, Gargoyle, Stone Baluster from Ashlar), plus the Pottery Kiln
 * sinks (recipes of the kiln, generator-owned) and 25 decor blocks. The numbers are constants of
 * {@code tools/trades/gen_trades_clay.py} (lang, JEI and the guide quote them): change both. See {@code guide/systems/trades.md}.
 */
public final class Claycraft {

    public static final WorkshopRecipeType POTTING = WorkshopRecipeType.create("potting", Potting::new);
    public static final WorkshopRecipeType GLAZE_MILLING = WorkshopRecipeType.create("glaze_milling", GlazeMilling::new);
    public static final WorkshopRecipeType BRICK_PRESSING = WorkshopRecipeType.create("brick_pressing", BrickPressing::new);
    public static final WorkshopRecipeType COB_MIXING = WorkshopRecipeType.create("cob_mixing", CobMixing::new);
    public static final WorkshopRecipeType MOSAIC_CUTTING = WorkshopRecipeType.create("mosaic_cutting", MosaicCutting::new);
    public static final WorkshopRecipeType STONE_CARVING = WorkshopRecipeType.create("stone_carving", StoneCarving::new);

    // ---- Recipe classes and block entities (one tiny class each) ----------------------------------------------------------
    public static final class Potting extends TradeRecipe {
        public Potting(ProcessingRecipeParams params) { super(POTTING, params, 9, 0); }
    }

    public static final class GlazeMilling extends TradeRecipe {
        public GlazeMilling(ProcessingRecipeParams params) { super(GLAZE_MILLING, params, 9, 1); }
    }

    public static final class BrickPressing extends TradeRecipe {
        public BrickPressing(ProcessingRecipeParams params) { super(BRICK_PRESSING, params, 9, 0); }
    }

    public static final class CobMixing extends TradeRecipe {
        public CobMixing(ProcessingRecipeParams params) { super(COB_MIXING, params, 9, 1); }
    }

    public static final class MosaicCutting extends TradeRecipe {
        public MosaicCutting(ProcessingRecipeParams params) { super(MOSAIC_CUTTING, params, 9, 0); }
    }

    public static final class StoneCarving extends TradeRecipe {
        public StoneCarving(ProcessingRecipeParams params) { super(STONE_CARVING, params, 9, 0); }
    }

    /** Stress per RPM of every bench (the Brick Press and the Stone Carver are heavier). */
    public static final double STRESS = 4, HEAVY_STRESS = 6;
    public static final MachineLayout BENCH_LAYOUT = MachineLayout.items(3, 9);
    public static final MachineLayout WET_LAYOUT = MachineLayout.items(3, 9).withInputTank(2000);

    public static final class PottingBE extends TradeBlockEntity {
        public PottingBE(BlockEntityType<?> type, BlockPos pos, BlockState state) { super(type, pos, state, BENCH_LAYOUT); }
        @Override protected IRecipeTypeInfo recipeTypeInfo() { return POTTING; }
    }

    public static final class GlazeMillingBE extends TradeBlockEntity {
        public GlazeMillingBE(BlockEntityType<?> type, BlockPos pos, BlockState state) { super(type, pos, state, WET_LAYOUT); }
        @Override protected IRecipeTypeInfo recipeTypeInfo() { return GLAZE_MILLING; }
    }

    public static final class BrickPressingBE extends TradeBlockEntity {
        public BrickPressingBE(BlockEntityType<?> type, BlockPos pos, BlockState state) { super(type, pos, state, BENCH_LAYOUT); }
        @Override protected IRecipeTypeInfo recipeTypeInfo() { return BRICK_PRESSING; }
    }

    public static final class CobMixingBE extends TradeBlockEntity {
        public CobMixingBE(BlockEntityType<?> type, BlockPos pos, BlockState state) { super(type, pos, state, WET_LAYOUT); }
        @Override protected IRecipeTypeInfo recipeTypeInfo() { return COB_MIXING; }
    }

    public static final class MosaicCuttingBE extends TradeBlockEntity {
        public MosaicCuttingBE(BlockEntityType<?> type, BlockPos pos, BlockState state) { super(type, pos, state, BENCH_LAYOUT); }
        @Override protected IRecipeTypeInfo recipeTypeInfo() { return MOSAIC_CUTTING; }
    }

    public static final class StoneCarvingBE extends TradeBlockEntity {
        public StoneCarvingBE(BlockEntityType<?> type, BlockPos pos, BlockState state) { super(type, pos, state, BENCH_LAYOUT); }
        @Override protected IRecipeTypeInfo recipeTypeInfo() { return STONE_CARVING; }
    }

    // ---- Machines ----------------------------------------------------------------------------------------------------------
    public static final Machine<TradeBlock, PottingBE> POTTERS_WHEEL = WorkshopMachines.register("potters_wheel",
        p -> new TradeBlock(p, () -> Claycraft.POTTERS_WHEEL.type().get()), PottingBE::new, WorkshopMachines.properties(MapColor.TERRACOTTA_ORANGE));
    public static final Machine<TradeBlock, GlazeMillingBE> GLAZE_MILL = WorkshopMachines.register("glaze_mill",
        p -> new TradeBlock(p, () -> Claycraft.GLAZE_MILL.type().get()), GlazeMillingBE::new, WorkshopMachines.properties(MapColor.COLOR_LIGHT_GRAY));
    public static final Machine<TradeBlock, BrickPressingBE> BRICK_PRESS = WorkshopMachines.register("brick_press",
        p -> new TradeBlock(p, () -> Claycraft.BRICK_PRESS.type().get()), BrickPressingBE::new, WorkshopMachines.properties(MapColor.COLOR_RED));
    public static final Machine<TradeBlock, CobMixingBE> COB_MIXER = WorkshopMachines.register("cob_mixer",
        p -> new TradeBlock(p, () -> Claycraft.COB_MIXER.type().get()), CobMixingBE::new, WorkshopMachines.properties(MapColor.DIRT));
    public static final Machine<TradeBlock, MosaicCuttingBE> MOSAIC_TILE_CUTTER = WorkshopMachines.register("mosaic_tile_cutter",
        p -> new TradeBlock(p, () -> Claycraft.MOSAIC_TILE_CUTTER.type().get()), MosaicCuttingBE::new, WorkshopMachines.properties(MapColor.TERRACOTTA_WHITE));
    public static final Machine<TradeBlock, StoneCarvingBE> STONE_CARVER = WorkshopMachines.register("stone_carver",
        p -> new TradeBlock(p, () -> Claycraft.STONE_CARVER.type().get()), StoneCarvingBE::new, WorkshopMachines.properties(MapColor.STONE));

    // ---- Items -------------------------------------------------------------------------------------------------------------
    private static DeferredItem<Item> simple(String id) { return CreateEvenMoreRecipes.ITEMS.registerSimpleItem(id); }

    public static final DeferredItem<Item> UNFIRED_POT = simple("unfired_pot");
    public static final DeferredItem<Item> UNFIRED_URN = simple("unfired_urn");
    public static final DeferredItem<Item> UNFIRED_JUG = simple("unfired_jug");
    public static final DeferredItem<Item> CLAY_SLIP = simple("clay_slip");
    public static final DeferredItem<Item> GLASS_FRIT = simple("glass_frit");
    public static final DeferredItem<Item> GLAZE_CELADON = simple("glaze_celadon");
    public static final DeferredItem<Item> GLAZE_COBALT = simple("glaze_cobalt");
    public static final DeferredItem<Item> GLAZE_ASH = simple("glaze_ash");
    public static final DeferredItem<Item> GREEN_BRICK = simple("green_brick");
    public static final DeferredItem<Item> GREEN_FIREBRICK = simple("green_firebrick");
    public static final DeferredItem<Item> GREEN_ROOF_TILE = simple("green_roof_tile");
    public static final DeferredItem<Item> ROOF_TILE = simple("roof_tile");
    public static final DeferredItem<Item> COB_LUMP = simple("cob_lump");
    public static final DeferredItem<Item> TERRACOTTA_TESSERAE = simple("terracotta_tesserae");
    public static final DeferredItem<Item> CERAMIC_TESSERAE = simple("ceramic_tesserae");
    public static final DeferredItem<Item> SMALTI = simple("smalti");

    // ---- Decor -------------------------------------------------------------------------------------------------------------
    private static final List<DeferredItem<BlockItem>> BLOCK_ITEMS = new ArrayList<>();
    public static final List<String> FINISHES = List.of("clay", "celadon", "cobalt", "ash");
    private static final VoxelShape POT = Block.box(2.5, 0, 2.5, 13.5, 9.5, 13.5);
    private static final VoxelShape URN = Block.box(1.5, 0, 3, 14.5, 15, 13);
    private static final VoxelShape JUG = Block.box(4, 0, 4, 14, 14, 12);
    private static final VoxelShape GARGOYLE = Block.box(2, 0, 1.5, 14, 15, 14);
    private static final VoxelShape BALUSTER = Block.box(4, 0, 4, 12, 16, 12);

    private static final BlockBehaviour.Properties WARE_PROPS = BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_ORANGE)
        .strength(0.8f).sound(SoundType.STONE).noOcclusion();
    private static final BlockBehaviour.Properties ROOF_PROPS = BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_RED)
        .strength(1.4f, 4.0f).sound(SoundType.STONE).requiresCorrectToolForDrops();
    private static final BlockBehaviour.Properties COB_PROPS = BlockBehaviour.Properties.of().mapColor(MapColor.DIRT)
        .strength(1.0f, 3.0f).sound(SoundType.PACKED_MUD);
    private static final BlockBehaviour.Properties MOSAIC_PROPS = BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_WHITE)
        .strength(1.4f, 4.0f).sound(SoundType.STONE).requiresCorrectToolForDrops();
    private static final BlockBehaviour.Properties STONE_PROPS = BlockBehaviour.Properties.of().mapColor(MapColor.STONE)
        .strength(1.8f, 6.0f).sound(SoundType.STONE).requiresCorrectToolForDrops();

    /** {@code <finish>_<shape>} -> block, in registry order (clay, celadon, cobalt, ash x pot, urn, jug). */
    public static final Map<String, DeferredBlock<ShapedBlock>> WARE = new LinkedHashMap<>();
    static {
        for (String finish : FINISHES) {
            WARE.put(finish + "_pot", block(finish + "_pot", p -> new ShapedBlock(p, POT), WARE_PROPS));
            WARE.put(finish + "_urn", block(finish + "_urn", p -> new ShapedBlock(p, URN), WARE_PROPS));
            WARE.put(finish + "_jug", block(finish + "_jug", p -> new ShapedBlock(p, JUG), WARE_PROPS));
        }
    }

    public static final DeferredBlock<Block> CLAY_ROOF_TILES = block("clay_roof_tiles", Block::new, ROOF_PROPS);
    public static final DeferredBlock<StairBlock> CLAY_ROOF_TILE_STAIRS = block("clay_roof_tile_stairs",
        p -> new StairBlock(CLAY_ROOF_TILES.get().defaultBlockState(), p), ROOF_PROPS);
    public static final DeferredBlock<SlabBlock> CLAY_ROOF_TILE_SLAB = block("clay_roof_tile_slab", SlabBlock::new, ROOF_PROPS);
    public static final DeferredBlock<Block> COB = block("cob", Block::new, COB_PROPS);
    public static final DeferredBlock<Block> WATTLE_AND_DAUB = block("wattle_and_daub", Block::new, COB_PROPS);
    public static final DeferredBlock<Block> TERRACOTTA_MOSAIC = block("terracotta_mosaic", Block::new, MOSAIC_PROPS);
    public static final DeferredBlock<Block> CERAMIC_MOSAIC = block("ceramic_mosaic", Block::new, MOSAIC_PROPS);
    public static final DeferredBlock<Block> SMALTI_MOSAIC = block("smalti_mosaic", Block::new, MOSAIC_PROPS);
    public static final DeferredBlock<Block> HARLEQUIN_MOSAIC = block("harlequin_mosaic", Block::new, MOSAIC_PROPS);
    public static final DeferredBlock<RotatedPillarBlock> STONE_COLUMN = block("stone_column", RotatedPillarBlock::new, STONE_PROPS);
    public static final DeferredBlock<Block> CARVED_RELIEF = block("carved_relief", Block::new, STONE_PROPS);
    public static final DeferredBlock<ShapedBlock> GARGOYLE_BLOCK = block("gargoyle", p -> new ShapedBlock(p, GARGOYLE),
        BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(1.8f, 6.0f).sound(SoundType.STONE).requiresCorrectToolForDrops().noOcclusion());
    public static final DeferredBlock<ShapedBlock> STONE_BALUSTER = block("stone_baluster", p -> new ShapedBlock(p, BALUSTER),
        BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(1.8f, 6.0f).sound(SoundType.STONE).requiresCorrectToolForDrops().noOcclusion());

    static {
        WorkshopMachines.armPoint("potters_wheel", POTTERS_WHEEL.block());
        WorkshopMachines.armPoint("glaze_mill", GLAZE_MILL.block());
        WorkshopMachines.armPoint("brick_press", BRICK_PRESS.block());
        WorkshopMachines.armPoint("cob_mixer", COB_MIXER.block());
        WorkshopMachines.armPoint("mosaic_tile_cutter", MOSAIC_TILE_CUTTER.block());
        WorkshopMachines.armPoint("stone_carver", STONE_CARVER.block());
    }

    private Claycraft() {}

    private static <T extends Block> DeferredBlock<T> block(String id, Function<BlockBehaviour.Properties, T> factory,
                                                            BlockBehaviour.Properties properties) {
        DeferredBlock<T> block = CreateEvenMoreRecipes.BLOCKS.registerBlock(id, factory, properties);
        BLOCK_ITEMS.add(CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(block));
        return block;
    }

    /** The six benches, in the order of the guide. */
    public static List<Machine<TradeBlock, ? extends TradeBlockEntity>> machines() {
        return List.of(POTTERS_WHEEL, GLAZE_MILL, BRICK_PRESS, COB_MIXER, MOSAIC_TILE_CUTTER, STONE_CARVER);
    }

    /** Called from {@code Trades.init()}: loading the class registers everything above. */
    public static void init() {}

    /** In {@code commonSetup}'s {@code enqueueWork}: stress values and Display Sources. */
    public static void commonSetup() {
        for (Machine<TradeBlock, ? extends TradeBlockEntity> m : machines()) {
            WorkshopMachines.stress(m.block(), m == BRICK_PRESS || m == STONE_CARVER ? HEAVY_STRESS : STRESS, false);
            DisplaySource.BY_BLOCK.add(m.block().get(), Workshop.MACHINE_DISPLAY_SOURCE.get());
        }
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        for (Machine<TradeBlock, ? extends TradeBlockEntity> m : machines())
            WorkshopMachineBlockEntity.registerCapabilities(event, m.type().get());
    }

    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        for (Machine<TradeBlock, ? extends TradeBlockEntity> m : machines())
            items.add(m.stack());
        for (DeferredItem<? extends Item> item : List.of(UNFIRED_POT, UNFIRED_URN, UNFIRED_JUG, CLAY_SLIP, GLASS_FRIT, GLAZE_CELADON,
            GLAZE_COBALT, GLAZE_ASH, GREEN_BRICK, GREEN_FIREBRICK, GREEN_ROOF_TILE, ROOF_TILE, COB_LUMP, TERRACOTTA_TESSERAE,
            CERAMIC_TESSERAE, SMALTI))
            items.add(item.toStack());
        for (DeferredItem<BlockItem> item : BLOCK_ITEMS)
            items.add(item.toStack());
        return items;
    }
}
