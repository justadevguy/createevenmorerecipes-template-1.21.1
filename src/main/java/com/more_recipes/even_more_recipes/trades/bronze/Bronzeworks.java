package com.more_recipes.even_more_recipes.trades.bronze;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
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
 * Chat 9 of the Trades update (Workshop Machines): bronze works. Four Bronze-tier Workshop-base benches (Bell Foundry, Stamp Mill,
 * Riveting Bench, Spinning Jenny: Thermal Mechanism and gated bronze in their crafting), the Tree Feller (a kinetic saw block, no
 * recipes), the Handbell and six decor blocks (Riveted Plate, Boiler Plate, Riveted Pillar, Ship's Bell, Church Bell, Gong). The
 * numbers are constants of {@code tools/trades/gen_trades_bronze.py} (lang, JEI and the guide quote them): change both.
 */
public final class Bronzeworks {

    public static final WorkshopRecipeType BELL_FOUNDING = WorkshopRecipeType.create("bell_founding", BellFounding::new);
    public static final WorkshopRecipeType STAMP_MILLING = WorkshopRecipeType.create("stamp_milling", StampMilling::new);
    public static final WorkshopRecipeType RIVETING = WorkshopRecipeType.create("bronze_riveting", Riveting::new);
    public static final WorkshopRecipeType JENNY_SPINNING = WorkshopRecipeType.create("jenny_spinning", JennySpinning::new);

    public static final class BellFounding extends TradeRecipe {
        public BellFounding(ProcessingRecipeParams params) { super(BELL_FOUNDING, params, 9, 0); }
    }

    public static final class StampMilling extends TradeRecipe {
        public StampMilling(ProcessingRecipeParams params) { super(STAMP_MILLING, params, 9, 0); }
    }

    public static final class Riveting extends TradeRecipe {
        public Riveting(ProcessingRecipeParams params) { super(RIVETING, params, 9, 0); }
    }

    public static final class JennySpinning extends TradeRecipe {
        public JennySpinning(ProcessingRecipeParams params) { super(JENNY_SPINNING, params, 9, 0); }
    }

    /** Stress per RPM of the benches (the foundry and the stamp mill are heavy) and of the Tree Feller. */
    public static final double STRESS = 6, HEAVY_STRESS = 8, FELLER_STRESS = 8;
    public static final MachineLayout BENCH_LAYOUT = MachineLayout.items(3, 9);

    public static final class BellFoundingBE extends TradeBlockEntity {
        public BellFoundingBE(BlockEntityType<?> type, BlockPos pos, BlockState state) { super(type, pos, state, BENCH_LAYOUT); }
        @Override protected IRecipeTypeInfo recipeTypeInfo() { return BELL_FOUNDING; }
    }

    public static final class StampMillingBE extends TradeBlockEntity {
        public StampMillingBE(BlockEntityType<?> type, BlockPos pos, BlockState state) { super(type, pos, state, BENCH_LAYOUT); }
        @Override protected IRecipeTypeInfo recipeTypeInfo() { return STAMP_MILLING; }
    }

    public static final class RivetingBE extends TradeBlockEntity {
        public RivetingBE(BlockEntityType<?> type, BlockPos pos, BlockState state) { super(type, pos, state, BENCH_LAYOUT); }
        @Override protected IRecipeTypeInfo recipeTypeInfo() { return RIVETING; }
    }

    public static final class JennySpinningBE extends TradeBlockEntity {
        public JennySpinningBE(BlockEntityType<?> type, BlockPos pos, BlockState state) { super(type, pos, state, BENCH_LAYOUT); }
        @Override protected IRecipeTypeInfo recipeTypeInfo() { return JENNY_SPINNING; }
    }

    // ---- Machines ----------------------------------------------------------------------------------------------------------
    public static final Machine<TradeBlock, BellFoundingBE> BELL_FOUNDRY = WorkshopMachines.register("bell_foundry",
        p -> new TradeBlock(p, () -> Bronzeworks.BELL_FOUNDRY.type().get()), BellFoundingBE::new, WorkshopMachines.properties(MapColor.COLOR_ORANGE));
    public static final Machine<TradeBlock, StampMillingBE> STAMP_MILL = WorkshopMachines.register("stamp_mill",
        p -> new TradeBlock(p, () -> Bronzeworks.STAMP_MILL.type().get()), StampMillingBE::new, WorkshopMachines.properties(MapColor.STONE));
    public static final Machine<TradeBlock, RivetingBE> RIVETING_BENCH = WorkshopMachines.register("riveting_bench",
        p -> new TradeBlock(p, () -> Bronzeworks.RIVETING_BENCH.type().get()), RivetingBE::new, WorkshopMachines.properties(MapColor.METAL));
    public static final Machine<TradeBlock, JennySpinningBE> SPINNING_JENNY = WorkshopMachines.register("spinning_jenny",
        p -> new TradeBlock(p, () -> Bronzeworks.SPINNING_JENNY.type().get()), JennySpinningBE::new, WorkshopMachines.properties(MapColor.COLOR_BROWN));

    // ---- Items -------------------------------------------------------------------------------------------------------------
    public static final DeferredItem<HandbellItem> HANDBELL = CreateEvenMoreRecipes.ITEMS.registerItem("handbell", HandbellItem::new,
        new Item.Properties().stacksTo(1));

    // ---- Blocks ------------------------------------------------------------------------------------------------------------
    private static final List<DeferredItem<BlockItem>> BLOCK_ITEMS = new ArrayList<>();
    private static final VoxelShape SHIP_BELL = Block.box(4, 0, 4, 12, 14, 12);
    private static final VoxelShape CHURCH_BELL = Block.box(1, 0, 1, 15, 16, 15);
    private static final VoxelShape GONG = Block.box(1, 0, 6, 15, 16, 10);

    private static final BlockBehaviour.Properties PLATE_PROPS = BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE)
        .strength(3.0f, 6.0f).sound(SoundType.COPPER).requiresCorrectToolForDrops();
    private static final BlockBehaviour.Properties BELL_PROPS = BlockBehaviour.Properties.of().mapColor(MapColor.GOLD)
        .strength(2.5f, 6.0f).sound(SoundType.COPPER).noOcclusion().requiresCorrectToolForDrops();

    public static final DeferredBlock<Block> RIVETED_PLATE = block("riveted_plate", Block::new, PLATE_PROPS);
    public static final DeferredBlock<Block> BOILER_PLATE = block("boiler_plate", Block::new, PLATE_PROPS);
    public static final DeferredBlock<RotatedPillarBlock> RIVETED_PILLAR = block("riveted_pillar", RotatedPillarBlock::new, PLATE_PROPS);
    public static final DeferredBlock<ChimeBlock> SHIP_BELL_BLOCK = block("ship_bell", p -> new ChimeBlock(p, SHIP_BELL, 1.3F), BELL_PROPS);
    public static final DeferredBlock<ChimeBlock> CHURCH_BELL_BLOCK = block("church_bell", p -> new ChimeBlock(p, CHURCH_BELL, 0.6F), BELL_PROPS);
    public static final DeferredBlock<ChimeBlock> GONG_BLOCK = block("gong", p -> new ChimeBlock(p, GONG, 0.5F), BELL_PROPS);

    // ---- The Tree Feller ---------------------------------------------------------------------------------------------------
    public static final DeferredBlock<TreeFellerBlock> TREE_FELLER = block("tree_feller", TreeFellerBlock::new,
        BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).strength(3.0f).sound(SoundType.COPPER).noOcclusion().requiresCorrectToolForDrops());
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TreeFellerBlockEntity>> TREE_FELLER_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("tree_feller", () -> BlockEntityType.Builder.of(
            (pos, state) -> new TreeFellerBlockEntity(Bronzeworks.TREE_FELLER_BE.get(), pos, state), TREE_FELLER.get()).build(null));

    static {
        WorkshopMachines.armPoint("bell_foundry", BELL_FOUNDRY.block());
        WorkshopMachines.armPoint("stamp_mill", STAMP_MILL.block());
        WorkshopMachines.armPoint("riveting_bench", RIVETING_BENCH.block());
        WorkshopMachines.armPoint("spinning_jenny", SPINNING_JENNY.block());
    }

    private Bronzeworks() {}

    private static <T extends Block> DeferredBlock<T> block(String id, Function<BlockBehaviour.Properties, T> factory,
                                                            BlockBehaviour.Properties properties) {
        DeferredBlock<T> block = CreateEvenMoreRecipes.BLOCKS.registerBlock(id, factory, properties);
        BLOCK_ITEMS.add(CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(block));
        return block;
    }

    /** The four benches, in the order of the guide. */
    public static List<Machine<TradeBlock, ? extends TradeBlockEntity>> machines() {
        return List.of(BELL_FOUNDRY, STAMP_MILL, RIVETING_BENCH, SPINNING_JENNY);
    }

    /** Called from {@code Trades.init()}: loading the class registers everything above. */
    public static void init() {}

    /** In {@code commonSetup}'s {@code enqueueWork}: stress values and Display Sources. */
    public static void commonSetup() {
        for (Machine<TradeBlock, ? extends TradeBlockEntity> m : machines()) {
            WorkshopMachines.stress(m.block(), m == BELL_FOUNDRY || m == STAMP_MILL ? HEAVY_STRESS : STRESS, false);
            DisplaySource.BY_BLOCK.add(m.block().get(), Workshop.MACHINE_DISPLAY_SOURCE.get());
        }
        WorkshopMachines.stress(TREE_FELLER, FELLER_STRESS, false);
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        for (Machine<TradeBlock, ? extends TradeBlockEntity> m : machines())
            WorkshopMachineBlockEntity.registerCapabilities(event, m.type().get());
    }

    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        for (Machine<TradeBlock, ? extends TradeBlockEntity> m : machines())
            items.add(m.stack());
        items.add(HANDBELL.toStack());
        for (DeferredItem<BlockItem> item : BLOCK_ITEMS)
            items.add(item.toStack());
        return items;
    }
}
