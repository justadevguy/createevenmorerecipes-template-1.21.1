package com.more_recipes.even_more_recipes.postal;

import static com.more_recipes.even_more_recipes.CreateEvenMoreRecipes.BLOCKS;
import static com.more_recipes.even_more_recipes.CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES;
import static com.more_recipes.even_more_recipes.CreateEvenMoreRecipes.ITEMS;

import java.util.List;
import java.util.UUID;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.advanced_logistics.TooltipBlockItem;
import com.more_recipes.even_more_recipes.postal.shop.OrderLecternBlock;
import com.more_recipes.even_more_recipes.postal.shop.OrderLecternBlockEntity;
import com.more_recipes.even_more_recipes.postal.shop.PriceBoardBlock;
import com.more_recipes.even_more_recipes.postal.shop.PriceBoardBlockEntity;
import com.more_recipes.even_more_recipes.postal.shop.ReceiptData;
import com.more_recipes.even_more_recipes.postal.shop.ReceiptItem;
import com.more_recipes.even_more_recipes.postal.shop.ShopBlock;
import com.more_recipes.even_more_recipes.postal.shop.ShopBlockEntity;
import com.more_recipes.even_more_recipes.postal.shop.ShopDisplaySource;
import com.more_recipes.even_more_recipes.postal.shop.StockCatalogItem;
import com.more_recipes.even_more_recipes.postal.shop.TillBlock;
import com.more_recipes.even_more_recipes.postal.shop.TillBlockEntity;
import com.more_recipes.even_more_recipes.postal.shop.TillDisplaySource;
import com.more_recipes.even_more_recipes.postal.shop.TunedBlockItem;
import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.api.registry.CreateRegistries;

import net.minecraft.core.UUIDUtil;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Vanilla+ Logistics, chat 4, Shops + orders: Shop Counter, Vending Machine, Price Board, Order Lectern, Stock Catalog, Till and
 * Receipt. Notes: {@code guide/systems/postal.md}. Called from {@link Postal}.
 */
public final class PostalShops {

    public static final DeferredRegister<DisplaySource> DISPLAY_SOURCES =
        DeferredRegister.create(CreateRegistries.DISPLAY_SOURCE, CreateEvenMoreRecipes.MODID);

    /** The network a Stock Catalog was written from. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<UUID>> CATALOG_NETWORK =
        Postal.COMPONENTS.registerComponentType("postal_catalog_network", b -> b
            .persistent(UUIDUtil.CODEC).networkSynchronized(UUIDUtil.STREAM_CODEC));

    /** The sale a Receipt records. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<ReceiptData>> RECEIPT_DATA =
        Postal.COMPONENTS.registerComponentType("postal_receipt", b -> b
            .persistent(ReceiptData.CODEC).networkSynchronized(ReceiptData.STREAM_CODEC));

    public static final DeferredHolder<DisplaySource, ShopDisplaySource> SHOP_DISPLAY_SOURCE =
        DISPLAY_SOURCES.register("shop", ShopDisplaySource::new);
    public static final DeferredHolder<DisplaySource, TillDisplaySource> TILL_DISPLAY_SOURCE =
        DISPLAY_SOURCES.register("till", TillDisplaySource::new);

    // Shop Counter
    public static final DeferredBlock<ShopBlock> SHOP_COUNTER = BLOCKS.registerBlock("shop_counter", props -> new ShopBlock(props, false),
        BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(2.0F, 4.0F).sound(SoundType.WOOD).noOcclusion());
    public static final DeferredItem<TooltipBlockItem> SHOP_COUNTER_ITEM = ITEMS.registerItem("shop_counter",
        props -> new TooltipBlockItem(SHOP_COUNTER.get(), props));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ShopBlockEntity>> SHOP_COUNTER_BE =
        BLOCK_ENTITY_TYPES.register("shop_counter", () -> BlockEntityType.Builder.of(
            (pos, state) -> new ShopBlockEntity(PostalShops.SHOP_COUNTER_BE.get(), pos, state), SHOP_COUNTER.get()).build(null));

    // Vending Machine (tuned block item: use it on a Stock Link before placing)
    public static final DeferredBlock<ShopBlock> VENDING_MACHINE = BLOCKS.registerBlock("vending_machine", props -> new ShopBlock(props, true),
        BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_RED).strength(3.0F, 6.0F).sound(SoundType.METAL).requiresCorrectToolForDrops());
    public static final DeferredItem<TunedBlockItem> VENDING_MACHINE_ITEM = ITEMS.registerItem("vending_machine",
        props -> new TunedBlockItem(VENDING_MACHINE.get(), props));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ShopBlockEntity>> VENDING_MACHINE_BE =
        BLOCK_ENTITY_TYPES.register("vending_machine", () -> BlockEntityType.Builder.of(
            (pos, state) -> new ShopBlockEntity(PostalShops.VENDING_MACHINE_BE.get(), pos, state), VENDING_MACHINE.get()).build(null));

    // Price Board
    public static final DeferredBlock<PriceBoardBlock> PRICE_BOARD = BLOCKS.registerBlock("price_board", PriceBoardBlock::new,
        BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(1.0F).sound(SoundType.WOOD).noOcclusion().noCollission());
    public static final DeferredItem<TooltipBlockItem> PRICE_BOARD_ITEM = ITEMS.registerItem("price_board",
        props -> new TooltipBlockItem(PRICE_BOARD.get(), props));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PriceBoardBlockEntity>> PRICE_BOARD_BE =
        BLOCK_ENTITY_TYPES.register("price_board", () -> BlockEntityType.Builder.of(
            (pos, state) -> new PriceBoardBlockEntity(PostalShops.PRICE_BOARD_BE.get(), pos, state), PRICE_BOARD.get()).build(null));

    // Order Lectern (tuned block item)
    public static final DeferredBlock<OrderLecternBlock> ORDER_LECTERN = BLOCKS.registerBlock("order_lectern", OrderLecternBlock::new,
        BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(2.0F, 3.0F).sound(SoundType.WOOD).noOcclusion());
    public static final DeferredItem<TunedBlockItem> ORDER_LECTERN_ITEM = ITEMS.registerItem("order_lectern",
        props -> new TunedBlockItem(ORDER_LECTERN.get(), props));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<OrderLecternBlockEntity>> ORDER_LECTERN_BE =
        BLOCK_ENTITY_TYPES.register("order_lectern", () -> BlockEntityType.Builder.of(
            (pos, state) -> new OrderLecternBlockEntity(PostalShops.ORDER_LECTERN_BE.get(), pos, state), ORDER_LECTERN.get()).build(null));

    // Till
    public static final DeferredBlock<TillBlock> TILL = BLOCKS.registerBlock("till", TillBlock::new,
        BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(2.0F, 4.0F).sound(SoundType.METAL).noOcclusion().requiresCorrectToolForDrops());
    public static final DeferredItem<TooltipBlockItem> TILL_ITEM = ITEMS.registerItem("till",
        props -> new TooltipBlockItem(TILL.get(), props));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TillBlockEntity>> TILL_BE =
        BLOCK_ENTITY_TYPES.register("till", () -> BlockEntityType.Builder.of(
            (pos, state) -> new TillBlockEntity(PostalShops.TILL_BE.get(), pos, state), TILL.get()).build(null));

    // Items
    public static final DeferredItem<StockCatalogItem> STOCK_CATALOG = ITEMS.registerItem("stock_catalog",
        props -> new StockCatalogItem(props.stacksTo(1)));
    public static final DeferredItem<ReceiptItem> RECEIPT = ITEMS.registerItem("receipt", props -> new ReceiptItem(props.stacksTo(16)));

    private PostalShops() {}

    /** Called from {@link Postal#register}, before the component register: loading this class adds the entries above. */
    static void register(IEventBus modEventBus) {
        DISPLAY_SOURCES.register(modEventBus);
    }

    /** Common setup, inside {@code enqueueWork}: Display Sources by block. */
    public static void commonSetup() {
        DisplaySource.BY_BLOCK.add(SHOP_COUNTER.get(), SHOP_DISPLAY_SOURCE.get());
        DisplaySource.BY_BLOCK.add(VENDING_MACHINE.get(), SHOP_DISPLAY_SOURCE.get());
        DisplaySource.BY_BLOCK.add(PRICE_BOARD.get(), SHOP_DISPLAY_SOURCE.get());
        DisplaySource.BY_BLOCK.add(TILL.get(), TILL_DISPLAY_SOURCE.get());
    }

    static void registerCapabilities(RegisterCapabilitiesEvent event) {
        ShopBlockEntity.registerCapabilities(event, SHOP_COUNTER_BE.get());
        ShopBlockEntity.registerCapabilities(event, VENDING_MACHINE_BE.get());
        TillBlockEntity.registerCapabilities(event, TILL_BE.get());
    }

    static List<DeferredItem<? extends Item>> tabItems() {
        return List.of(SHOP_COUNTER_ITEM, VENDING_MACHINE_ITEM, PRICE_BOARD_ITEM, TILL_ITEM, ORDER_LECTERN_ITEM, STOCK_CATALOG, RECEIPT);
    }
}
