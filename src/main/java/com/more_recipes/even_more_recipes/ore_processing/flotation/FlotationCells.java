package com.more_recipes.even_more_recipes.ore_processing.flotation;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.api.registry.CreateRegistries;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.SoundType;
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

/** Registration of the Flotation Cell and the Compressed Flotation Cell (see {@link FlotationCellBlockEntity}). */
public final class FlotationCells {

    public static final DeferredBlock<FlotationCellBlock> FLOTATION_CELL = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "flotation_cell", props -> new FlotationCellBlock(props, false), properties(MapColor.COLOR_ORANGE));
    public static final DeferredItem<BlockItem> FLOTATION_CELL_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(FLOTATION_CELL);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FlotationCellBlockEntity>> FLOTATION_CELL_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("flotation_cell", () -> BlockEntityType.Builder.of(
            (pos, state) -> new FlotationCellBlockEntity(FlotationCells.FLOTATION_CELL_BE.get(), pos, state, false),
            FLOTATION_CELL.get()).build(null));

    public static final DeferredBlock<FlotationCellBlock> COMPRESSED_FLOTATION_CELL = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "compressed_flotation_cell", props -> new FlotationCellBlock(props, true), properties(MapColor.COLOR_RED));
    public static final DeferredItem<BlockItem> COMPRESSED_FLOTATION_CELL_ITEM =
        CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(COMPRESSED_FLOTATION_CELL);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FlotationCellBlockEntity>> COMPRESSED_FLOTATION_CELL_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("compressed_flotation_cell", () -> BlockEntityType.Builder.of(
            (pos, state) -> new FlotationCellBlockEntity(FlotationCells.COMPRESSED_FLOTATION_CELL_BE.get(), pos, state, true),
            COMPRESSED_FLOTATION_CELL.get()).build(null));

    public static final DeferredRegister<DisplaySource> DISPLAY_SOURCES =
        DeferredRegister.create(CreateRegistries.DISPLAY_SOURCE, CreateEvenMoreRecipes.MODID);
    /** One source for both cells: a Display Link on either shows its status and tanks. */
    public static final DeferredHolder<DisplaySource, FlotationDisplaySource> DISPLAY_SOURCE =
        DISPLAY_SOURCES.register("flotation_cell", FlotationDisplaySource::new);

    private FlotationCells() {}

    private static BlockBehaviour.Properties properties(MapColor colour) {
        // noOcclusion: the side panels are glass, so neighbours must still draw their faces against it. The shape
        // stays a full block: a fan's air current stops at it.
        return BlockBehaviour.Properties.of().mapColor(colour).strength(3.5f, 6f).sound(SoundType.METAL).noOcclusion();
    }

    /** Called from {@code Refinery.init()}: loading the class adds the blocks, items and block entities. */
    public static void init() {}

    /** Called from the mod constructor: registers the Display Source. */
    public static void register(IEventBus modEventBus) {
        DISPLAY_SOURCES.register(modEventBus);
    }

    /** In {@code commonSetup}'s {@code enqueueWork}: binds the Display Source (the cells have no stress). */
    public static void commonSetup() {
        DisplaySource.BY_BLOCK.add(FLOTATION_CELL.get(), DISPLAY_SOURCE.get());
        DisplaySource.BY_BLOCK.add(COMPRESSED_FLOTATION_CELL.get(), DISPLAY_SOURCE.get());
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        for (BlockEntityType<FlotationCellBlockEntity> type : List.of(FLOTATION_CELL_BE.get(), COMPRESSED_FLOTATION_CELL_BE.get())) {
            event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, type, (be, side) -> be.fluidHandler());
            event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, type, (be, side) -> be.itemHandler());
        }
    }

    public static List<ItemStack> tabItems() {
        return List.of(FLOTATION_CELL_ITEM.toStack(), COMPRESSED_FLOTATION_CELL_ITEM.toStack());
    }
}
