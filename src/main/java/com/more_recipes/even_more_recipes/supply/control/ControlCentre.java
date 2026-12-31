package com.more_recipes.even_more_recipes.supply.control;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.api.registry.CreateRegistries;
import com.simibubi.create.content.logistics.packagerLink.LogisticallyLinkedBlockItem;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.List;
import java.util.UUID;

import static com.more_recipes.even_more_recipes.CreateEvenMoreRecipes.BLOCKS;
import static com.more_recipes.even_more_recipes.CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES;
import static com.more_recipes.even_more_recipes.CreateEvenMoreRecipes.ITEMS;

/** Supply Chain control centre: Stock Alarm Panel, Order Scheduler and Network Remote (guide: Control centre). */
public final class ControlCentre {

    private static final DeferredRegister.DataComponents COMPONENTS =
        DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, CreateEvenMoreRecipes.MODID);
    private static final DeferredRegister<DisplaySource> DISPLAY_SOURCES =
        DeferredRegister.create(CreateRegistries.DISPLAY_SOURCE, CreateEvenMoreRecipes.MODID);

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<UUID>> REMOTE_NETWORK =
        COMPONENTS.registerComponentType("remote_network",
            builder -> builder.persistent(UUIDUtil.CODEC).networkSynchronized(UUIDUtil.STREAM_CODEC));

    public static final DeferredItem<NetworkRemoteItem> NETWORK_REMOTE = ITEMS.registerItem(
        "network_remote", NetworkRemoteItem::new, new Item.Properties().stacksTo(1));

    public static final DeferredBlock<AlarmPanelBlock> STOCK_ALARM = BLOCKS.registerBlock(
        "stock_alarm_panel", AlarmPanelBlock::new, props(MapColor.COLOR_RED));

    public static final DeferredItem<LogisticallyLinkedBlockItem> STOCK_ALARM_ITEM = ITEMS.registerItem(
        "stock_alarm_panel", p -> new LogisticallyLinkedBlockItem(STOCK_ALARM.get(), p));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AlarmPanelBlockEntity>> STOCK_ALARM_BE =
        BLOCK_ENTITY_TYPES.register("stock_alarm_panel",
            () -> BlockEntityType.Builder.of(
                (pos, state) -> new AlarmPanelBlockEntity(ControlCentre.STOCK_ALARM_BE.get(), pos, state),
                STOCK_ALARM.get()).build(null));

    public static final DeferredBlock<SchedulerBlock> ORDER_SCHEDULER = BLOCKS.registerBlock(
        "order_scheduler", SchedulerBlock::new, props(MapColor.COLOR_GREEN));

    public static final DeferredItem<LogisticallyLinkedBlockItem> ORDER_SCHEDULER_ITEM = ITEMS.registerItem(
        "order_scheduler", p -> new LogisticallyLinkedBlockItem(ORDER_SCHEDULER.get(), p));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SchedulerBlockEntity>> ORDER_SCHEDULER_BE =
        BLOCK_ENTITY_TYPES.register("order_scheduler",
            () -> BlockEntityType.Builder.of(
                (pos, state) -> new SchedulerBlockEntity(ControlCentre.ORDER_SCHEDULER_BE.get(), pos, state),
                ORDER_SCHEDULER.get()).build(null));

    public static final DeferredHolder<DisplaySource, ControlDisplaySources.Alarms> STOCK_ALARM_SOURCE =
        DISPLAY_SOURCES.register("stock_alarm_panel", ControlDisplaySources.Alarms::new);

    public static final DeferredHolder<DisplaySource, ControlDisplaySources.Schedule> ORDER_SCHEDULER_SOURCE =
        DISPLAY_SOURCES.register("order_scheduler", ControlDisplaySources.Schedule::new);

    private ControlCentre() {}

    private static BlockBehaviour.Properties props(MapColor colour) {
        return BlockBehaviour.Properties.ofFullCopy(Blocks.COPPER_BLOCK).noOcclusion().mapColor(colour)
            .sound(SoundType.COPPER);
    }

    public static void register(IEventBus modEventBus) {
        COMPONENTS.register(modEventBus);
        DISPLAY_SOURCES.register(modEventBus);
        modEventBus.addListener(ControlPackets::register);
    }

    public static void commonSetup() {
        DisplaySource.BY_BLOCK.add(STOCK_ALARM.get(), STOCK_ALARM_SOURCE.get());
        DisplaySource.BY_BLOCK.add(ORDER_SCHEDULER.get(), ORDER_SCHEDULER_SOURCE.get());
    }

    public static List<DeferredItem<? extends Item>> tabItems() {
        return List.of(STOCK_ALARM_ITEM, ORDER_SCHEDULER_ITEM, NETWORK_REMOTE);
    }
}
