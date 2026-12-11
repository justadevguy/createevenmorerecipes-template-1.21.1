package com.more_recipes.even_more_recipes.utility_alloys.quench;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.api.registry.CreateRegistries;
import com.simibubi.create.api.stress.BlockStressValues;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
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
 * Registers the Tempering Bath and Compressed Tempering Bath.
 */
public final class TemperingBaths {

    private static final DeferredRegister<DisplaySource> DISPLAY_SOURCES =
        DeferredRegister.create(CreateRegistries.DISPLAY_SOURCE, CreateEvenMoreRecipes.MODID);

    public static final DeferredHolder<DisplaySource, TemperingBathDisplaySource> DISPLAY_SOURCE =
        DISPLAY_SOURCES.register("tempering_bath", TemperingBathDisplaySource::new);

    private static final BlockBehaviour.Properties PROPS = BlockBehaviour.Properties.of()
        .mapColor(MapColor.METAL)
        .strength(5.0f, 6.0f)
        .sound(SoundType.METAL)
        .requiresCorrectToolForDrops();

    public static final DeferredBlock<TemperingBathBlock> TEMPERING_BATH =
        CreateEvenMoreRecipes.BLOCKS.registerBlock("tempering_bath",
            p -> new TemperingBathBlock(p, false), PROPS);
    public static final DeferredItem<BlockItem> TEMPERING_BATH_ITEM =
        CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(TEMPERING_BATH);

    public static final DeferredBlock<TemperingBathBlock> COMPRESSED_TEMPERING_BATH =
        CreateEvenMoreRecipes.BLOCKS.registerBlock("compressed_tempering_bath",
            p -> new TemperingBathBlock(p, true), PROPS);
    public static final DeferredItem<BlockItem> COMPRESSED_TEMPERING_BATH_ITEM =
        CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(COMPRESSED_TEMPERING_BATH);

    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TemperingBathBlockEntity>> TEMPERING_BATH_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("tempering_bath",
            () -> BlockEntityType.Builder.of(TemperingBaths::createBase, TEMPERING_BATH.get()).build(null));

    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TemperingBathBlockEntity>> COMPRESSED_TEMPERING_BATH_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("compressed_tempering_bath",
            () -> BlockEntityType.Builder.of(TemperingBaths::createCompressed, COMPRESSED_TEMPERING_BATH.get()).build(null));

    private static TemperingBathBlockEntity createBase(net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.state.BlockState state) {
        return new TemperingBathBlockEntity(TEMPERING_BATH_BE.get(), pos, state, false);
    }

    private static TemperingBathBlockEntity createCompressed(net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.state.BlockState state) {
        return new TemperingBathBlockEntity(COMPRESSED_TEMPERING_BATH_BE.get(), pos, state, true);
    }

    private TemperingBaths() {}

    public static void init() {}

    public static void register(IEventBus modEventBus) {
        DISPLAY_SOURCES.register(modEventBus);
    }

    public static void commonSetup() {
        BlockStressValues.IMPACTS.register(TEMPERING_BATH.get(), () -> TemperingBathBlockEntity.BASE_STRESS);
        BlockStressValues.IMPACTS.register(COMPRESSED_TEMPERING_BATH.get(), () -> TemperingBathBlockEntity.COMPRESSED_STRESS);

        DisplaySource.BY_BLOCK.add(TEMPERING_BATH.get(), DISPLAY_SOURCE.get());
        DisplaySource.BY_BLOCK.add(COMPRESSED_TEMPERING_BATH.get(), DISPLAY_SOURCE.get());
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        TemperingBathBlockEntity.registerCapabilities(event, TEMPERING_BATH_BE.get());
        TemperingBathBlockEntity.registerCapabilities(event, COMPRESSED_TEMPERING_BATH_BE.get());
    }

    public static List<ItemStack> tabItems() {
        return List.of(TEMPERING_BATH_ITEM.toStack(), COMPRESSED_TEMPERING_BATH_ITEM.toStack());
    }
}
