package com.more_recipes.even_more_recipes.trades.late;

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
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Chat 10 of the Trades update (Workshop Machines): the late set. Three benches (Bronze Jacquard Loom, Andesite Mortar Mixer and
 * Icehouse), three plain blocks without block entities (Bronze Carillon, Brass Tally Counter and Telescope), four cloth / mortar
 * items and six decor blocks (three rugs, Mortared Bricks, Mortared Stone). The numbers are constants of
 * {@code tools/trades/gen_trades_late.py} (lang, JEI and the guide quote them): change both.
 */
public final class Latecraft {

    public static final WorkshopRecipeType JACQUARD_WEAVING = WorkshopRecipeType.create("jacquard_weaving", JacquardWeaving::new);
    public static final WorkshopRecipeType MORTAR_MIXING = WorkshopRecipeType.create("mortar_mixing", MortarMixing::new);
    public static final WorkshopRecipeType ICE_PACKING = WorkshopRecipeType.create("ice_packing", IcePacking::new);

    public static final class JacquardWeaving extends TradeRecipe {
        public JacquardWeaving(ProcessingRecipeParams params) { super(JACQUARD_WEAVING, params, 9, 0); }
    }

    public static final class MortarMixing extends TradeRecipe {
        public MortarMixing(ProcessingRecipeParams params) { super(MORTAR_MIXING, params, 9, 0); }
    }

    public static final class IcePacking extends TradeRecipe {
        public IcePacking(ProcessingRecipeParams params) { super(ICE_PACKING, params, 9, 0); }
    }

    /** Stress per RPM of the benches (the Jacquard Loom is heavy). */
    public static final double STRESS = 6, HEAVY_STRESS = 8;
    public static final MachineLayout BENCH_LAYOUT = MachineLayout.items(3, 9);

    public static final class JacquardWeavingBE extends TradeBlockEntity {
        public JacquardWeavingBE(BlockEntityType<?> type, BlockPos pos, BlockState state) { super(type, pos, state, BENCH_LAYOUT); }
        @Override protected IRecipeTypeInfo recipeTypeInfo() { return JACQUARD_WEAVING; }
    }

    public static final class MortarMixingBE extends TradeBlockEntity {
        public MortarMixingBE(BlockEntityType<?> type, BlockPos pos, BlockState state) { super(type, pos, state, BENCH_LAYOUT); }
        @Override protected IRecipeTypeInfo recipeTypeInfo() { return MORTAR_MIXING; }
    }

    public static final class IcePackingBE extends TradeBlockEntity {
        public IcePackingBE(BlockEntityType<?> type, BlockPos pos, BlockState state) { super(type, pos, state, BENCH_LAYOUT); }
        @Override protected IRecipeTypeInfo recipeTypeInfo() { return ICE_PACKING; }
    }

    // ---- Machines ----------------------------------------------------------------------------------------------------------
    public static final Machine<TradeBlock, JacquardWeavingBE> JACQUARD_LOOM = WorkshopMachines.register("jacquard_loom",
        p -> new TradeBlock(p, () -> Latecraft.JACQUARD_LOOM.type().get()), JacquardWeavingBE::new, WorkshopMachines.properties(MapColor.COLOR_ORANGE));
    public static final Machine<TradeBlock, MortarMixingBE> MORTAR_MIXER = WorkshopMachines.register("mortar_mixer",
        p -> new TradeBlock(p, () -> Latecraft.MORTAR_MIXER.type().get()), MortarMixingBE::new, WorkshopMachines.properties(MapColor.STONE));
    public static final Machine<TradeBlock, IcePackingBE> ICEHOUSE = WorkshopMachines.register("icehouse",
        p -> new TradeBlock(p, () -> Latecraft.ICEHOUSE.type().get()), IcePackingBE::new, WorkshopMachines.properties(MapColor.ICE));

    // ---- Items -------------------------------------------------------------------------------------------------------------
    private static DeferredItem<Item> simple(String id) { return CreateEvenMoreRecipes.ITEMS.registerSimpleItem(id); }

    public static final DeferredItem<Item> DAMASK_CLOTH = simple("damask_cloth");
    public static final DeferredItem<Item> BROCADE_CLOTH = simple("brocade_cloth");
    public static final DeferredItem<Item> TARTAN_CLOTH = simple("tartan_cloth");
    public static final DeferredItem<Item> LIME_MORTAR = simple("lime_mortar");

    // ---- Blocks ------------------------------------------------------------------------------------------------------------
    private static final List<DeferredItem<BlockItem>> BLOCK_ITEMS = new ArrayList<>();
    private static final VoxelShape RUG = Block.box(0, 0, 0, 16, 1, 16);
    private static final VoxelShape CARILLON = Block.box(1, 0, 1, 15, 16, 15);
    private static final VoxelShape TALLY = Block.box(3, 0, 3, 13, 9, 13);
    private static final VoxelShape TELESCOPE = Block.box(3, 0, 3, 13, 15, 13);

    private static final BlockBehaviour.Properties RUG_PROPS = BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_RED)
        .strength(0.3f).sound(SoundType.WOOL).noOcclusion();
    private static final BlockBehaviour.Properties MASONRY_PROPS = BlockBehaviour.Properties.of().mapColor(MapColor.STONE)
        .strength(2.0f, 6.0f).sound(SoundType.STONE).requiresCorrectToolForDrops();

    public static final DeferredBlock<ShapedBlock> DAMASK_RUG = block("damask_rug", p -> new ShapedBlock(p, RUG), RUG_PROPS);
    public static final DeferredBlock<ShapedBlock> BROCADE_RUG = block("brocade_rug", p -> new ShapedBlock(p, RUG), RUG_PROPS);
    public static final DeferredBlock<ShapedBlock> TARTAN_RUG = block("tartan_rug", p -> new ShapedBlock(p, RUG), RUG_PROPS);
    public static final DeferredBlock<Block> MORTARED_BRICKS = block("mortared_bricks", Block::new, MASONRY_PROPS);
    public static final DeferredBlock<Block> MORTARED_STONE = block("mortared_stone", Block::new, MASONRY_PROPS);

    public static final DeferredBlock<CarillonBlock> CARILLON_BLOCK = block("carillon", p -> new CarillonBlock(p, CARILLON),
        BlockBehaviour.Properties.of().mapColor(MapColor.GOLD).strength(3.0f, 6.0f).sound(SoundType.COPPER).noOcclusion().requiresCorrectToolForDrops());
    public static final DeferredBlock<TallyCounterBlock> TALLY_COUNTER = block("tally_counter", p -> new TallyCounterBlock(p, TALLY),
        BlockBehaviour.Properties.of().mapColor(MapColor.GOLD).strength(1.5f).sound(SoundType.METAL).noOcclusion());
    public static final DeferredBlock<TelescopeBlock> TELESCOPE_BLOCK = block("telescope", p -> new TelescopeBlock(p, TELESCOPE),
        BlockBehaviour.Properties.of().mapColor(MapColor.GOLD).strength(1.5f).sound(SoundType.METAL).noOcclusion());

    static {
        WorkshopMachines.armPoint("jacquard_loom", JACQUARD_LOOM.block());
        WorkshopMachines.armPoint("mortar_mixer", MORTAR_MIXER.block());
        WorkshopMachines.armPoint("icehouse", ICEHOUSE.block());
    }

    private Latecraft() {}

    private static <T extends Block> DeferredBlock<T> block(String id, Function<BlockBehaviour.Properties, T> factory,
                                                            BlockBehaviour.Properties properties) {
        DeferredBlock<T> block = CreateEvenMoreRecipes.BLOCKS.registerBlock(id, factory, properties);
        BLOCK_ITEMS.add(CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(block));
        return block;
    }

    /** The three benches, in the order of the guide. */
    public static List<Machine<TradeBlock, ? extends TradeBlockEntity>> machines() {
        return List.of(JACQUARD_LOOM, MORTAR_MIXER, ICEHOUSE);
    }

    /** Called from {@code Trades.init()}: loading the class registers everything above. */
    public static void init() {}

    /** In {@code commonSetup}'s {@code enqueueWork}: stress values and Display Sources. */
    public static void commonSetup() {
        for (Machine<TradeBlock, ? extends TradeBlockEntity> m : machines()) {
            WorkshopMachines.stress(m.block(), m == JACQUARD_LOOM ? HEAVY_STRESS : STRESS, false);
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
        for (DeferredItem<Item> item : List.of(DAMASK_CLOTH, BROCADE_CLOTH, TARTAN_CLOTH, LIME_MORTAR))
            items.add(item.toStack());
        for (DeferredItem<BlockItem> item : BLOCK_ITEMS)
            items.add(item.toStack());
        return items;
    }
}
