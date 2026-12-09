package com.more_recipes.even_more_recipes.maintenance.service;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.api.behaviour.movement.MovementBehaviour;
import com.simibubi.create.api.registry.CreateRegistries;
import com.simibubi.create.api.stress.BlockStressValues;
import com.simibubi.create.content.logistics.packagerLink.LogisticallyLinkedBlockItem;

import net.minecraft.world.item.BlockItem;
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

/** Maintenance B8b: Service Bay, Compressed Service Bay (also mounted) and Service Gauge. One line per hook in {@code Maintenance}. */
public final class ServiceBays {

    /** Stress impact (SU per RPM). */
    public static final double BAY_IMPACT = 8;
    public static final double COMPRESSED_BAY_IMPACT = 16;

    public static final DeferredBlock<ServiceBayBlock> SERVICE_BAY = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "service_bay", props -> new ServiceBayBlock(props, () -> ServiceBays.SERVICE_BAY_BE.get()), bay());
    public static final DeferredItem<BlockItem> SERVICE_BAY_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(SERVICE_BAY);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ServiceBayBlockEntity>> SERVICE_BAY_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("service_bay", () -> BlockEntityType.Builder.of(
            (pos, state) -> new ServiceBayBlockEntity(ServiceBays.SERVICE_BAY_BE.get(), pos, state, false),
            SERVICE_BAY.get()).build(null));

    public static final DeferredBlock<ServiceBayBlock> COMPRESSED_SERVICE_BAY = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "compressed_service_bay", props -> new ServiceBayBlock(props, () -> ServiceBays.COMPRESSED_SERVICE_BAY_BE.get()), bay());
    public static final DeferredItem<BlockItem> COMPRESSED_SERVICE_BAY_ITEM =
        CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(COMPRESSED_SERVICE_BAY);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ServiceBayBlockEntity>> COMPRESSED_SERVICE_BAY_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("compressed_service_bay", () -> BlockEntityType.Builder.of(
            (pos, state) -> new ServiceBayBlockEntity(ServiceBays.COMPRESSED_SERVICE_BAY_BE.get(), pos, state, true),
            COMPRESSED_SERVICE_BAY.get()).build(null));

    public static final DeferredBlock<ServiceGaugeBlock> SERVICE_GAUGE = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "service_gauge", ServiceGaugeBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_YELLOW)
            .sound(SoundType.COPPER).strength(1.5f).noOcclusion());
    public static final DeferredItem<LogisticallyLinkedBlockItem> SERVICE_GAUGE_ITEM = CreateEvenMoreRecipes.ITEMS.registerItem(
        "service_gauge", props -> new LogisticallyLinkedBlockItem(SERVICE_GAUGE.get(), props));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ServiceGaugeBlockEntity>> SERVICE_GAUGE_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("service_gauge", () -> BlockEntityType.Builder.of(
            (pos, state) -> new ServiceGaugeBlockEntity(ServiceBays.SERVICE_GAUGE_BE.get(), pos, state),
            SERVICE_GAUGE.get()).build(null));

    public static final DeferredRegister<DisplaySource> DISPLAY_SOURCES =
        DeferredRegister.create(CreateRegistries.DISPLAY_SOURCE, CreateEvenMoreRecipes.MODID);
    public static final DeferredHolder<DisplaySource, ServiceBayDisplaySource> DISPLAY_SOURCE =
        DISPLAY_SOURCES.register("service_bay", ServiceBayDisplaySource::new);

    private ServiceBays() {}

    private static BlockBehaviour.Properties bay() {
        return BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).mapColor(MapColor.COLOR_GRAY).noOcclusion();
    }

    public static void init() {}

    public static void register(IEventBus modEventBus) {
        DISPLAY_SOURCES.register(modEventBus);
    }

    /** Inside {@code enqueueWork}. */
    public static void commonSetup() {
        BlockStressValues.IMPACTS.register(SERVICE_BAY.get(), () -> BAY_IMPACT);
        BlockStressValues.IMPACTS.register(COMPRESSED_SERVICE_BAY.get(), () -> COMPRESSED_BAY_IMPACT);
        DisplaySource.BY_BLOCK.add(SERVICE_BAY.get(), DISPLAY_SOURCE.get());
        DisplaySource.BY_BLOCK.add(COMPRESSED_SERVICE_BAY.get(), DISPLAY_SOURCE.get());
        MovementBehaviour.REGISTRY.register(SERVICE_BAY.get(), new ServiceBayMovementBehaviour(false));
        MovementBehaviour.REGISTRY.register(COMPRESSED_SERVICE_BAY.get(), new ServiceBayMovementBehaviour(true));
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        for (var type : List.of(SERVICE_BAY_BE, COMPRESSED_SERVICE_BAY_BE)) {
            // Every face but the two shaft ends.
            event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, type.get(),
                (be, side) -> side != null && side.getAxis() == be.getBlockState().getValue(ServiceBayBlock.AXIS)
                    ? null : be.fluidHandler());
            event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, type.get(),
                (be, side) -> side != null && side.getAxis() == be.getBlockState().getValue(ServiceBayBlock.AXIS)
                    ? null : be.items());
        }
    }

    public static List<ItemStack> tabItems() {
        return List.of(SERVICE_BAY_ITEM.toStack(), COMPRESSED_SERVICE_BAY_ITEM.toStack(), SERVICE_GAUGE_ITEM.toStack());
    }
}
