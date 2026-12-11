package com.more_recipes.even_more_recipes.ironworks.scrap;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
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
 * I13: Scrap Yard — Salvage Bench turning broken Cast Iron items into Offcuts.
 */
public final class ScrapYards {

    public static final DeferredBlock<SalvageBenchBlock> SALVAGE_BENCH = CreateEvenMoreRecipes.BLOCKS.register(
        "salvage_bench",
        () -> new SalvageBenchBlock(BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_GRAY)
            .strength(3.5f, 6.0f)
            .sound(SoundType.METAL)
            .requiresCorrectToolForDrops()
            .noOcclusion()));

    public static final DeferredItem<BlockItem> SALVAGE_BENCH_ITEM = CreateEvenMoreRecipes.ITEMS.register(
        "salvage_bench",
        () -> new BlockItem(SALVAGE_BENCH.get(), new Item.Properties()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SalvageBenchBlockEntity>> SALVAGE_BENCH_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register(
            "salvage_bench",
            () -> BlockEntityType.Builder.of(
                (pos, state) -> new SalvageBenchBlockEntity(ScrapYards.SALVAGE_BENCH_BE.get(), pos, state),
                SALVAGE_BENCH.get()).build(null));

    private ScrapYards() {}

    public static void init() {}

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, SALVAGE_BENCH_BE.get(),
            (be, side) -> be.itemHandler());
    }

    public static List<ItemStack> tabItems() {
        return List.of(new ItemStack(SALVAGE_BENCH_ITEM.get()));
    }
}
