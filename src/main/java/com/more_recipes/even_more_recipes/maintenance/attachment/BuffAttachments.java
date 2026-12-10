package com.more_recipes.even_more_recipes.maintenance.attachment;

import java.util.ArrayList;
import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.maintenance.BuffChannel;
import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.api.registry.CreateRegistries;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.shapes.Shapes;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Maintenance attachments (one shared block entity class, {@link BuffAttachmentBlockEntity}): Coolant Jacket and
 * Compressed Coolant Jacket (B1, Cooling); Cutting Fluid Nozzle and Compressed Cutting Fluid Nozzle (B3); Oxygen Lance
 * and Compressed Oxygen Lance (B12, Fuel Economy on heaters). Hooked into {@code Maintenance} with one line per method.
 */
public final class BuffAttachments {

    // ---- B1 Cooling -----------------------------------------------------------------------------------------------
    public static final DeferredBlock<BuffAttachmentBlock> COOLANT_JACKET = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "coolant_jacket", props -> new BuffAttachmentBlock(props, Shapes.or(Block.box(1, 0, 1, 15, 3, 15),
            Block.box(6, 3, 6, 10, 6, 10)), () -> BuffAttachments.COOLANT_JACKET_BE.get()),
        BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).sound(SoundType.COPPER).strength(1.5f, 6.0f)
            .noOcclusion());
    public static final DeferredItem<BlockItem> COOLANT_JACKET_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(COOLANT_JACKET);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BuffAttachmentBlockEntity>> COOLANT_JACKET_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("coolant_jacket", () -> BlockEntityType.Builder.of(
            (pos, state) -> new BuffAttachmentBlockEntity(BuffAttachments.COOLANT_JACKET_BE.get(), pos, state,
                BuffChannel.COOLING, false), COOLANT_JACKET.get()).build(null));

    public static final DeferredBlock<CompressedBuffAttachmentBlock> COMPRESSED_COOLANT_JACKET =
        CreateEvenMoreRecipes.BLOCKS.registerBlock("compressed_coolant_jacket",
            props -> new CompressedBuffAttachmentBlock(props, () -> BuffAttachments.COMPRESSED_COOLANT_JACKET_BE.get()),
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).sound(SoundType.METAL).strength(3.0f, 6.0f));
    public static final DeferredItem<BlockItem> COMPRESSED_COOLANT_JACKET_ITEM =
        CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(COMPRESSED_COOLANT_JACKET);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BuffAttachmentBlockEntity>> COMPRESSED_COOLANT_JACKET_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("compressed_coolant_jacket", () -> BlockEntityType.Builder.of(
            (pos, state) -> new BuffAttachmentBlockEntity(BuffAttachments.COMPRESSED_COOLANT_JACKET_BE.get(), pos, state,
                BuffChannel.COOLING, true), COMPRESSED_COOLANT_JACKET.get()).build(null));

    // ---- B3 Cutting Fluid -----------------------------------------------------------------------------------------
    public static final DeferredBlock<BuffAttachmentBlock> CUTTING_FLUID_NOZZLE = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "cutting_fluid_nozzle", props -> new BuffAttachmentBlock(props, Shapes.or(Block.box(3, 0, 3, 13, 2, 13),
            Block.box(5, 2, 5, 11, 7, 11), Block.box(7, 7, 7, 9, 11, 9)),
            () -> BuffAttachments.CUTTING_FLUID_NOZZLE_BE.get()),
        BlockBehaviour.Properties.of().mapColor(MapColor.METAL).sound(SoundType.COPPER).strength(1.5f, 6.0f)
            .noOcclusion());
    public static final DeferredItem<BlockItem> CUTTING_FLUID_NOZZLE_ITEM =
        CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(CUTTING_FLUID_NOZZLE);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BuffAttachmentBlockEntity>> CUTTING_FLUID_NOZZLE_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("cutting_fluid_nozzle", () -> BlockEntityType.Builder.of(
            (pos, state) -> new BuffAttachmentBlockEntity(BuffAttachments.CUTTING_FLUID_NOZZLE_BE.get(), pos, state,
                BuffChannel.CUTTING, false), CUTTING_FLUID_NOZZLE.get()).build(null));

    public static final DeferredBlock<CompressedBuffAttachmentBlock> COMPRESSED_CUTTING_FLUID_NOZZLE =
        CreateEvenMoreRecipes.BLOCKS.registerBlock("compressed_cutting_fluid_nozzle",
            props -> new CompressedBuffAttachmentBlock(props, () -> BuffAttachments.COMPRESSED_CUTTING_FLUID_NOZZLE_BE.get()),
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).sound(SoundType.METAL).strength(3.0f, 6.0f));
    public static final DeferredItem<BlockItem> COMPRESSED_CUTTING_FLUID_NOZZLE_ITEM =
        CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(COMPRESSED_CUTTING_FLUID_NOZZLE);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BuffAttachmentBlockEntity>> COMPRESSED_CUTTING_FLUID_NOZZLE_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("compressed_cutting_fluid_nozzle", () -> BlockEntityType.Builder.of(
            (pos, state) -> new BuffAttachmentBlockEntity(BuffAttachments.COMPRESSED_CUTTING_FLUID_NOZZLE_BE.get(), pos,
                state, BuffChannel.CUTTING, true), COMPRESSED_CUTTING_FLUID_NOZZLE.get()).build(null));

    // ---- B12 Oxygen Lance (Fuel Economy on heaters) ------------------------------------------------------------------
    public static final DeferredBlock<BuffAttachmentBlock> OXYGEN_LANCE = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "oxygen_lance", props -> new BuffAttachmentBlock(props, Shapes.or(Block.box(4, 0, 4, 12, 2, 12),
            Block.box(6, 2, 6, 10, 9, 10), Block.box(7, 9, 7, 9, 13, 9)),
            () -> BuffAttachments.OXYGEN_LANCE_BE.get()),
        BlockBehaviour.Properties.of().mapColor(MapColor.METAL).sound(SoundType.METAL).strength(1.5f, 6.0f)
            .noOcclusion());
    public static final DeferredItem<BlockItem> OXYGEN_LANCE_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(OXYGEN_LANCE);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BuffAttachmentBlockEntity>> OXYGEN_LANCE_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("oxygen_lance", () -> BlockEntityType.Builder.of(
            (pos, state) -> new BuffAttachmentBlockEntity(BuffAttachments.OXYGEN_LANCE_BE.get(), pos, state,
                BuffChannel.FUEL, false), OXYGEN_LANCE.get()).build(null));

    public static final DeferredBlock<CompressedBuffAttachmentBlock> COMPRESSED_OXYGEN_LANCE =
        CreateEvenMoreRecipes.BLOCKS.registerBlock("compressed_oxygen_lance",
            props -> new CompressedBuffAttachmentBlock(props, () -> BuffAttachments.COMPRESSED_OXYGEN_LANCE_BE.get()),
            BlockBehaviour.Properties.of().mapColor(MapColor.METAL).sound(SoundType.METAL).strength(3.0f, 6.0f));
    public static final DeferredItem<BlockItem> COMPRESSED_OXYGEN_LANCE_ITEM =
        CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(COMPRESSED_OXYGEN_LANCE);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BuffAttachmentBlockEntity>> COMPRESSED_OXYGEN_LANCE_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("compressed_oxygen_lance", () -> BlockEntityType.Builder.of(
            (pos, state) -> new BuffAttachmentBlockEntity(BuffAttachments.COMPRESSED_OXYGEN_LANCE_BE.get(), pos,
                state, BuffChannel.FUEL, true), COMPRESSED_OXYGEN_LANCE.get()).build(null));

    public static final DeferredRegister<DisplaySource> DISPLAY_SOURCES =
        DeferredRegister.create(CreateRegistries.DISPLAY_SOURCE, CreateEvenMoreRecipes.MODID);
    public static final DeferredHolder<DisplaySource, BuffAttachmentDisplaySource> DISPLAY_SOURCE =
        DISPLAY_SOURCES.register("buff_attachment", BuffAttachmentDisplaySource::new);

    private BuffAttachments() {}

    public static void init() {}

    public static void register(IEventBus modEventBus) {
        DISPLAY_SOURCES.register(modEventBus);
    }

    /** Every attachment block, for the Display Source and capabilities. */
    private static List<Block> blocks() {
        return List.of(COOLANT_JACKET.get(), COMPRESSED_COOLANT_JACKET.get(), CUTTING_FLUID_NOZZLE.get(),
            COMPRESSED_CUTTING_FLUID_NOZZLE.get(), OXYGEN_LANCE.get(), COMPRESSED_OXYGEN_LANCE.get());
    }

    private static List<BlockEntityType<BuffAttachmentBlockEntity>> types() {
        return List.of(COOLANT_JACKET_BE.get(), COMPRESSED_COOLANT_JACKET_BE.get(), CUTTING_FLUID_NOZZLE_BE.get(),
            COMPRESSED_CUTTING_FLUID_NOZZLE_BE.get(), OXYGEN_LANCE_BE.get(), COMPRESSED_OXYGEN_LANCE_BE.get());
    }

    public static void commonSetup() {
        for (Block block : blocks())
            DisplaySource.BY_BLOCK.add(block, DISPLAY_SOURCE.get());
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        for (BlockEntityType<BuffAttachmentBlockEntity> type : types())
            event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, type, (be, side) -> be.fluidHandler(side));
    }

    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        items.add(COOLANT_JACKET_ITEM.toStack());
        items.add(COMPRESSED_COOLANT_JACKET_ITEM.toStack());
        items.add(CUTTING_FLUID_NOZZLE_ITEM.toStack());
        items.add(COMPRESSED_CUTTING_FLUID_NOZZLE_ITEM.toStack());
        items.add(OXYGEN_LANCE_ITEM.toStack());
        items.add(COMPRESSED_OXYGEN_LANCE_ITEM.toStack());
        return items;
    }

    @SuppressWarnings("unchecked")
    static <T extends BlockEntity> @Nullable BlockEntityTicker<T> ticker(Level level, BlockEntityType<T> type,
                                                                        BlockEntityType<BuffAttachmentBlockEntity> expected) {
        return level.isClientSide || type != expected ? null
            : (lvl, pos, state, be) -> ((BuffAttachmentBlockEntity) be).serverTick();
    }
}
