package com.more_recipes.even_more_recipes.network.dispatch;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.api.registry.CreateRegistries;
import com.simibubi.create.content.logistics.packagerLink.LogisticallyLinkedBlockItem;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Quartz update, Q14: the Dispatch Core (a Network tier block, see {@code guide/systems/network.md}). Its own holder so
 * the shared files only carry one-line hooks: {@link #register} (constructor), {@link #commonSetup}, {@link #tabItems}.
 */
public final class Dispatch {

    public static final DeferredBlock<DispatchCoreBlock> CORE = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "dispatch_core",
        DispatchCoreBlock::new,
        BlockBehaviour.Properties.ofFullCopy(Blocks.ANDESITE)
            .noOcclusion()
            .mapColor(MapColor.COLOR_PURPLE)
            .sound(SoundType.WOOD));

    /** Tuned to a network like a Factory Gauge: click a Stock Link or Stock Ticker with it before placing. */
    public static final DeferredItem<LogisticallyLinkedBlockItem> CORE_ITEM = CreateEvenMoreRecipes.ITEMS.registerItem(
        "dispatch_core", props -> new LogisticallyLinkedBlockItem(CORE.get(), props));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<DispatchCoreBlockEntity>> CORE_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("dispatch_core",
            () -> BlockEntityType.Builder.of(
                (pos, state) -> new DispatchCoreBlockEntity(Dispatch.CORE_BE.get(), pos, state),
                CORE.get()).build(null));

    public static final DeferredRegister<MenuType<?>> MENUS =
        DeferredRegister.create(Registries.MENU, CreateEvenMoreRecipes.MODID);

    public static final DeferredHolder<MenuType<?>, MenuType<DispatchCoreMenu>> MENU =
        MENUS.register("dispatch_core", () -> IMenuTypeExtension.create(DispatchCoreMenu::fromNetwork));

    public static final DeferredRegister<DisplaySource> DISPLAY_SOURCES =
        DeferredRegister.create(CreateRegistries.DISPLAY_SOURCE, CreateEvenMoreRecipes.MODID);

    public static final DeferredHolder<DisplaySource, DispatchCoreDisplaySource> DISPLAY_SOURCE =
        DISPLAY_SOURCES.register("dispatch_core", DispatchCoreDisplaySource::new);

    private Dispatch() {}

    /** Called from the mod constructor: loading the class registers the block, item and block entity. */
    public static void register(IEventBus modEventBus) {
        MENUS.register(modEventBus);
        DISPLAY_SOURCES.register(modEventBus);
        modEventBus.addListener(DispatchCorePackets::register);
    }

    /** Called inside commonSetup's enqueueWork. */
    public static void commonSetup() {
        DisplaySource.BY_BLOCK.add(CORE.get(), DISPLAY_SOURCE.get());
    }

    public static List<DeferredItem<? extends Item>> tabItems() {
        return List.of(CORE_ITEM);
    }
}
