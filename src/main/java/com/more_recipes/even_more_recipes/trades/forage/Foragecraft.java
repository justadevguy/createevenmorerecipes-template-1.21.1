package com.more_recipes.even_more_recipes.trades.forage;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.frontier2.textile.ShapedBlock;
import com.more_recipes.even_more_recipes.trades.TradeBlock;
import com.more_recipes.even_more_recipes.trades.TradeBlockEntity;
import com.more_recipes.even_more_recipes.trades.TradeRecipe;
import com.more_recipes.even_more_recipes.trades.farm.FodderItem;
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
 * Chat 5 of the Trades update (Workshop Machines): food, forest and fowl. Six Andesite-tier Workshop-base benches (Cane Crusher,
 * Silage Clamp, Sap Boiler, Dovecote, Flour Bolter, Fish Weir; the first five with a water or sap tank, a bench has item outputs
 * only) plus six items and four decor blocks. The numbers are constants of {@code tools/trades/gen_trades_forage.py} (lang, JEI and
 * the guide quote them): change both. See {@code guide/systems/trades.md}.
 */
public final class Foragecraft {

    public static final WorkshopRecipeType CANE_CRUSHING = WorkshopRecipeType.create("cane_crushing", CaneCrushing::new);
    public static final WorkshopRecipeType ENSILING = WorkshopRecipeType.create("ensiling", Ensiling::new);
    public static final WorkshopRecipeType SAP_BOILING = WorkshopRecipeType.create("sap_boiling", SapBoiling::new);
    public static final WorkshopRecipeType PIGEON_KEEPING = WorkshopRecipeType.create("pigeon_keeping", PigeonKeeping::new);
    public static final WorkshopRecipeType BOLTING = WorkshopRecipeType.create("bolting", Bolting::new);
    public static final WorkshopRecipeType WEIRING = WorkshopRecipeType.create("weiring", Weiring::new);

    public static final class CaneCrushing extends TradeRecipe {
        public CaneCrushing(ProcessingRecipeParams params) { super(CANE_CRUSHING, params, 9, 1); }
    }

    public static final class Ensiling extends TradeRecipe {
        public Ensiling(ProcessingRecipeParams params) { super(ENSILING, params, 9, 1); }
    }

    public static final class SapBoiling extends TradeRecipe {
        public SapBoiling(ProcessingRecipeParams params) { super(SAP_BOILING, params, 9, 1); }
    }

    public static final class PigeonKeeping extends TradeRecipe {
        public PigeonKeeping(ProcessingRecipeParams params) { super(PIGEON_KEEPING, params, 9, 1); }
    }

    public static final class Bolting extends TradeRecipe {
        public Bolting(ProcessingRecipeParams params) { super(BOLTING, params, 9, 0); }
    }

    public static final class Weiring extends TradeRecipe {
        public Weiring(ProcessingRecipeParams params) { super(WEIRING, params, 9, 1); }
    }

    /** Stress per RPM of the benches (the Cane Crusher is heavier). */
    public static final double STRESS = 4, HEAVY_STRESS = 6;
    public static final MachineLayout BENCH_LAYOUT = MachineLayout.items(3, 9);
    public static final MachineLayout WET_LAYOUT = MachineLayout.items(3, 9).withInputTank(2000);
    /** The Sap Boiler takes only Tree Sap (4000 mB), the Dovecote a small water tank, the Fish Weir a big one. */
    public static final MachineLayout SAP_LAYOUT = MachineLayout.items(3, 9).withInputTank(4000);
    public static final MachineLayout DOVE_LAYOUT = MachineLayout.items(3, 9).withInputTank(1000);
    public static final MachineLayout WEIR_LAYOUT = MachineLayout.items(3, 9).withInputTank(4000);

    public static final class CaneCrushingBE extends TradeBlockEntity {
        public CaneCrushingBE(BlockEntityType<?> type, BlockPos pos, BlockState state) { super(type, pos, state, WET_LAYOUT); }
        @Override protected IRecipeTypeInfo recipeTypeInfo() { return CANE_CRUSHING; }
    }

    public static final class EnsilingBE extends TradeBlockEntity {
        public EnsilingBE(BlockEntityType<?> type, BlockPos pos, BlockState state) { super(type, pos, state, WET_LAYOUT); }
        @Override protected IRecipeTypeInfo recipeTypeInfo() { return ENSILING; }
    }

    public static final class SapBoilingBE extends TradeBlockEntity {
        public SapBoilingBE(BlockEntityType<?> type, BlockPos pos, BlockState state) { super(type, pos, state, SAP_LAYOUT); }
        @Override protected IRecipeTypeInfo recipeTypeInfo() { return SAP_BOILING; }
    }

    public static final class PigeonKeepingBE extends TradeBlockEntity {
        public PigeonKeepingBE(BlockEntityType<?> type, BlockPos pos, BlockState state) { super(type, pos, state, DOVE_LAYOUT); }
        @Override protected IRecipeTypeInfo recipeTypeInfo() { return PIGEON_KEEPING; }
    }

    public static final class BoltingBE extends TradeBlockEntity {
        public BoltingBE(BlockEntityType<?> type, BlockPos pos, BlockState state) { super(type, pos, state, BENCH_LAYOUT); }
        @Override protected IRecipeTypeInfo recipeTypeInfo() { return BOLTING; }
    }

    public static final class WeiringBE extends TradeBlockEntity {
        public WeiringBE(BlockEntityType<?> type, BlockPos pos, BlockState state) { super(type, pos, state, WEIR_LAYOUT); }
        @Override protected IRecipeTypeInfo recipeTypeInfo() { return WEIRING; }
    }

    // ---- Machines ----------------------------------------------------------------------------------------------------------
    public static final Machine<TradeBlock, CaneCrushingBE> CANE_CRUSHER = WorkshopMachines.register("cane_crusher",
        p -> new TradeBlock(p, () -> Foragecraft.CANE_CRUSHER.type().get()), CaneCrushingBE::new, WorkshopMachines.properties(MapColor.COLOR_LIGHT_GREEN));
    public static final Machine<TradeBlock, EnsilingBE> SILAGE_CLAMP = WorkshopMachines.register("silage_clamp",
        p -> new TradeBlock(p, () -> Foragecraft.SILAGE_CLAMP.type().get()), EnsilingBE::new, WorkshopMachines.properties(MapColor.COLOR_GREEN));
    public static final Machine<TradeBlock, SapBoilingBE> SAP_BOILER = WorkshopMachines.register("sap_boiler",
        p -> new TradeBlock(p, () -> Foragecraft.SAP_BOILER.type().get()), SapBoilingBE::new, WorkshopMachines.properties(MapColor.COLOR_ORANGE));
    public static final Machine<TradeBlock, PigeonKeepingBE> DOVECOTE = WorkshopMachines.register("dovecote",
        p -> new TradeBlock(p, () -> Foragecraft.DOVECOTE.type().get()), PigeonKeepingBE::new, WorkshopMachines.properties(MapColor.TERRACOTTA_WHITE));
    public static final Machine<TradeBlock, BoltingBE> FLOUR_BOLTER = WorkshopMachines.register("flour_bolter",
        p -> new TradeBlock(p, () -> Foragecraft.FLOUR_BOLTER.type().get()), BoltingBE::new, WorkshopMachines.properties(MapColor.SNOW));
    public static final Machine<TradeBlock, WeiringBE> FISH_WEIR = WorkshopMachines.register("fish_weir",
        p -> new TradeBlock(p, () -> Foragecraft.FISH_WEIR.type().get()), WeiringBE::new, WorkshopMachines.properties(MapColor.WATER));

    // ---- Items -------------------------------------------------------------------------------------------------------------
    private static DeferredItem<Item> simple(String id) { return CreateEvenMoreRecipes.ITEMS.registerSimpleItem(id); }

    public static final DeferredItem<Item> BAGASSE = simple("bagasse");
    public static final DeferredItem<Item> MAPLE_SUGAR = simple("maple_sugar");
    public static final DeferredItem<FodderItem> SILAGE = CreateEvenMoreRecipes.ITEMS.registerItem("silage", FodderItem::new);
    public static final DeferredItem<Item> WHITE_FLOUR = simple("white_flour");
    public static final DeferredItem<Item> BRAN = simple("bran");
    public static final DeferredItem<Item> PIGEON_DROPPINGS = simple("pigeon_droppings");

    // ---- Decor -------------------------------------------------------------------------------------------------------------
    private static final List<DeferredItem<BlockItem>> BLOCK_ITEMS = new ArrayList<>();
    private static final VoxelShape WEIR_STAKES = Block.box(1, 0, 1, 15, 14, 15);

    public static final DeferredBlock<HayBlock> SILAGE_BALE = block("silage_bale", HayBlock::new,
        BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GREEN).strength(0.5f).sound(SoundType.GRASS).ignitedByLava());
    public static final DeferredBlock<Block> BAGASSE_BLOCK = block("bagasse_block", Block::new,
        BlockBehaviour.Properties.of().mapColor(MapColor.SAND).strength(0.5f).sound(SoundType.GRASS).ignitedByLava());
    public static final DeferredBlock<Block> MAPLE_SUGAR_BLOCK = block("maple_sugar_block", Block::new,
        BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).strength(0.6f).sound(SoundType.SAND));
    public static final DeferredBlock<ShapedBlock> WEIR_STAKES_BLOCK = block("weir_stakes", p -> new ShapedBlock(p, WEIR_STAKES),
        BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(1.0f).sound(SoundType.WOOD).noOcclusion().ignitedByLava());

    static {
        WorkshopMachines.armPoint("cane_crusher", CANE_CRUSHER.block());
        WorkshopMachines.armPoint("silage_clamp", SILAGE_CLAMP.block());
        WorkshopMachines.armPoint("sap_boiler", SAP_BOILER.block());
        WorkshopMachines.armPoint("dovecote", DOVECOTE.block());
        WorkshopMachines.armPoint("flour_bolter", FLOUR_BOLTER.block());
        WorkshopMachines.armPoint("fish_weir", FISH_WEIR.block());
    }

    private Foragecraft() {}

    private static <T extends Block> DeferredBlock<T> block(String id, Function<BlockBehaviour.Properties, T> factory,
                                                            BlockBehaviour.Properties properties) {
        DeferredBlock<T> block = CreateEvenMoreRecipes.BLOCKS.registerBlock(id, factory, properties);
        BLOCK_ITEMS.add(CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(block));
        return block;
    }

    /** The six benches, in the order of the guide. */
    public static List<Machine<TradeBlock, ? extends TradeBlockEntity>> machines() {
        return List.of(CANE_CRUSHER, SILAGE_CLAMP, SAP_BOILER, DOVECOTE, FLOUR_BOLTER, FISH_WEIR);
    }

    /** Called from {@code Trades.init()}: loading the class registers everything above. */
    public static void init() {}

    /** In {@code commonSetup}'s {@code enqueueWork}: stress values and Display Sources. */
    public static void commonSetup() {
        for (Machine<TradeBlock, ? extends TradeBlockEntity> m : machines()) {
            WorkshopMachines.stress(m.block(), m == CANE_CRUSHER ? HEAVY_STRESS : STRESS, false);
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
        for (DeferredItem<? extends Item> item : List.of(BAGASSE, MAPLE_SUGAR, SILAGE, WHITE_FLOUR, BRAN, PIGEON_DROPPINGS))
            items.add(item.toStack());
        for (DeferredItem<BlockItem> item : BLOCK_ITEMS)
            items.add(item.toStack());
        return items;
    }
}
