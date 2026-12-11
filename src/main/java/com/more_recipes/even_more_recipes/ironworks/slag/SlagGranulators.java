package com.more_recipes.even_more_recipes.ironworks.slag;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * I7: Slag Granulator — Molten Slag + Water -> Slag Sand, plus Slag Insulation blocks.
 */
public final class SlagGranulators {

    public static final DeferredBlock<SlagGranulatorBlock> SLAG_GRANULATOR = CreateEvenMoreRecipes.BLOCKS.register(
        "slag_granulator",
        () -> new SlagGranulatorBlock(BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_GRAY)
            .strength(3.5f, 6.0f)
            .sound(SoundType.METAL)
            .requiresCorrectToolForDrops()
            .noOcclusion()));

    public static final DeferredItem<BlockItem> SLAG_GRANULATOR_ITEM = CreateEvenMoreRecipes.ITEMS.register(
        "slag_granulator",
        () -> new BlockItem(SLAG_GRANULATOR.get(), new Item.Properties()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SlagGranulatorBlockEntity>> SLAG_GRANULATOR_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register(
            "slag_granulator",
            () -> BlockEntityType.Builder.of(
                (pos, state) -> new SlagGranulatorBlockEntity(SlagGranulators.SLAG_GRANULATOR_BE.get(), pos, state),
                SLAG_GRANULATOR.get()).build(null));

    public static final DeferredBlock<Block> SLAG_SAND = CreateEvenMoreRecipes.BLOCKS.register(
        "slag_sand",
        () -> new Block(BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_GRAY)
            .strength(0.6f)
            .sound(SoundType.SAND)));

    public static final DeferredItem<BlockItem> SLAG_SAND_ITEM = CreateEvenMoreRecipes.ITEMS.register(
        "slag_sand",
        () -> new BlockItem(SLAG_SAND.get(), new Item.Properties()));

    public static final DeferredBlock<Block> SLAG_INSULATION = CreateEvenMoreRecipes.BLOCKS.register(
        "slag_insulation",
        () -> new Block(BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_GRAY)
            .strength(1.5f, 4.0f)
            .sound(SoundType.WOOL)));

    public static final DeferredItem<BlockItem> SLAG_INSULATION_ITEM = CreateEvenMoreRecipes.ITEMS.register(
        "slag_insulation",
        () -> new BlockItem(SLAG_INSULATION.get(), new Item.Properties()));

    private SlagGranulators() {}

    public static void init() {}

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, SLAG_GRANULATOR_BE.get(),
            (be, side) -> be.fluidHandler());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, SLAG_GRANULATOR_BE.get(),
            (be, side) -> be.itemHandler());
    }

    public static List<ItemStack> tabItems() {
        return List.of(
            new ItemStack(SLAG_GRANULATOR_ITEM.get()),
            new ItemStack(SLAG_SAND_ITEM.get()),
            new ItemStack(SLAG_INSULATION_ITEM.get()));
    }
}
