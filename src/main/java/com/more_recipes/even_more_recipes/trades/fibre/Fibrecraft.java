package com.more_recipes.even_more_recipes.trades.fibre;

import java.util.ArrayList;
import java.util.EnumMap;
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
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CarpetBlock;
import net.minecraft.world.level.block.FireBlock;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Chat 1 of the Trades update (Workshop Machines): fibre. Six Andesite-tier Workshop-base benches: the Wool Carder (Wool Roving),
 * the Fulling Mill (Felt), the Knitting Frame (Knit Cap, Scarf, Knit Socks), the Dye Trough (bulk dyed wool and felt), the
 * Sailmaker's Bench (sails, tents, awnings, tarps) and the Net Maker (Fishing Net, Cargo Net, Safety Net), plus Felt blocks in 16
 * colours. The numbers are constants of {@code tools/trades/gen_trades_fibre.py} (lang, JEI and the guide quote them): change
 * both. See {@code guide/systems/trades.md}.
 */
public final class Fibrecraft {

    public static final WorkshopRecipeType CARDING = WorkshopRecipeType.create("carding", Carding::new);
    public static final WorkshopRecipeType FULLING = WorkshopRecipeType.create("fulling", Fulling::new);
    public static final WorkshopRecipeType KNITTING = WorkshopRecipeType.create("knitting", Knitting::new);
    public static final WorkshopRecipeType DYEING = WorkshopRecipeType.create("dyeing", Dyeing::new);
    public static final WorkshopRecipeType SAILMAKING = WorkshopRecipeType.create("sailmaking", Sailmaking::new);
    public static final WorkshopRecipeType NET_MAKING = WorkshopRecipeType.create("net_making", NetMaking::new);

    // ---- Recipe classes and block entities (one tiny class each) ----------------------------------------------------------
    public static final class Carding extends TradeRecipe {
        public Carding(ProcessingRecipeParams params) { super(CARDING, params, 4, 0); }
    }

    public static final class Fulling extends TradeRecipe {
        public Fulling(ProcessingRecipeParams params) { super(FULLING, params, 4, 1); }
    }

    public static final class Knitting extends TradeRecipe {
        public Knitting(ProcessingRecipeParams params) { super(KNITTING, params, 9, 0); }
    }

    public static final class Dyeing extends TradeRecipe {
        public Dyeing(ProcessingRecipeParams params) { super(DYEING, params, 9, 1); }
    }

    public static final class Sailmaking extends TradeRecipe {
        public Sailmaking(ProcessingRecipeParams params) { super(SAILMAKING, params, 9, 0); }
    }

    public static final class NetMaking extends TradeRecipe {
        public NetMaking(ProcessingRecipeParams params) { super(NET_MAKING, params, 9, 0); }
    }

    /** Stress per RPM of every bench (the Fulling Mill's stocks are heavier). */
    public static final double STRESS = 4, FULLING_STRESS = 6;
    public static final MachineLayout CARDER_LAYOUT = MachineLayout.items(2, 9);
    public static final MachineLayout WET_LAYOUT = MachineLayout.items(3, 9).withInputTank(2000);
    public static final MachineLayout BENCH_LAYOUT = MachineLayout.items(3, 9);

    public static final class CarderBE extends TradeBlockEntity {
        public CarderBE(BlockEntityType<?> type, BlockPos pos, BlockState state) { super(type, pos, state, CARDER_LAYOUT); }
        @Override protected IRecipeTypeInfo recipeTypeInfo() { return CARDING; }
    }

    public static final class FullingBE extends TradeBlockEntity {
        public FullingBE(BlockEntityType<?> type, BlockPos pos, BlockState state) { super(type, pos, state, WET_LAYOUT); }
        @Override protected IRecipeTypeInfo recipeTypeInfo() { return FULLING; }
    }

    public static final class KnittingBE extends TradeBlockEntity {
        public KnittingBE(BlockEntityType<?> type, BlockPos pos, BlockState state) { super(type, pos, state, BENCH_LAYOUT); }
        @Override protected IRecipeTypeInfo recipeTypeInfo() { return KNITTING; }
    }

    public static final class DyeingBE extends TradeBlockEntity {
        public DyeingBE(BlockEntityType<?> type, BlockPos pos, BlockState state) { super(type, pos, state, WET_LAYOUT); }
        @Override protected IRecipeTypeInfo recipeTypeInfo() { return DYEING; }
    }

    public static final class SailmakingBE extends TradeBlockEntity {
        public SailmakingBE(BlockEntityType<?> type, BlockPos pos, BlockState state) { super(type, pos, state, BENCH_LAYOUT); }
        @Override protected IRecipeTypeInfo recipeTypeInfo() { return SAILMAKING; }
    }

    public static final class NetMakingBE extends TradeBlockEntity {
        public NetMakingBE(BlockEntityType<?> type, BlockPos pos, BlockState state) { super(type, pos, state, BENCH_LAYOUT); }
        @Override protected IRecipeTypeInfo recipeTypeInfo() { return NET_MAKING; }
    }

    // ---- Machines ----------------------------------------------------------------------------------------------------------
    public static final Machine<TradeBlock, CarderBE> WOOL_CARDER = WorkshopMachines.register("wool_carder",
        p -> new TradeBlock(p, () -> Fibrecraft.WOOL_CARDER.type().get()), CarderBE::new, WorkshopMachines.properties(MapColor.COLOR_BROWN));
    public static final Machine<TradeBlock, FullingBE> FULLING_MILL = WorkshopMachines.register("fulling_mill",
        p -> new TradeBlock(p, () -> Fibrecraft.FULLING_MILL.type().get()), FullingBE::new, WorkshopMachines.properties(MapColor.WOOD));
    public static final Machine<TradeBlock, KnittingBE> KNITTING_FRAME = WorkshopMachines.register("knitting_frame",
        p -> new TradeBlock(p, () -> Fibrecraft.KNITTING_FRAME.type().get()), KnittingBE::new, WorkshopMachines.properties(MapColor.WOOD));
    public static final Machine<TradeBlock, DyeingBE> DYE_TROUGH = WorkshopMachines.register("dye_trough",
        p -> new TradeBlock(p, () -> Fibrecraft.DYE_TROUGH.type().get()), DyeingBE::new, WorkshopMachines.properties(MapColor.COLOR_BLUE));
    public static final Machine<TradeBlock, SailmakingBE> SAILMAKERS_BENCH = WorkshopMachines.register("sailmakers_bench",
        p -> new TradeBlock(p, () -> Fibrecraft.SAILMAKERS_BENCH.type().get()), SailmakingBE::new, WorkshopMachines.properties(MapColor.WOOD));
    public static final Machine<TradeBlock, NetMakingBE> NET_MAKER = WorkshopMachines.register("net_maker",
        p -> new TradeBlock(p, () -> Fibrecraft.NET_MAKER.type().get()), NetMakingBE::new, WorkshopMachines.properties(MapColor.COLOR_BROWN));

    // ---- Items -------------------------------------------------------------------------------------------------------------
    public static final DeferredItem<Item> WOOL_ROVING = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("wool_roving");
    public static final DeferredItem<Item> FELT = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("felt");
    public static final DeferredItem<KnitwearItem> KNIT_CAP = CreateEvenMoreRecipes.ITEMS.registerItem("knit_cap",
        p -> new KnitwearItem(p, EquipmentSlot.HEAD));
    public static final DeferredItem<KnitwearItem> SCARF = CreateEvenMoreRecipes.ITEMS.registerItem("scarf",
        p -> new KnitwearItem(p, EquipmentSlot.CHEST));
    public static final DeferredItem<KnitwearItem> KNIT_SOCKS = CreateEvenMoreRecipes.ITEMS.registerItem("knit_socks",
        p -> new KnitwearItem(p, EquipmentSlot.FEET));
    public static final DeferredItem<FishingNetItem> FISHING_NET = CreateEvenMoreRecipes.ITEMS.registerItem("fishing_net", FishingNetItem::new);

    // ---- Decor -------------------------------------------------------------------------------------------------------------
    private static final List<DeferredItem<BlockItem>> BLOCK_ITEMS = new ArrayList<>();
    public static final Map<DyeColor, DeferredBlock<Block>> FELT_BLOCKS = new EnumMap<>(DyeColor.class);
    public static final DeferredBlock<CarpetBlock> CANVAS_TARP = block("canvas_tarp", CarpetBlock::new,
        BlockBehaviour.Properties.of().mapColor(MapColor.SAND).strength(0.2f).sound(SoundType.WOOL).pushReaction(PushReaction.DESTROY));
    public static final DeferredBlock<LadderBlock> CARGO_NET = block("cargo_net", LadderBlock::new,
        BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BROWN).strength(0.4f).sound(SoundType.WOOL).noOcclusion()
            .pushReaction(PushReaction.DESTROY));
    public static final DeferredBlock<SafetyNetBlock> SAFETY_NET = block("safety_net", SafetyNetBlock::new,
        BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BROWN).strength(0.5f).sound(SoundType.WOOL).noOcclusion());

    static {
        for (DyeColor dye : DyeColor.values())
            FELT_BLOCKS.put(dye, block(dye.getName() + "_felt", Block::new,
                BlockBehaviour.Properties.of().mapColor(dye).strength(0.8f).sound(SoundType.WOOL)));
        WorkshopMachines.armPoint("wool_carder", WOOL_CARDER.block());
        WorkshopMachines.armPoint("fulling_mill", FULLING_MILL.block());
        WorkshopMachines.armPoint("knitting_frame", KNITTING_FRAME.block());
        WorkshopMachines.armPoint("dye_trough", DYE_TROUGH.block());
        WorkshopMachines.armPoint("sailmakers_bench", SAILMAKERS_BENCH.block());
        WorkshopMachines.armPoint("net_maker", NET_MAKER.block());
    }

    private Fibrecraft() {}

    private static <T extends Block> DeferredBlock<T> block(String id, Function<BlockBehaviour.Properties, T> factory,
                                                            BlockBehaviour.Properties properties) {
        DeferredBlock<T> block = CreateEvenMoreRecipes.BLOCKS.registerBlock(id, factory, properties);
        BLOCK_ITEMS.add(CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(block));
        return block;
    }

    /** The six benches, in the order of the guide. */
    public static List<Machine<TradeBlock, ? extends TradeBlockEntity>> machines() {
        return List.of(WOOL_CARDER, FULLING_MILL, KNITTING_FRAME, DYE_TROUGH, SAILMAKERS_BENCH, NET_MAKER);
    }

    /** Called from {@code Trades.init()}: loading the class registers everything above. */
    public static void init() {}

    /** In {@code commonSetup}'s {@code enqueueWork}: stress, Display Sources, burning decor. */
    public static void commonSetup() {
        for (Machine<TradeBlock, ? extends TradeBlockEntity> m : machines()) {
            WorkshopMachines.stress(m.block(), m == FULLING_MILL ? FULLING_STRESS : STRESS, false);
            DisplaySource.BY_BLOCK.add(m.block().get(), Workshop.MACHINE_DISPLAY_SOURCE.get());
        }
        FireBlock fire = (FireBlock) Blocks.FIRE;
        for (DeferredBlock<Block> felt : FELT_BLOCKS.values())
            fire.setFlammable(felt.get(), 30, 60);
        for (Block wool : List.of(CANVAS_TARP.get(), CARGO_NET.get(), SAFETY_NET.get()))
            fire.setFlammable(wool, 30, 60);
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        for (Machine<TradeBlock, ? extends TradeBlockEntity> m : machines())
            WorkshopMachineBlockEntity.registerCapabilities(event, m.type().get());
    }

    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        for (Machine<TradeBlock, ? extends TradeBlockEntity> m : machines())
            items.add(m.stack());
        for (DeferredItem<? extends Item> item : List.of(WOOL_ROVING, FELT, KNIT_CAP, SCARF, KNIT_SOCKS, FISHING_NET))
            items.add(item.toStack());
        for (DeferredItem<BlockItem> item : BLOCK_ITEMS)
            items.add(item.toStack());
        return items;
    }
}
