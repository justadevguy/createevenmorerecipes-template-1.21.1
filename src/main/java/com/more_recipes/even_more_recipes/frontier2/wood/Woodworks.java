package com.more_recipes.even_more_recipes.frontier2.wood;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.workshop.Workshop;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.Machine;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopRecipeType;
import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.api.registry.CreateRegistries;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FireBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Chat 4 of the Frontier + Workshop expansion: woodworks and masonry. The Wood Chipper (Wood Chips, Chip Briquettes), the
 * Planer (Veneer, Glued Veneer, Plywood), the Cooper's Bench (staves, hoops, the Wooden Barrel: a 4000 mB fluid tank),
 * the Stone Dresser (Ashlar, Ashlar Bricks) and the decor (Thatch, Timber-Frame, Plywood, Ashlar). The numbers are
 * constants of {@code tools/frontier2/gen_f2_wood.py} (lang, JEI and the guide quote them): change both. See
 * {@code guide/systems/frontier-workshop.md}.
 */
public final class Woodworks {

    public static final WorkshopRecipeType CHIPPING = WorkshopRecipeType.create("chipping", ChippingRecipe::new);
    public static final WorkshopRecipeType PLANING = WorkshopRecipeType.create("planing", PlaningRecipe::new);
    public static final WorkshopRecipeType COOPERING = WorkshopRecipeType.create("coopering", CooperingRecipe::new);
    public static final WorkshopRecipeType DRESSING = WorkshopRecipeType.create("dressing", DressingRecipe::new);

    public static final Machine<ChipperBlock, ChipperBlockEntity> WOOD_CHIPPER = WorkshopMachines.register("wood_chipper",
        ChipperBlock::new, (type, pos, state) -> new ChipperBlockEntity(type, pos, state),
        WorkshopMachines.properties(MapColor.COLOR_BROWN));
    public static final Machine<PlanerBlock, PlanerBlockEntity> PLANER = WorkshopMachines.register("planer",
        PlanerBlock::new, (type, pos, state) -> new PlanerBlockEntity(type, pos, state),
        WorkshopMachines.properties(MapColor.WOOD));
    public static final Machine<CoopersBenchBlock, CoopersBenchBlockEntity> COOPERS_BENCH = WorkshopMachines.register("coopers_bench",
        CoopersBenchBlock::new, (type, pos, state) -> new CoopersBenchBlockEntity(type, pos, state),
        WorkshopMachines.properties(MapColor.WOOD));
    public static final Machine<StoneDresserBlock, StoneDresserBlockEntity> STONE_DRESSER = WorkshopMachines.register("stone_dresser",
        StoneDresserBlock::new, (type, pos, state) -> new StoneDresserBlockEntity(type, pos, state),
        WorkshopMachines.properties(MapColor.STONE));

    public static final DeferredItem<Item> WOOD_CHIPS = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("wood_chips");
    public static final DeferredItem<Item> CHIP_BRIQUETTE = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("chip_briquette");
    public static final DeferredItem<Item> VENEER = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("veneer");
    public static final DeferredItem<Item> GLUED_VENEER = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("glued_veneer");
    public static final DeferredItem<Item> PLYWOOD_SHEET = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("plywood_sheet");
    public static final DeferredItem<Item> BARREL_STAVE = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("barrel_stave");
    public static final DeferredItem<Item> IRON_HOOP = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("iron_hoop");

    // ---- The Wooden Barrel -------------------------------------------------------------------------------------------------
    public static final DeferredBlock<WoodenBarrelBlock> WOODEN_BARREL = CreateEvenMoreRecipes.BLOCKS.registerBlock("wooden_barrel",
        WoodenBarrelBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(2.0f).sound(SoundType.WOOD)
            .noOcclusion());
    public static final DeferredItem<WoodenBarrelItem> WOODEN_BARREL_ITEM = CreateEvenMoreRecipes.ITEMS.registerItem("wooden_barrel",
        p -> new WoodenBarrelItem(WOODEN_BARREL.get(), p));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<WoodenBarrelBlockEntity>> WOODEN_BARREL_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("wooden_barrel", () -> BlockEntityType.Builder.of(
            (pos, state) -> new WoodenBarrelBlockEntity(Woodworks.WOODEN_BARREL_BE.get(), pos, state), WOODEN_BARREL.get()).build(null));

    private static final DeferredRegister<DisplaySource> DISPLAY_SOURCES =
        DeferredRegister.create(CreateRegistries.DISPLAY_SOURCE, CreateEvenMoreRecipes.MODID);
    public static final DeferredHolder<DisplaySource, WoodenBarrelDisplaySource> BARREL_DISPLAY_SOURCE =
        DISPLAY_SOURCES.register("wooden_barrel", WoodenBarrelDisplaySource::new);

    // ---- Decor ---------------------------------------------------------------------------------------------------------------
    private static final List<DeferredItem<BlockItem>> BLOCK_ITEMS = new ArrayList<>();
    private static final BlockBehaviour.Properties THATCH_PROPS = BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_YELLOW)
        .strength(0.5f).sound(SoundType.GRASS);
    private static final BlockBehaviour.Properties PLYWOOD_PROPS = BlockBehaviour.Properties.of().mapColor(MapColor.SAND)
        .strength(1.5f, 3.0f).sound(SoundType.WOOD);
    private static final BlockBehaviour.Properties FRAME_PROPS = BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_WHITE)
        .strength(1.2f, 3.0f).sound(SoundType.WOOD);
    private static final BlockBehaviour.Properties ASHLAR_PROPS = BlockBehaviour.Properties.of().mapColor(MapColor.STONE)
        .strength(1.8f, 6.0f).sound(SoundType.STONE).requiresCorrectToolForDrops();

    public static final DeferredBlock<Block> THATCH = block("thatch", Block::new, THATCH_PROPS);
    public static final DeferredBlock<StairBlock> THATCH_STAIRS = block("thatch_stairs",
        p -> new StairBlock(THATCH.get().defaultBlockState(), p), THATCH_PROPS);
    public static final DeferredBlock<SlabBlock> THATCH_SLAB = block("thatch_slab", SlabBlock::new, THATCH_PROPS);
    public static final DeferredBlock<Block> TIMBER_FRAME = block("timber_frame", Block::new, FRAME_PROPS);
    public static final DeferredBlock<Block> TIMBER_FRAME_CROSS = block("timber_frame_cross", Block::new, FRAME_PROPS);
    public static final DeferredBlock<Block> TIMBER_FRAME_POST = block("timber_frame_post", Block::new, FRAME_PROPS);
    public static final DeferredBlock<Block> PLYWOOD = block("plywood", Block::new, PLYWOOD_PROPS);
    public static final DeferredBlock<StairBlock> PLYWOOD_STAIRS = block("plywood_stairs",
        p -> new StairBlock(PLYWOOD.get().defaultBlockState(), p), PLYWOOD_PROPS);
    public static final DeferredBlock<SlabBlock> PLYWOOD_SLAB = block("plywood_slab", SlabBlock::new, PLYWOOD_PROPS);
    public static final DeferredBlock<Block> ASHLAR = block("ashlar", Block::new, ASHLAR_PROPS);
    public static final DeferredBlock<StairBlock> ASHLAR_STAIRS = block("ashlar_stairs",
        p -> new StairBlock(ASHLAR.get().defaultBlockState(), p), ASHLAR_PROPS);
    public static final DeferredBlock<SlabBlock> ASHLAR_SLAB = block("ashlar_slab", SlabBlock::new, ASHLAR_PROPS);
    public static final DeferredBlock<Block> ASHLAR_BRICKS = block("ashlar_bricks", Block::new, ASHLAR_PROPS);
    public static final DeferredBlock<StairBlock> ASHLAR_BRICK_STAIRS = block("ashlar_brick_stairs",
        p -> new StairBlock(ASHLAR_BRICKS.get().defaultBlockState(), p), ASHLAR_PROPS);
    public static final DeferredBlock<SlabBlock> ASHLAR_BRICK_SLAB = block("ashlar_brick_slab", SlabBlock::new, ASHLAR_PROPS);

    static {
        WorkshopMachines.armPoint("wood_chipper", WOOD_CHIPPER.block());
        WorkshopMachines.armPoint("planer", PLANER.block());
        WorkshopMachines.armPoint("coopers_bench", COOPERS_BENCH.block());
        WorkshopMachines.armPoint("stone_dresser", STONE_DRESSER.block());
    }

    private Woodworks() {}

    private static <T extends Block> DeferredBlock<T> block(String id, Function<BlockBehaviour.Properties, T> factory,
                                                            BlockBehaviour.Properties properties) {
        DeferredBlock<T> block = CreateEvenMoreRecipes.BLOCKS.registerBlock(id, factory, properties);
        BLOCK_ITEMS.add(CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(block));
        return block;
    }

    /** Called from {@code Frontier2.init()}: loading the class registers everything above. */
    public static void init() {}

    /** From {@code Frontier2.register}, on the mod bus: the Display Source. */
    public static void register(IEventBus modEventBus) {
        DISPLAY_SOURCES.register(modEventBus);
    }

    /** In {@code commonSetup}'s {@code enqueueWork}: stress, Display Sources, thatch burns. */
    public static void commonSetup() {
        WorkshopMachines.stress(WOOD_CHIPPER.block(), ChipperBlockEntity.STRESS_IMPACT, false);
        WorkshopMachines.stress(PLANER.block(), PlanerBlockEntity.STRESS_IMPACT, false);
        WorkshopMachines.stress(COOPERS_BENCH.block(), CoopersBenchBlockEntity.STRESS_IMPACT, false);
        WorkshopMachines.stress(STONE_DRESSER.block(), StoneDresserBlockEntity.STRESS_IMPACT, false);
        for (Machine<?, ?> m : List.of(WOOD_CHIPPER, PLANER, COOPERS_BENCH, STONE_DRESSER))
            DisplaySource.BY_BLOCK.add(m.block().get(), Workshop.MACHINE_DISPLAY_SOURCE.get());
        DisplaySource.BY_BLOCK.add(WOODEN_BARREL.get(), BARREL_DISPLAY_SOURCE.get());
        FireBlock fire = (FireBlock) Blocks.FIRE;
        for (Block thatch : List.of(THATCH.get(), THATCH_STAIRS.get(), THATCH_SLAB.get()))
            fire.setFlammable(thatch, 60, 100);
        for (Block wood : List.of(PLYWOOD.get(), PLYWOOD_STAIRS.get(), PLYWOOD_SLAB.get(), TIMBER_FRAME.get(), TIMBER_FRAME_CROSS.get(),
            TIMBER_FRAME_POST.get()))
            fire.setFlammable(wood, 5, 20);
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        WorkshopMachineBlockEntity.registerCapabilities(event, WOOD_CHIPPER.type().get());
        WorkshopMachineBlockEntity.registerCapabilities(event, PLANER.type().get());
        WorkshopMachineBlockEntity.registerCapabilities(event, COOPERS_BENCH.type().get());
        WorkshopMachineBlockEntity.registerCapabilities(event, STONE_DRESSER.type().get());
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, WOODEN_BARREL_BE.get(), (be, side) -> be.tank());
    }

    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        items.add(WOOD_CHIPPER.stack());
        items.add(PLANER.stack());
        items.add(COOPERS_BENCH.stack());
        items.add(STONE_DRESSER.stack());
        items.add(WOODEN_BARREL_ITEM.toStack());
        for (DeferredItem<Item> item : List.of(WOOD_CHIPS, CHIP_BRIQUETTE, VENEER, GLUED_VENEER, PLYWOOD_SHEET, BARREL_STAVE, IRON_HOOP))
            items.add(item.toStack());
        for (DeferredItem<BlockItem> item : BLOCK_ITEMS)
            items.add(item.toStack());
        return items;
    }
}
