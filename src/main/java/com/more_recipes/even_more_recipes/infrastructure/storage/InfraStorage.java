package com.more_recipes.even_more_recipes.infrastructure.storage;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.api.contraption.storage.fluid.MountedFluidStorageType;
import com.simibubi.create.api.contraption.storage.item.MountedItemStorageType;
import com.simibubi.create.api.registry.CreateRegistries;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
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

/**
 * Infrastructure stage I7: the Steel Drum (8000 mB fluid barrel that keeps its fluid on the item) and the Steel Silo (a
 * vertical multiblock item store, 1x1 to 3x3 wide and up to 24 tall, with a bottom outlet). See
 * {@code guide/systems/infrastructure.md}.
 */
public final class InfraStorage {

    private static final BlockBehaviour.Properties METAL = BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK)
        .mapColor(MapColor.COLOR_GRAY).sound(SoundType.NETHERITE_BLOCK).strength(4.0f, 6.0f).requiresCorrectToolForDrops();

    public static final DeferredBlock<SteelDrumBlock> STEEL_DRUM = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "steel_drum", SteelDrumBlock::new, METAL.noOcclusion());
    public static final DeferredItem<SteelDrumItem> STEEL_DRUM_ITEM = CreateEvenMoreRecipes.ITEMS.registerItem(
        "steel_drum", p -> new SteelDrumItem(STEEL_DRUM.get(), p));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SteelDrumBlockEntity>> STEEL_DRUM_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("steel_drum", () -> BlockEntityType.Builder.of(
            (pos, state) -> new SteelDrumBlockEntity(InfraStorage.STEEL_DRUM_BE.get(), pos, state),
            STEEL_DRUM.get()).build(null));

    public static final DeferredBlock<SteelSiloBlock> STEEL_SILO = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "steel_silo", SteelSiloBlock::new, METAL);
    public static final DeferredItem<SteelSiloItem> STEEL_SILO_ITEM = CreateEvenMoreRecipes.ITEMS.registerItem(
        "steel_silo", p -> new SteelSiloItem(STEEL_SILO.get(), p));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SteelSiloBlockEntity>> STEEL_SILO_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("steel_silo", () -> BlockEntityType.Builder.of(
            (pos, state) -> new SteelSiloBlockEntity(InfraStorage.STEEL_SILO_BE.get(), pos, state),
            STEEL_SILO.get()).build(null));

    public static final DeferredRegister<DisplaySource> DISPLAY_SOURCES =
        DeferredRegister.create(CreateRegistries.DISPLAY_SOURCE, CreateEvenMoreRecipes.MODID);
    public static final DeferredHolder<DisplaySource, SteelDrumDisplaySource> DRUM_DISPLAY_SOURCE =
        DISPLAY_SOURCES.register("steel_drum", SteelDrumDisplaySource::new);
    public static final DeferredHolder<DisplaySource, SteelSiloDisplaySource> SILO_DISPLAY_SOURCE =
        DISPLAY_SOURCES.register("steel_silo", SteelSiloDisplaySource::new);

    /** Create 6 keeps mounted storage types in registries of its own. */
    public static final DeferredRegister<MountedFluidStorageType<?>> MOUNTED_FLUID_TYPES =
        DeferredRegister.create(CreateRegistries.MOUNTED_FLUID_STORAGE_TYPE, CreateEvenMoreRecipes.MODID);
    public static final DeferredRegister<MountedItemStorageType<?>> MOUNTED_ITEM_TYPES =
        DeferredRegister.create(CreateRegistries.MOUNTED_ITEM_STORAGE_TYPE, CreateEvenMoreRecipes.MODID);
    public static final DeferredHolder<MountedFluidStorageType<?>, DrumMountedStorageType> DRUM_MOUNTED =
        MOUNTED_FLUID_TYPES.register("steel_drum", DrumMountedStorageType::new);
    public static final DeferredHolder<MountedItemStorageType<?>, SiloMountedStorageType> SILO_MOUNTED =
        MOUNTED_ITEM_TYPES.register("steel_silo", SiloMountedStorageType::new);

    private InfraStorage() {}

    /** Loading the class adds the blocks, items and block entity types to our registers. */
    public static void init() {}

    public static void register(IEventBus modEventBus) {
        DISPLAY_SOURCES.register(modEventBus);
        MOUNTED_FLUID_TYPES.register(modEventBus);
        MOUNTED_ITEM_TYPES.register(modEventBus);
    }

    /** Common setup, inside {@code enqueueWork}. */
    public static void commonSetup() {
        DisplaySource.BY_BLOCK.add(STEEL_DRUM.get(), DRUM_DISPLAY_SOURCE.get());
        DisplaySource.BY_BLOCK.add(STEEL_SILO.get(), SILO_DISPLAY_SOURCE.get());
        MountedFluidStorageType.REGISTRY.register(STEEL_DRUM.get(), DRUM_MOUNTED.get());
        MountedItemStorageType.REGISTRY.register(STEEL_SILO.get(), SILO_MOUNTED.get());
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, STEEL_DRUM_BE.get(), (be, side) -> be.tank());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, STEEL_SILO_BE.get(), (be, side) -> be.itemHandler());
    }

    public static void tabItems(List<ItemStack> items) {
        items.add(new ItemStack(STEEL_DRUM_ITEM.get()));
        items.add(new ItemStack(STEEL_SILO_ITEM.get()));
    }
}
