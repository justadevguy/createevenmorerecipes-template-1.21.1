package com.more_recipes.even_more_recipes.millworks.storage;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.api.contraption.storage.item.MountedItemStorageType;
import com.simibubi.create.api.registry.CreateRegistries;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.items.wrapper.InvWrapper;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Millworks stage M8 Storage: the Strongbox (owner-locked Cast Iron safe), the Shipping Container (54 slots, bare plus
 * 16 painted colours, mountable on contractions), the Pallet Rack (4 stacks shown on its shelves) and the Postbox
 * (named Cast Iron pillar box that mails stacks to other postboxes). See {@code guide/systems/millworks.md}.
 */
public final class MillStorage {

    public static final String[] COLOURS = {"white", "orange", "magenta", "light_blue", "yellow", "lime", "pink", "gray",
        "light_gray", "cyan", "purple", "blue", "brown", "green", "red", "black"};

    /** Shipping Container slots (the info page and tooltips quote it). */
    public static final int CONTAINER_SLOTS = 54;
    /** Pallet Rack slots. */
    public static final int RACK_SLOTS = 4;
    /** Postbox: outgoing, address and incoming slot counts, the send interval, the range and the speed (blocks per tick = 1/4). */
    public static final int POSTBOX_OUT = 9, POSTBOX_IN = 18, POSTBOX_SEND_INTERVAL = 100, POSTBOX_RANGE = 1024;

    private static BlockBehaviour.Properties castIron() {
        return BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK)
        .mapColor(MapColor.COLOR_BLACK).sound(SoundType.NETHERITE_BLOCK).requiresCorrectToolForDrops();
    }

    private static BlockBehaviour.Properties steel() {
        return BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK)
        .mapColor(MapColor.COLOR_GRAY).sound(SoundType.NETHERITE_BLOCK).strength(5.0f, 6.0f).requiresCorrectToolForDrops();
    }

    public static final DeferredBlock<StrongboxBlock> STRONGBOX = CreateEvenMoreRecipes.BLOCKS.registerBlock("strongbox",
        StrongboxBlock::new, castIron().strength(25.0f, 1200.0f));
    public static final DeferredItem<BlockItem> STRONGBOX_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(
        STRONGBOX, new Item.Properties().stacksTo(1));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<StrongboxBlockEntity>> STRONGBOX_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("strongbox", () -> BlockEntityType.Builder.of(
            (pos, state) -> new StrongboxBlockEntity(MillStorage.STRONGBOX_BE.get(), pos, state), STRONGBOX.get()).build(null));

    public static final DeferredBlock<ShippingContainerBlock> SHIPPING_CONTAINER = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "shipping_container", ShippingContainerBlock::new, steel());
    public static final DeferredItem<BlockItem> SHIPPING_CONTAINER_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(
        SHIPPING_CONTAINER);
    /** Colour name to painted container block / item, in dye order. */
    public static final Map<String, DeferredBlock<ShippingContainerBlock>> PAINTED = new LinkedHashMap<>();
    public static final Map<String, DeferredItem<BlockItem>> PAINTED_ITEMS = new LinkedHashMap<>();

    static {
        for (String colour : COLOURS) {
            DeferredBlock<ShippingContainerBlock> block = CreateEvenMoreRecipes.BLOCKS.registerBlock(
                colour + "_shipping_container", ShippingContainerBlock::new, steel());
            PAINTED.put(colour, block);
            PAINTED_ITEMS.put(colour, CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(block));
        }
    }

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ShippingContainerBlockEntity>> CONTAINER_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("shipping_container", () -> BlockEntityType.Builder.of(
            (pos, state) -> new ShippingContainerBlockEntity(MillStorage.CONTAINER_BE.get(), pos, state),
            containerBlocks().stream().map(DeferredBlock::get).toArray(Block[]::new)).build(null));

    public static final DeferredBlock<PalletRackBlock> PALLET_RACK = CreateEvenMoreRecipes.BLOCKS.registerBlock("pallet_rack",
        PalletRackBlock::new, steel().strength(3.0f, 6.0f).noOcclusion());
    public static final DeferredItem<BlockItem> PALLET_RACK_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(PALLET_RACK);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PalletRackBlockEntity>> PALLET_RACK_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("pallet_rack", () -> BlockEntityType.Builder.of(
            (pos, state) -> new PalletRackBlockEntity(MillStorage.PALLET_RACK_BE.get(), pos, state), PALLET_RACK.get()).build(null));

    public static final DeferredBlock<PostboxBlock> POSTBOX = CreateEvenMoreRecipes.BLOCKS.registerBlock("postbox",
        PostboxBlock::new, castIron().strength(5.0f, 6.0f).mapColor(MapColor.COLOR_RED));
    public static final DeferredItem<BlockItem> POSTBOX_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(POSTBOX);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PostboxBlockEntity>> POSTBOX_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("postbox", () -> BlockEntityType.Builder.of(
            (pos, state) -> new PostboxBlockEntity(MillStorage.POSTBOX_BE.get(), pos, state), POSTBOX.get()).build(null));

    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, CreateEvenMoreRecipes.MODID);
    public static final DeferredHolder<MenuType<?>, MenuType<PostboxMenu>> POSTBOX_MENU = MENUS.register("postbox",
        () -> new MenuType<>((id, inv) -> new PostboxMenu(id, inv, new SimpleContainer(PostboxBlockEntity.SLOTS)),
            FeatureFlags.DEFAULT_FLAGS));

    public static final DeferredRegister<DisplaySource> DISPLAY_SOURCES =
        DeferredRegister.create(CreateRegistries.DISPLAY_SOURCE, CreateEvenMoreRecipes.MODID);
    public static final DeferredHolder<DisplaySource, ContainerDisplaySource> CONTAINER_DISPLAY_SOURCE =
        DISPLAY_SOURCES.register("shipping_container", ContainerDisplaySource::new);
    public static final DeferredHolder<DisplaySource, RackDisplaySource> RACK_DISPLAY_SOURCE =
        DISPLAY_SOURCES.register("pallet_rack", RackDisplaySource::new);

    public static final DeferredRegister<MountedItemStorageType<?>> MOUNTED_ITEM_TYPES =
        DeferredRegister.create(CreateRegistries.MOUNTED_ITEM_STORAGE_TYPE, CreateEvenMoreRecipes.MODID);
    public static final DeferredHolder<MountedItemStorageType<?>, ContainerMountedStorageType> CONTAINER_MOUNTED =
        MOUNTED_ITEM_TYPES.register("shipping_container", ContainerMountedStorageType::new);

    private MillStorage() {}

    /** The bare and all 16 painted container blocks. */
    public static List<DeferredBlock<ShippingContainerBlock>> containerBlocks() {
        List<DeferredBlock<ShippingContainerBlock>> all = new ArrayList<>();
        all.add(SHIPPING_CONTAINER);
        all.addAll(PAINTED.values());
        return all;
    }

    /** Loading the class adds the blocks, items and block entity types to our registers. */
    public static void init() {}

    public static void register(IEventBus modEventBus) {
        MENUS.register(modEventBus);
        DISPLAY_SOURCES.register(modEventBus);
        MOUNTED_ITEM_TYPES.register(modEventBus);
    }

    /** Common setup, inside {@code enqueueWork}. */
    public static void commonSetup() {
        for (DeferredBlock<ShippingContainerBlock> block : containerBlocks()) {
            DisplaySource.BY_BLOCK.add(block.get(), CONTAINER_DISPLAY_SOURCE.get());
            MountedItemStorageType.REGISTRY.register(block.get(), CONTAINER_MOUNTED.get());
        }
        DisplaySource.BY_BLOCK.add(PALLET_RACK.get(), RACK_DISPLAY_SOURCE.get());
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, STRONGBOX_BE.get(),
            (be, side) -> be.isUnlocked() ? be.handler() : null);
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, CONTAINER_BE.get(), (be, side) -> be.handler());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, PALLET_RACK_BE.get(), (be, side) -> be.handler());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, POSTBOX_BE.get(), (be, side) -> be.handler());
    }

    public static void tabItems(List<ItemStack> items) {
        items.add(new ItemStack(STRONGBOX_ITEM.get()));
        items.add(new ItemStack(SHIPPING_CONTAINER_ITEM.get()));
        for (DeferredItem<BlockItem> item : PAINTED_ITEMS.values())
            items.add(new ItemStack(item.get()));
        items.add(new ItemStack(PALLET_RACK_ITEM.get()));
        items.add(new ItemStack(POSTBOX_ITEM.get()));
    }

    /** An InvWrapper helper for the block entities. */
    static InvWrapper wrap(SimpleContainer container) {
        return new InvWrapper(container);
    }
}
