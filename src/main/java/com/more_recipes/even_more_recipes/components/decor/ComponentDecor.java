package com.more_recipes.even_more_recipes.components.decor;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Small Items chat 5: decor of the component line. The Circuit Panel set (panel, stairs, slab, tiles) and the Fibre Lamp
 * (light level 15). Assets and recipes: {@code tools/components/gen_decor.py}; see {@code guide/systems/components.md}.
 */
public final class ComponentDecor {

    public static final DeferredBlock<Block> CIRCUIT_PANEL = panel("circuit_panel", Block::new);
    public static final DeferredBlock<StairBlock> CIRCUIT_PANEL_STAIRS = panel("circuit_panel_stairs",
        p -> new StairBlock(CIRCUIT_PANEL.get().defaultBlockState(), p));
    public static final DeferredBlock<SlabBlock> CIRCUIT_PANEL_SLAB = panel("circuit_panel_slab", SlabBlock::new);
    public static final DeferredBlock<Block> CIRCUIT_PANEL_TILES = panel("circuit_panel_tiles", Block::new);
    public static final DeferredBlock<Block> FIBRE_LAMP = CreateEvenMoreRecipes.BLOCKS.registerBlock("fibre_lamp", Block::new,
        BlockBehaviour.Properties.ofFullCopy(Blocks.GLOWSTONE).mapColor(MapColor.COLOR_LIGHT_BLUE).sound(SoundType.GLASS)
            .strength(0.5f).lightLevel(state -> 15));

    public static final DeferredItem<BlockItem> CIRCUIT_PANEL_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(CIRCUIT_PANEL);
    public static final DeferredItem<BlockItem> CIRCUIT_PANEL_STAIRS_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(CIRCUIT_PANEL_STAIRS);
    public static final DeferredItem<BlockItem> CIRCUIT_PANEL_SLAB_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(CIRCUIT_PANEL_SLAB);
    public static final DeferredItem<BlockItem> CIRCUIT_PANEL_TILES_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(CIRCUIT_PANEL_TILES);
    public static final DeferredItem<BlockItem> FIBRE_LAMP_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(FIBRE_LAMP);

    private ComponentDecor() {}

    private static <B extends Block> DeferredBlock<B> panel(String id, Function<BlockBehaviour.Properties, B> factory) {
        return CreateEvenMoreRecipes.BLOCKS.registerBlock(id, factory,
            BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).mapColor(MapColor.COLOR_GREEN).sound(SoundType.COPPER)
                .strength(2.0f, 6.0f).requiresCorrectToolForDrops());
    }

    /** Called from {@code Components.init()}: loading the class adds the blocks and items to our registers. */
    public static void init() {}

    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        items.add(CIRCUIT_PANEL_ITEM.toStack());
        items.add(CIRCUIT_PANEL_STAIRS_ITEM.toStack());
        items.add(CIRCUIT_PANEL_SLAB_ITEM.toStack());
        items.add(CIRCUIT_PANEL_TILES_ITEM.toStack());
        items.add(FIBRE_LAMP_ITEM.toStack());
        return items;
    }
}
