package com.more_recipes.even_more_recipes.trades.farm;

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
import net.minecraft.world.level.block.HayBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Chat 4 of the Trades update (Workshop Machines): bone and farm. Five Andesite-tier Workshop-base benches (Bone Mill with a water
 * tank, Horner's Bench, Thresher, Chaff Cutter, Hay Baler) and one Bronze bench, the Bronze Rendering Vat (4000 mB water tank,
 * Thermal Mechanism and gated bronze in its crafting), plus five decor blocks and the Animal Fodder item. The numbers are constants
 * of {@code tools/trades/gen_trades_farm.py} (lang, JEI and the guide quote them): change both. See {@code guide/systems/trades.md}.
 */
public final class Farmcraft {

    public static final WorkshopRecipeType BONE_MILLING = WorkshopRecipeType.create("bone_milling", BoneMilling::new);
    public static final WorkshopRecipeType HORN_WORKING = WorkshopRecipeType.create("horn_working", HornWorking::new);
    public static final WorkshopRecipeType THRESHING = WorkshopRecipeType.create("threshing", Threshing::new);
    public static final WorkshopRecipeType CHAFF_CUTTING = WorkshopRecipeType.create("chaff_cutting", ChaffCutting::new);
    public static final WorkshopRecipeType HAY_BALING = WorkshopRecipeType.create("hay_baling", HayBaling::new);
    public static final WorkshopRecipeType BRONZE_RENDERING = WorkshopRecipeType.create("bronze_rendering", BronzeRendering::new);

    // ---- Recipe classes and block entities (one tiny class each) ----------------------------------------------------------
    public static final class BoneMilling extends TradeRecipe {
        public BoneMilling(ProcessingRecipeParams params) { super(BONE_MILLING, params, 9, 1); }
    }

    public static final class HornWorking extends TradeRecipe {
        public HornWorking(ProcessingRecipeParams params) { super(HORN_WORKING, params, 9, 0); }
    }

    public static final class Threshing extends TradeRecipe {
        public Threshing(ProcessingRecipeParams params) { super(THRESHING, params, 9, 0); }
    }

    public static final class ChaffCutting extends TradeRecipe {
        public ChaffCutting(ProcessingRecipeParams params) { super(CHAFF_CUTTING, params, 9, 0); }
    }

    public static final class HayBaling extends TradeRecipe {
        public HayBaling(ProcessingRecipeParams params) { super(HAY_BALING, params, 9, 0); }
    }

    public static final class BronzeRendering extends TradeRecipe {
        public BronzeRendering(ProcessingRecipeParams params) { super(BRONZE_RENDERING, params, 9, 1); }
    }

    /** Stress per RPM of the benches (the Bone Mill and the Hay Baler are heavier, the Bronze Rendering Vat the heaviest). */
    public static final double STRESS = 4, HEAVY_STRESS = 6, BRONZE_STRESS = 8;
    public static final MachineLayout BENCH_LAYOUT = MachineLayout.items(3, 9);
    public static final MachineLayout WET_LAYOUT = MachineLayout.items(3, 9).withInputTank(2000);
    /** The Bronze Rendering Vat holds twice the water of the Andesite benches. */
    public static final MachineLayout VAT_LAYOUT = MachineLayout.items(3, 9).withInputTank(4000);

    public static final class BoneMillingBE extends TradeBlockEntity {
        public BoneMillingBE(BlockEntityType<?> type, BlockPos pos, BlockState state) { super(type, pos, state, WET_LAYOUT); }
        @Override protected IRecipeTypeInfo recipeTypeInfo() { return BONE_MILLING; }
    }

    public static final class HornWorkingBE extends TradeBlockEntity {
        public HornWorkingBE(BlockEntityType<?> type, BlockPos pos, BlockState state) { super(type, pos, state, BENCH_LAYOUT); }
        @Override protected IRecipeTypeInfo recipeTypeInfo() { return HORN_WORKING; }
    }

    public static final class ThreshingBE extends TradeBlockEntity {
        public ThreshingBE(BlockEntityType<?> type, BlockPos pos, BlockState state) { super(type, pos, state, BENCH_LAYOUT); }
        @Override protected IRecipeTypeInfo recipeTypeInfo() { return THRESHING; }
    }

    public static final class ChaffCuttingBE extends TradeBlockEntity {
        public ChaffCuttingBE(BlockEntityType<?> type, BlockPos pos, BlockState state) { super(type, pos, state, BENCH_LAYOUT); }
        @Override protected IRecipeTypeInfo recipeTypeInfo() { return CHAFF_CUTTING; }
    }

    public static final class HayBalingBE extends TradeBlockEntity {
        public HayBalingBE(BlockEntityType<?> type, BlockPos pos, BlockState state) { super(type, pos, state, BENCH_LAYOUT); }
        @Override protected IRecipeTypeInfo recipeTypeInfo() { return HAY_BALING; }
    }

    public static final class BronzeRenderingBE extends TradeBlockEntity {
        public BronzeRenderingBE(BlockEntityType<?> type, BlockPos pos, BlockState state) { super(type, pos, state, VAT_LAYOUT); }
        @Override protected IRecipeTypeInfo recipeTypeInfo() { return BRONZE_RENDERING; }
    }

    // ---- Machines ----------------------------------------------------------------------------------------------------------
    public static final Machine<TradeBlock, BoneMillingBE> BONE_MILL = WorkshopMachines.register("bone_mill",
        p -> new TradeBlock(p, () -> Farmcraft.BONE_MILL.type().get()), BoneMillingBE::new, WorkshopMachines.properties(MapColor.QUARTZ));
    public static final Machine<TradeBlock, HornWorkingBE> HORNERS_BENCH = WorkshopMachines.register("horners_bench",
        p -> new TradeBlock(p, () -> Farmcraft.HORNERS_BENCH.type().get()), HornWorkingBE::new, WorkshopMachines.properties(MapColor.TERRACOTTA_WHITE));
    public static final Machine<TradeBlock, ThreshingBE> THRESHER = WorkshopMachines.register("thresher",
        p -> new TradeBlock(p, () -> Farmcraft.THRESHER.type().get()), ThreshingBE::new, WorkshopMachines.properties(MapColor.WOOD));
    public static final Machine<TradeBlock, ChaffCuttingBE> CHAFF_CUTTER = WorkshopMachines.register("chaff_cutter",
        p -> new TradeBlock(p, () -> Farmcraft.CHAFF_CUTTER.type().get()), ChaffCuttingBE::new, WorkshopMachines.properties(MapColor.COLOR_YELLOW));
    public static final Machine<TradeBlock, HayBalingBE> HAY_BALER = WorkshopMachines.register("hay_baler",
        p -> new TradeBlock(p, () -> Farmcraft.HAY_BALER.type().get()), HayBalingBE::new, WorkshopMachines.properties(MapColor.GOLD));
    public static final Machine<TradeBlock, BronzeRenderingBE> BRONZE_RENDERING_VAT = WorkshopMachines.register("bronze_rendering_vat",
        p -> new TradeBlock(p, () -> Farmcraft.BRONZE_RENDERING_VAT.type().get()), BronzeRenderingBE::new, WorkshopMachines.properties(MapColor.COLOR_ORANGE));

    // ---- Items -------------------------------------------------------------------------------------------------------------
    private static DeferredItem<Item> simple(String id) { return CreateEvenMoreRecipes.ITEMS.registerSimpleItem(id); }

    public static final DeferredItem<Item> BONE_CHAR = simple("bone_char");
    public static final DeferredItem<Item> BONE_GLUE = simple("bone_glue");
    public static final DeferredItem<Item> BONE_BUTTON = simple("bone_button");
    public static final DeferredItem<Item> BONE_HOOK = simple("bone_hook");
    public static final DeferredItem<Item> BONE_COMB = simple("bone_comb");
    public static final DeferredItem<Item> STRAW = simple("straw");
    public static final DeferredItem<Item> CHAFF = simple("chaff");
    public static final DeferredItem<FodderItem> FODDER = CreateEvenMoreRecipes.ITEMS.registerItem("fodder", FodderItem::new);

    // ---- Decor -------------------------------------------------------------------------------------------------------------
    private static final List<DeferredItem<BlockItem>> BLOCK_ITEMS = new ArrayList<>();
    private static final VoxelShape COAT_RACK = Block.box(2, 0, 2, 14, 16, 14);
    private static final VoxelShape FEED_SACK = Block.box(3, 0, 3, 13, 12, 13);

    private static final BlockBehaviour.Properties BALE_PROPS = BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_YELLOW)
        .strength(0.5f).sound(SoundType.GRASS).ignitedByLava();
    private static final BlockBehaviour.Properties BONE_PROPS = BlockBehaviour.Properties.of().mapColor(MapColor.SAND)
        .strength(1.4f, 3.0f).sound(SoundType.BONE_BLOCK).requiresCorrectToolForDrops();

    public static final DeferredBlock<HayBlock> STRAW_BALE = block("straw_bale", HayBlock::new, BALE_PROPS);
    public static final DeferredBlock<HayBlock> FODDER_BALE = block("fodder_bale", HayBlock::new, BALE_PROPS);
    public static final DeferredBlock<Block> BONE_INLAY = block("bone_inlay", Block::new, BONE_PROPS);
    public static final DeferredBlock<ShapedBlock> COAT_RACK_BLOCK = block("coat_rack", p -> new ShapedBlock(p, COAT_RACK),
        BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(1.0f).sound(SoundType.WOOD).noOcclusion().ignitedByLava());
    public static final DeferredBlock<ShapedBlock> FEED_SACK_BLOCK = block("feed_sack", p -> new ShapedBlock(p, FEED_SACK),
        BlockBehaviour.Properties.of().mapColor(MapColor.SAND).strength(0.5f).sound(SoundType.WOOL).noOcclusion().ignitedByLava());

    static {
        WorkshopMachines.armPoint("bone_mill", BONE_MILL.block());
        WorkshopMachines.armPoint("horners_bench", HORNERS_BENCH.block());
        WorkshopMachines.armPoint("thresher", THRESHER.block());
        WorkshopMachines.armPoint("chaff_cutter", CHAFF_CUTTER.block());
        WorkshopMachines.armPoint("hay_baler", HAY_BALER.block());
        WorkshopMachines.armPoint("bronze_rendering_vat", BRONZE_RENDERING_VAT.block());
    }

    private Farmcraft() {}

    private static <T extends Block> DeferredBlock<T> block(String id, Function<BlockBehaviour.Properties, T> factory,
                                                            BlockBehaviour.Properties properties) {
        DeferredBlock<T> block = CreateEvenMoreRecipes.BLOCKS.registerBlock(id, factory, properties);
        BLOCK_ITEMS.add(CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(block));
        return block;
    }

    /** The six benches, in the order of the guide. */
    public static List<Machine<TradeBlock, ? extends TradeBlockEntity>> machines() {
        return List.of(BONE_MILL, HORNERS_BENCH, THRESHER, CHAFF_CUTTER, HAY_BALER, BRONZE_RENDERING_VAT);
    }

    /** Called from {@code Trades.init()}: loading the class registers everything above. */
    public static void init() {}

    /** In {@code commonSetup}'s {@code enqueueWork}: stress values and Display Sources. */
    public static void commonSetup() {
        for (Machine<TradeBlock, ? extends TradeBlockEntity> m : machines()) {
            double stress = m == BRONZE_RENDERING_VAT ? BRONZE_STRESS : m == BONE_MILL || m == HAY_BALER ? HEAVY_STRESS : STRESS;
            WorkshopMachines.stress(m.block(), stress, false);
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
        for (DeferredItem<? extends Item> item : List.of(BONE_CHAR, BONE_GLUE, BONE_BUTTON, BONE_HOOK, BONE_COMB, STRAW, CHAFF, FODDER))
            items.add(item.toStack());
        for (DeferredItem<BlockItem> item : BLOCK_ITEMS)
            items.add(item.toStack());
        return items;
    }
}
