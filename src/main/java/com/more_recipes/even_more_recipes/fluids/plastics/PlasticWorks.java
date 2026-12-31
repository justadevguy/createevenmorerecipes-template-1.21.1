package com.more_recipes.even_more_recipes.fluids.plastics;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.Machine;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopRecipeType;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.TransparentBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Oil Expansion chat 8, plastics: the Blow Moulder, Film Blower, Thermoformer and Plastics Recycler, film goods,
 * thermoformed blocks and foam board. See {@code guide/systems/oil-expansion.md}.
 */
public final class PlasticWorks {

    public static final WorkshopRecipeType BLOW_MOULDING = WorkshopRecipeType.create("blow_moulding", BlowMoulding::new);
    public static final WorkshopRecipeType FILM_BLOWING = WorkshopRecipeType.create("film_blowing", FilmBlowing::new);
    public static final WorkshopRecipeType THERMOFORMING = WorkshopRecipeType.create("thermoforming", Thermoforming::new);
    public static final WorkshopRecipeType RECYCLING = WorkshopRecipeType.create("plastics_recycling", PlasticsRecycling::new);

    private static DeferredItem<Item> simple(String id) {
        return CreateEvenMoreRecipes.ITEMS.registerSimpleItem(id);
    }

    public static final DeferredItem<Item> PLASTIC_BOTTLE = simple("plastic_bottle");
    public static final DeferredItem<Item> PLASTIC_CAN = simple("plastic_can");
    public static final DeferredItem<Item> PLASTIC_DRUM = simple("plastic_drum");
    public static final DeferredItem<Item> POLYTHENE_FILM = simple("polythene_film");
    public static final DeferredItem<Item> ACRYLIC_TRAY = simple("acrylic_tray");
    public static final DeferredItem<Item> FOAM_BOARD = simple("foam_board");
    public static final DeferredItem<Item> PLASTIC_REGRIND = simple("plastic_regrind");

    private static final List<DeferredItem<BlockItem>> BLOCK_ITEMS = new ArrayList<>();

    private static <B extends Block> DeferredBlock<B> decor(String id, java.util.function.Function<BlockBehaviour.Properties, B> factory,
                                                            MapColor colour, SoundType sound, boolean solid) {
        BlockBehaviour.Properties properties = BlockBehaviour.Properties.of().mapColor(colour).strength(1f).sound(sound);
        if (!solid)
            properties.noOcclusion().isViewBlocking((s, l, p) -> false);
        DeferredBlock<B> block = CreateEvenMoreRecipes.BLOCKS.registerBlock(id, factory, properties);
        BLOCK_ITEMS.add(CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(block));
        return block;
    }

    public static final DeferredBlock<TransparentBlock> GREENHOUSE_SHEETING =
        decor("greenhouse_sheeting", TransparentBlock::new, MapColor.NONE, SoundType.WOOL, false);
    public static final DeferredBlock<ShapedDecorBlock> ACRYLIC_DOME = decor("acrylic_dome",
        p -> new ShapedDecorBlock(p, Block.box(1, 0, 1, 15, 9, 15)), MapColor.NONE, SoundType.GLASS, false);
    public static final DeferredBlock<CurvedWindowBlock> CURVED_WINDOW =
        decor("curved_acrylic_window", CurvedWindowBlock::new, MapColor.NONE, SoundType.GLASS, false);
    public static final DeferredBlock<ShapedDecorBlock> PLANT_CLOCHE = decor("plant_cloche",
        p -> new ShapedDecorBlock(p, Block.box(3, 0, 3, 13, 12, 13)), MapColor.PLANT, SoundType.GLASS, false);
    public static final DeferredBlock<ShapedDecorBlock> CAN_RACK = decor("can_rack",
        p -> new ShapedDecorBlock(p, Block.box(0, 0, 3, 16, 13, 13)), MapColor.WOOD, SoundType.WOOD, false);
    public static final DeferredBlock<ShapedDecorBlock> PONTOON = decor("pontoon",
        p -> new ShapedDecorBlock(p, Block.box(0, 0, 0, 16, 8, 16)), MapColor.COLOR_BLUE, SoundType.WOOD, false);
    public static final DeferredBlock<Block> WRAPPED_FODDER_BALE =
        decor("wrapped_fodder_bale", Block::new, MapColor.COLOR_LIGHT_GREEN, SoundType.GRASS, true);

    private static Machine<PlasticBlock, PlasticBlockEntity> machine(String id, boolean compressed,
            Supplier<BlockEntityType<PlasticBlockEntity>> type, Supplier<WorkshopRecipeType> recipes, MapColor colour) {
        return WorkshopMachines.register(id, p -> new PlasticBlock(p, compressed, type, recipes),
            (t, pos, s) -> new PlasticBlockEntity(t, pos, s, compressed),
            WorkshopMachines.properties(colour).strength(4.0f, 8.0f).sound(SoundType.NETHERITE_BLOCK)
                .requiresCorrectToolForDrops());
    }

    public static final Machine<PlasticBlock, PlasticBlockEntity> BLOW_MOULDER = machine("blow_moulder", false,
        () -> PlasticWorks.BLOW_MOULDER.type().get(), () -> BLOW_MOULDING, MapColor.COLOR_LIGHT_BLUE);
    public static final Machine<PlasticBlock, PlasticBlockEntity> COMPRESSED_BLOW_MOULDER = machine("compressed_blow_moulder", true,
        () -> PlasticWorks.COMPRESSED_BLOW_MOULDER.type().get(), () -> BLOW_MOULDING, MapColor.COLOR_LIGHT_BLUE);
    public static final Machine<PlasticBlock, PlasticBlockEntity> FILM_BLOWER = machine("film_blower", false,
        () -> PlasticWorks.FILM_BLOWER.type().get(), () -> FILM_BLOWING, MapColor.SNOW);
    public static final Machine<PlasticBlock, PlasticBlockEntity> COMPRESSED_FILM_BLOWER = machine("compressed_film_blower", true,
        () -> PlasticWorks.COMPRESSED_FILM_BLOWER.type().get(), () -> FILM_BLOWING, MapColor.SNOW);
    public static final Machine<PlasticBlock, PlasticBlockEntity> THERMOFORMER = machine("thermoformer", false,
        () -> PlasticWorks.THERMOFORMER.type().get(), () -> THERMOFORMING, MapColor.COLOR_ORANGE);
    public static final Machine<PlasticBlock, PlasticBlockEntity> COMPRESSED_THERMOFORMER = machine("compressed_thermoformer", true,
        () -> PlasticWorks.COMPRESSED_THERMOFORMER.type().get(), () -> THERMOFORMING, MapColor.COLOR_ORANGE);
    public static final Machine<PlasticBlock, PlasticBlockEntity> RECYCLER = machine("plastics_recycler", false,
        () -> PlasticWorks.RECYCLER.type().get(), () -> RECYCLING, MapColor.COLOR_GREEN);
    public static final Machine<PlasticBlock, PlasticBlockEntity> COMPRESSED_RECYCLER = machine("compressed_plastics_recycler", true,
        () -> PlasticWorks.COMPRESSED_RECYCLER.type().get(), () -> RECYCLING, MapColor.COLOR_GREEN);

    static {
        for (Machine<PlasticBlock, PlasticBlockEntity> machine : machines())
            WorkshopMachines.armPoint(machine.block().getId().getPath(), machine.block());
    }

    private PlasticWorks() {}

    /** Loading the class adds everything to our registers. */
    public static void init() {}

    public static List<Machine<PlasticBlock, PlasticBlockEntity>> machines() {
        return List.of(BLOW_MOULDER, COMPRESSED_BLOW_MOULDER, FILM_BLOWER, COMPRESSED_FILM_BLOWER, THERMOFORMER, COMPRESSED_THERMOFORMER, RECYCLER, COMPRESSED_RECYCLER);
    }

    public static void commonSetup() {
        for (Machine<PlasticBlock, PlasticBlockEntity> machine : machines())
            WorkshopMachines.stress(machine.block(), PlasticBlockEntity.STRESS,
                machine.block().getId().getPath().startsWith("compressed_"));
    }

    @SuppressWarnings("unchecked")
    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        for (Machine<PlasticBlock, PlasticBlockEntity> machine : machines())
            WorkshopMachineBlockEntity.registerCapabilities(event,
                (BlockEntityType<WorkshopMachineBlockEntity<?>>) (Object) machine.type().get());
    }

    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        machines().forEach(machine -> items.add(machine.stack()));
        for (var item : List.of(PLASTIC_BOTTLE, PLASTIC_CAN, PLASTIC_DRUM, POLYTHENE_FILM, ACRYLIC_TRAY, FOAM_BOARD,
                PLASTIC_REGRIND))
            items.add(item.toStack());
        BLOCK_ITEMS.forEach(item -> items.add(item.toStack()));
        return items;
    }
}
