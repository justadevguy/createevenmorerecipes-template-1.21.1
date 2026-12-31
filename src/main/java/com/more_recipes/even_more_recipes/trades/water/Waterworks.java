package com.more_recipes.even_more_recipes.trades.water;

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
import net.minecraft.core.Direction;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;

/**
 * Chat 7 of the Trades update (Workshop Machines): water and rails. Two benches (the Andesite Sand Filter Bed, with an output tank
 * of Potable Water, and the Brass Boatwright's Bench), four machines that are not benches (Minecart Station, Archimedes Screw,
 * Water Clock, Portcullis Winch) with the Portcullis Grille they move, and three decor blocks. The numbers are constants of
 * {@code tools/trades/gen_trades_water.py} (lang, JEI and the guide quote them): change both. See {@code guide/systems/trades.md}.
 */
public final class Waterworks {

    public static final WorkshopRecipeType FILTERING = WorkshopRecipeType.create("filtering", Filtering::new);
    public static final WorkshopRecipeType BOATBUILDING = WorkshopRecipeType.create("boatbuilding", Boatbuilding::new);

    public static final class Filtering extends TradeRecipe {
        public Filtering(ProcessingRecipeParams params) { super(FILTERING, params, 9, 1, 1); }
    }

    public static final class Boatbuilding extends TradeRecipe {
        public Boatbuilding(ProcessingRecipeParams params) { super(BOATBUILDING, params, 9, 0); }
    }

    /** Stress per RPM: the benches, the screw and the winch. */
    public static final double STRESS = 4, SCREW_STRESS = 3, WINCH_STRESS = 2;
    public static final MachineLayout FILTER_LAYOUT = MachineLayout.items(3, 9).withInputTank(2000).withOutputTanks(1, 2000);
    public static final MachineLayout BENCH_LAYOUT = MachineLayout.items(3, 9);

    public static final class FilteringBE extends TradeBlockEntity {
        public FilteringBE(BlockEntityType<?> type, BlockPos pos, BlockState state) { super(type, pos, state, FILTER_LAYOUT); }
        @Override protected IRecipeTypeInfo recipeTypeInfo() { return FILTERING; }
    }

    public static final class BoatbuildingBE extends TradeBlockEntity {
        public BoatbuildingBE(BlockEntityType<?> type, BlockPos pos, BlockState state) { super(type, pos, state, BENCH_LAYOUT); }
        @Override protected IRecipeTypeInfo recipeTypeInfo() { return BOATBUILDING; }
    }

    // ---- Benches -----------------------------------------------------------------------------------------------------------
    public static final Machine<TradeBlock, FilteringBE> SAND_FILTER_BED = WorkshopMachines.register("sand_filter_bed",
        p -> new TradeBlock(p, () -> Waterworks.SAND_FILTER_BED.type().get()), FilteringBE::new, WorkshopMachines.properties(MapColor.SAND));
    public static final Machine<TradeBlock, BoatbuildingBE> BOATWRIGHTS_BENCH = WorkshopMachines.register("boatwrights_bench",
        p -> new TradeBlock(p, () -> Waterworks.BOATWRIGHTS_BENCH.type().get()), BoatbuildingBE::new, WorkshopMachines.properties(MapColor.GOLD));

    // ---- Blocks ------------------------------------------------------------------------------------------------------------
    private static final List<DeferredHolder<net.minecraft.world.item.Item, BlockItem>> BLOCK_ITEMS = new ArrayList<>();
    private static final VoxelShape SHIP_WHEEL = Block.box(1, 1, 13, 15, 15, 16);
    private static final VoxelShape LIFEBUOY = Block.box(2, 2, 14, 14, 14, 16);
    private static final VoxelShape SHIP_ANCHOR = Block.box(3, 0, 3, 13, 14, 13);

    public static final DeferredBlock<MinecartStationBlock> MINECART_STATION = block("minecart_station", MinecartStationBlock::new,
        BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(2.0f).sound(SoundType.METAL).noOcclusion());
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<MinecartStationBlockEntity>> MINECART_STATION_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("minecart_station", () -> BlockEntityType.Builder.of(
            (pos, state) -> new MinecartStationBlockEntity(Waterworks.MINECART_STATION_BE.get(), pos, state), MINECART_STATION.get()).build(null));
    public static final DeferredBlock<ArchimedesScrewBlock> ARCHIMEDES_SCREW = block("archimedes_screw", ArchimedesScrewBlock::new,
        BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(2.0f).sound(SoundType.WOOD).noOcclusion());
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ArchimedesScrewBlockEntity>> ARCHIMEDES_SCREW_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("archimedes_screw", () -> BlockEntityType.Builder.of(
            (pos, state) -> new ArchimedesScrewBlockEntity(Waterworks.ARCHIMEDES_SCREW_BE.get(), pos, state), ARCHIMEDES_SCREW.get()).build(null));
    public static final DeferredBlock<WaterClockBlock> WATER_CLOCK = block("water_clock", WaterClockBlock::new,
        BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_BLUE).strength(2.0f).sound(SoundType.COPPER).noOcclusion());
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<WaterClockBlockEntity>> WATER_CLOCK_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("water_clock", () -> BlockEntityType.Builder.of(
            (pos, state) -> new WaterClockBlockEntity(Waterworks.WATER_CLOCK_BE.get(), pos, state), WATER_CLOCK.get()).build(null));
    public static final DeferredBlock<PortcullisWinchBlock> PORTCULLIS_WINCH = block("portcullis_winch", PortcullisWinchBlock::new,
        BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(2.5f).sound(SoundType.METAL).noOcclusion());
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PortcullisWinchBlockEntity>> PORTCULLIS_WINCH_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("portcullis_winch", () -> BlockEntityType.Builder.of(
            (pos, state) -> new PortcullisWinchBlockEntity(Waterworks.PORTCULLIS_WINCH_BE.get(), pos, state), PORTCULLIS_WINCH.get()).build(null));
    public static final DeferredBlock<PortcullisGrilleBlock> PORTCULLIS_GRILLE = CreateEvenMoreRecipes.BLOCKS.registerBlock("portcullis_grille",
        PortcullisGrilleBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(3.0f, 6.0f).sound(SoundType.CHAIN).noOcclusion());
    static {
        BLOCK_ITEMS.add(CreateEvenMoreRecipes.ITEMS.register("portcullis_grille",
            () -> new PortcullisGrilleItem(PORTCULLIS_GRILLE.get(), new net.minecraft.world.item.Item.Properties())));
    }
    public static final DeferredBlock<ShapedBlock> SHIP_WHEEL_BLOCK = block("ship_wheel", p -> new ShapedBlock(p, SHIP_WHEEL),
        BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(1.0f).sound(SoundType.WOOD).noOcclusion().ignitedByLava());
    public static final DeferredBlock<ShapedBlock> LIFEBUOY_BLOCK = block("lifebuoy", p -> new ShapedBlock(p, LIFEBUOY),
        BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_RED).strength(0.5f).sound(SoundType.WOOL).noOcclusion().ignitedByLava());
    public static final DeferredBlock<ShapedBlock> SHIP_ANCHOR_BLOCK = block("ship_anchor", p -> new ShapedBlock(p, SHIP_ANCHOR),
        BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(3.0f, 6.0f).sound(SoundType.ANVIL).noOcclusion());

    static {
        WorkshopMachines.armPoint("sand_filter_bed", SAND_FILTER_BED.block());
        WorkshopMachines.armPoint("boatwrights_bench", BOATWRIGHTS_BENCH.block());
    }

    private Waterworks() {}

    private static <T extends Block> DeferredBlock<T> block(String id, Function<BlockBehaviour.Properties, T> factory,
                                                            BlockBehaviour.Properties properties) {
        DeferredBlock<T> block = CreateEvenMoreRecipes.BLOCKS.registerBlock(id, factory, properties);
        BLOCK_ITEMS.add(CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(block));
        return block;
    }

    /** The two benches, in the order of the guide. */
    public static List<Machine<TradeBlock, ? extends TradeBlockEntity>> machines() {
        return List.of(SAND_FILTER_BED, BOATWRIGHTS_BENCH);
    }

    /** Called from {@code Trades.init()}: loading the class registers everything above. */
    public static void init() {}

    /** In {@code commonSetup}'s {@code enqueueWork}: stress values and Display Sources. */
    public static void commonSetup() {
        for (Machine<TradeBlock, ? extends TradeBlockEntity> m : machines()) {
            WorkshopMachines.stress(m.block(), STRESS, false);
            DisplaySource.BY_BLOCK.add(m.block().get(), Workshop.MACHINE_DISPLAY_SOURCE.get());
        }
        WorkshopMachines.stress(ARCHIMEDES_SCREW, SCREW_STRESS, false);
        WorkshopMachines.stress(PORTCULLIS_WINCH, WINCH_STRESS, false);
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        for (Machine<TradeBlock, ? extends TradeBlockEntity> m : machines())
            WorkshopMachineBlockEntity.registerCapabilities(event, m.type().get());
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, ARCHIMEDES_SCREW_BE.get(), (be, side) -> side == Direction.DOWN ? null : be.tank());
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, WATER_CLOCK_BE.get(), (be, side) -> be.tank());
    }

    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        for (Machine<TradeBlock, ? extends TradeBlockEntity> m : machines())
            items.add(m.stack());
        for (DeferredHolder<net.minecraft.world.item.Item, BlockItem> item : BLOCK_ITEMS)
            items.add(item.get().getDefaultInstance());
        return items;
    }
}
