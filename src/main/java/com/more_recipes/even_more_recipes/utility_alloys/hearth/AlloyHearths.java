package com.more_recipes.even_more_recipes.utility_alloys.hearth;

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
 * Registers the Alloy Hearth and Compressed Alloy Hearth.
 */
public final class AlloyHearths {

    private static final DeferredRegister<DisplaySource> DISPLAY_SOURCES =
        DeferredRegister.create(CreateRegistries.DISPLAY_SOURCE, CreateEvenMoreRecipes.MODID);

    public static final DeferredHolder<DisplaySource, AlloyHearthDisplaySource> DISPLAY_SOURCE =
        DISPLAY_SOURCES.register("alloy_hearth", AlloyHearthDisplaySource::new);

    private static final BlockBehaviour.Properties PROPS = BlockBehaviour.Properties.of()
        .mapColor(MapColor.METAL)
        .strength(5.0f, 6.0f)
        .sound(SoundType.METAL)
        .requiresCorrectToolForDrops();

    public static final DeferredBlock<AlloyHearthBlock> ALLOY_HEARTH =
        CreateEvenMoreRecipes.BLOCKS.registerBlock("alloy_hearth",
            p -> new AlloyHearthBlock(p, false), PROPS);
    public static final DeferredItem<BlockItem> ALLOY_HEARTH_ITEM =
        CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(ALLOY_HEARTH);

    public static final DeferredBlock<AlloyHearthBlock> COMPRESSED_ALLOY_HEARTH =
        CreateEvenMoreRecipes.BLOCKS.registerBlock("compressed_alloy_hearth",
            p -> new AlloyHearthBlock(p, true), PROPS);
    public static final DeferredItem<BlockItem> COMPRESSED_ALLOY_HEARTH_ITEM =
        CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(COMPRESSED_ALLOY_HEARTH);

    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AlloyHearthBlockEntity>> ALLOY_HEARTH_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("alloy_hearth",
            () -> BlockEntityType.Builder.of(AlloyHearths::createBase, ALLOY_HEARTH.get()).build(null));

    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AlloyHearthBlockEntity>> COMPRESSED_ALLOY_HEARTH_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("compressed_alloy_hearth",
            () -> BlockEntityType.Builder.of(AlloyHearths::createCompressed, COMPRESSED_ALLOY_HEARTH.get()).build(null));

    private static AlloyHearthBlockEntity createBase(net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.state.BlockState state) {
        return new AlloyHearthBlockEntity(ALLOY_HEARTH_BE.get(), pos, state, false);
    }

    private static AlloyHearthBlockEntity createCompressed(net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.state.BlockState state) {
        return new AlloyHearthBlockEntity(COMPRESSED_ALLOY_HEARTH_BE.get(), pos, state, true);
    }

    private AlloyHearths() {}

    public static void init() {}

    public static void register(IEventBus modEventBus) {
        DISPLAY_SOURCES.register(modEventBus);
    }

    public static void commonSetup() {
        BlockStressValues.IMPACTS.register(ALLOY_HEARTH.get(), () -> AlloyHearthBlockEntity.BASE_STRESS);
        BlockStressValues.IMPACTS.register(COMPRESSED_ALLOY_HEARTH.get(), () -> AlloyHearthBlockEntity.COMPRESSED_STRESS);

        DisplaySource.BY_BLOCK.add(ALLOY_HEARTH.get(), DISPLAY_SOURCE.get());
        DisplaySource.BY_BLOCK.add(COMPRESSED_ALLOY_HEARTH.get(), DISPLAY_SOURCE.get());
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        AlloyHearthBlockEntity.registerCapabilities(event, ALLOY_HEARTH_BE.get());
        AlloyHearthBlockEntity.registerCapabilities(event, COMPRESSED_ALLOY_HEARTH_BE.get());
    }

    public static List<ItemStack> tabItems() {
        return List.of(ALLOY_HEARTH_ITEM.toStack(), COMPRESSED_ALLOY_HEARTH_ITEM.toStack());
    }
}
