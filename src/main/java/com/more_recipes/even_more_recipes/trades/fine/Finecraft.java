package com.more_recipes.even_more_recipes.trades.fine;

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
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Chat 8 of the Trades update (Workshop Machines): precision and music. Three Brass benches (Lens Grinder, Locksmith's Bench,
 * Luthier's Bench), two Andesite benches (Roll Punch, Bookbinder's Bench), and three machines that are not benches: the Brass Barrel
 * Organ (kinetic, plays Music Rolls), the Brass Heliograph (sunlight redstone link) and the Locked Gate (a key and lock door). The
 * numbers are constants of {@code tools/trades/gen_trades_fine.py} (lang, JEI and the guide quote them): change both. See
 * {@code guide/systems/trades.md}.
 */
public final class Finecraft {

    public static final WorkshopRecipeType LENS_GRINDING = WorkshopRecipeType.create("lens_grinding", LensGrinding::new);
    public static final WorkshopRecipeType ROLL_PUNCHING = WorkshopRecipeType.create("roll_punching", RollPunching::new);
    public static final WorkshopRecipeType LOCKSMITHING = WorkshopRecipeType.create("locksmithing", Locksmithing::new);
    public static final WorkshopRecipeType LUTHERY = WorkshopRecipeType.create("luthery", Luthery::new);
    public static final WorkshopRecipeType BOOKBINDING = WorkshopRecipeType.create("bookbinding", Bookbinding::new);

    public static final class LensGrinding extends TradeRecipe {
        public LensGrinding(ProcessingRecipeParams params) { super(LENS_GRINDING, params, 9, 0); }
    }

    public static final class RollPunching extends TradeRecipe {
        public RollPunching(ProcessingRecipeParams params) { super(ROLL_PUNCHING, params, 9, 0); }
    }

    public static final class Locksmithing extends TradeRecipe {
        public Locksmithing(ProcessingRecipeParams params) { super(LOCKSMITHING, params, 9, 0); }
    }

    public static final class Luthery extends TradeRecipe {
        public Luthery(ProcessingRecipeParams params) { super(LUTHERY, params, 9, 0); }
    }

    public static final class Bookbinding extends TradeRecipe {
        public Bookbinding(ProcessingRecipeParams params) { super(BOOKBINDING, params, 9, 0); }
    }

    /** Stress per RPM: the benches (the Luthier's Bench is lightest) and the organ. */
    public static final double STRESS = 4, LUTHIER_STRESS = 2, ORGAN_STRESS = 3;
    public static final MachineLayout BENCH_LAYOUT = MachineLayout.items(3, 9);

    public static final class LensGrindingBE extends TradeBlockEntity {
        public LensGrindingBE(BlockEntityType<?> type, BlockPos pos, BlockState state) { super(type, pos, state, BENCH_LAYOUT); }
        @Override protected IRecipeTypeInfo recipeTypeInfo() { return LENS_GRINDING; }
    }

    public static final class RollPunchingBE extends TradeBlockEntity {
        public RollPunchingBE(BlockEntityType<?> type, BlockPos pos, BlockState state) { super(type, pos, state, BENCH_LAYOUT); }
        @Override protected IRecipeTypeInfo recipeTypeInfo() { return ROLL_PUNCHING; }
    }

    public static final class LocksmithingBE extends TradeBlockEntity {
        public LocksmithingBE(BlockEntityType<?> type, BlockPos pos, BlockState state) { super(type, pos, state, BENCH_LAYOUT); }
        @Override protected IRecipeTypeInfo recipeTypeInfo() { return LOCKSMITHING; }
    }

    public static final class LutheryBE extends TradeBlockEntity {
        public LutheryBE(BlockEntityType<?> type, BlockPos pos, BlockState state) { super(type, pos, state, BENCH_LAYOUT); }
        @Override protected IRecipeTypeInfo recipeTypeInfo() { return LUTHERY; }
    }

    public static final class BookbindingBE extends TradeBlockEntity {
        public BookbindingBE(BlockEntityType<?> type, BlockPos pos, BlockState state) { super(type, pos, state, BENCH_LAYOUT); }
        @Override protected IRecipeTypeInfo recipeTypeInfo() { return BOOKBINDING; }
    }

    // ---- Benches -----------------------------------------------------------------------------------------------------------
    public static final Machine<TradeBlock, LensGrindingBE> LENS_GRINDER = WorkshopMachines.register("lens_grinder",
        p -> new TradeBlock(p, () -> Finecraft.LENS_GRINDER.type().get()), LensGrindingBE::new, WorkshopMachines.properties(MapColor.COLOR_LIGHT_BLUE));
    public static final Machine<TradeBlock, RollPunchingBE> ROLL_PUNCH = WorkshopMachines.register("roll_punch",
        p -> new TradeBlock(p, () -> Finecraft.ROLL_PUNCH.type().get()), RollPunchingBE::new, WorkshopMachines.properties(MapColor.WOOD));
    public static final Machine<TradeBlock, LocksmithingBE> LOCKSMITHS_BENCH = WorkshopMachines.register("locksmiths_bench",
        p -> new TradeBlock(p, () -> Finecraft.LOCKSMITHS_BENCH.type().get()), LocksmithingBE::new, WorkshopMachines.properties(MapColor.GOLD));
    public static final Machine<TradeBlock, LutheryBE> LUTHIERS_BENCH = WorkshopMachines.register("luthiers_bench",
        p -> new TradeBlock(p, () -> Finecraft.LUTHIERS_BENCH.type().get()), LutheryBE::new, WorkshopMachines.properties(MapColor.COLOR_ORANGE));
    public static final Machine<TradeBlock, BookbindingBE> BOOKBINDERS_BENCH = WorkshopMachines.register("bookbinders_bench",
        p -> new TradeBlock(p, () -> Finecraft.BOOKBINDERS_BENCH.type().get()), BookbindingBE::new, WorkshopMachines.properties(MapColor.COLOR_BROWN));

    // ---- Items -------------------------------------------------------------------------------------------------------------
    private static DeferredItem<Item> simple(String id) { return CreateEvenMoreRecipes.ITEMS.registerSimpleItem(id); }

    public static final DeferredItem<LoupeItem> LOUPE = CreateEvenMoreRecipes.ITEMS.registerItem("loupe", LoupeItem::new, new Item.Properties().stacksTo(1));
    public static final DeferredItem<Item> BRASS_MIRROR = simple("brass_mirror");
    public static final DeferredItem<Item> BLANK_MUSIC_ROLL = simple("blank_music_roll");
    public static final List<DeferredItem<MusicRollItem>> MUSIC_ROLLS = new ArrayList<>();
    public static final DeferredItem<BrassKeyItem> BRASS_KEY = CreateEvenMoreRecipes.ITEMS.registerItem("brass_key", BrassKeyItem::new,
        new Item.Properties().stacksTo(16));
    public static final DeferredItem<Item> PADLOCK = simple("padlock");
    public static final DeferredItem<InstrumentItem> PANPIPES = CreateEvenMoreRecipes.ITEMS.registerItem("panpipes",
        p -> new InstrumentItem(p, SoundEvents.NOTE_BLOCK_FLUTE), new Item.Properties().stacksTo(1));
    public static final DeferredItem<InstrumentItem> LUTE = CreateEvenMoreRecipes.ITEMS.registerItem("lute",
        p -> new InstrumentItem(p, SoundEvents.NOTE_BLOCK_GUITAR), new Item.Properties().stacksTo(1));
    public static final DeferredItem<InstrumentItem> HAND_CHIMES = CreateEvenMoreRecipes.ITEMS.registerItem("hand_chimes",
        p -> new InstrumentItem(p, SoundEvents.NOTE_BLOCK_CHIME), new Item.Properties().stacksTo(1));
    public static final DeferredItem<Item> BOUND_JOURNAL = simple("bound_journal");
    public static final DeferredItem<Item> ACCOUNT_LEDGER = simple("account_ledger");

    static {
        for (int i = 0; i < OrganTunes.NAMES.length; i++) {
            final int tune = i;
            MUSIC_ROLLS.add(CreateEvenMoreRecipes.ITEMS.registerItem("music_roll_" + OrganTunes.NAMES[i], p -> new MusicRollItem(p, tune),
                new Item.Properties().stacksTo(1)));
        }
    }

    // ---- Blocks ------------------------------------------------------------------------------------------------------------
    private static final List<DeferredItem<BlockItem>> BLOCK_ITEMS = new ArrayList<>();

    public static final DeferredBlock<BarrelOrganBlock> BARREL_ORGAN = block("barrel_organ", BarrelOrganBlock::new,
        BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).strength(2.0f).sound(SoundType.WOOD).noOcclusion());
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BarrelOrganBlockEntity>> BARREL_ORGAN_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("barrel_organ", () -> BlockEntityType.Builder.of(
            (pos, state) -> new BarrelOrganBlockEntity(Finecraft.BARREL_ORGAN_BE.get(), pos, state), BARREL_ORGAN.get()).build(null));
    public static final DeferredBlock<HeliographBlock> HELIOGRAPH = block("heliograph", HeliographBlock::new,
        BlockBehaviour.Properties.of().mapColor(MapColor.GOLD).strength(1.5f).sound(SoundType.METAL).noOcclusion());
    public static final DeferredBlock<LockedGateBlock> LOCKED_GATE = block("locked_gate", LockedGateBlock::new,
        BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(5.0f, 6.0f).sound(SoundType.METAL).noOcclusion().requiresCorrectToolForDrops());
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<LockedGateBlockEntity>> LOCKED_GATE_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("locked_gate", () -> BlockEntityType.Builder.of(
            (pos, state) -> new LockedGateBlockEntity(Finecraft.LOCKED_GATE_BE.get(), pos, state), LOCKED_GATE.get()).build(null));

    static {
        WorkshopMachines.armPoint("lens_grinder", LENS_GRINDER.block());
        WorkshopMachines.armPoint("roll_punch", ROLL_PUNCH.block());
        WorkshopMachines.armPoint("locksmiths_bench", LOCKSMITHS_BENCH.block());
        WorkshopMachines.armPoint("luthiers_bench", LUTHIERS_BENCH.block());
        WorkshopMachines.armPoint("bookbinders_bench", BOOKBINDERS_BENCH.block());
    }

    private Finecraft() {}

    private static <T extends Block> DeferredBlock<T> block(String id, Function<BlockBehaviour.Properties, T> factory,
                                                            BlockBehaviour.Properties properties) {
        DeferredBlock<T> block = CreateEvenMoreRecipes.BLOCKS.registerBlock(id, factory, properties);
        BLOCK_ITEMS.add(CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(block));
        return block;
    }

    /** The five benches, in the order of the guide. */
    public static List<Machine<TradeBlock, ? extends TradeBlockEntity>> machines() {
        return List.of(LENS_GRINDER, ROLL_PUNCH, LOCKSMITHS_BENCH, LUTHIERS_BENCH, BOOKBINDERS_BENCH);
    }

    /** Called from {@code Trades.init()}: loading the class registers everything above. */
    public static void init() {}

    /** In {@code commonSetup}'s {@code enqueueWork}: stress values and Display Sources. */
    public static void commonSetup() {
        for (Machine<TradeBlock, ? extends TradeBlockEntity> m : machines()) {
            WorkshopMachines.stress(m.block(), m == LUTHIERS_BENCH ? LUTHIER_STRESS : STRESS, false);
            DisplaySource.BY_BLOCK.add(m.block().get(), Workshop.MACHINE_DISPLAY_SOURCE.get());
        }
        WorkshopMachines.stress(BARREL_ORGAN, ORGAN_STRESS, false);
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        for (Machine<TradeBlock, ? extends TradeBlockEntity> m : machines())
            WorkshopMachineBlockEntity.registerCapabilities(event, m.type().get());
    }

    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        for (Machine<TradeBlock, ? extends TradeBlockEntity> m : machines())
            items.add(m.stack());
        for (DeferredItem<? extends Item> item : List.of(LOUPE, BRASS_MIRROR, BLANK_MUSIC_ROLL, BRASS_KEY, PADLOCK, PANPIPES, LUTE, HAND_CHIMES,
                BOUND_JOURNAL, ACCOUNT_LEDGER))
            items.add(item.toStack());
        for (DeferredItem<MusicRollItem> roll : MUSIC_ROLLS)
            items.add(roll.toStack());
        for (DeferredItem<BlockItem> item : BLOCK_ITEMS)
            items.add(item.toStack());
        return items;
    }
}
