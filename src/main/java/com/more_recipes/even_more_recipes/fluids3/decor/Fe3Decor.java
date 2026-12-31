package com.more_recipes.even_more_recipes.fluids3.decor;

import java.util.List;
import java.util.function.BiConsumer;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Fluid Expansion III chat 4 decor: the PTFE Sheet Block and white PTFE Tiles (+ slab and stairs), and the Valve Wheel, a
 * lever that looks like a pipe valve's hand wheel. Assets and recipes come from {@code tools/fluids3/gen_fe3_decor.py}.
 */
public final class Fe3Decor {

    private static BlockBehaviour.Properties ptfe() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.SNOW).strength(1.5f, 4.0f).sound(SoundType.COPPER).requiresCorrectToolForDrops();
    }

    public static final DeferredBlock<Block> PTFE_SHEET_BLOCK = CreateEvenMoreRecipes.BLOCKS.registerBlock("ptfe_sheet_block", Block::new, ptfe());
    public static final DeferredItem<net.minecraft.world.item.BlockItem> PTFE_SHEET_BLOCK_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(PTFE_SHEET_BLOCK);
    public static final DeferredBlock<Block> PTFE_TILES = CreateEvenMoreRecipes.BLOCKS.registerBlock("ptfe_tiles", Block::new, ptfe());
    public static final DeferredItem<net.minecraft.world.item.BlockItem> PTFE_TILES_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(PTFE_TILES);
    public static final DeferredBlock<SlabBlock> PTFE_TILE_SLAB = CreateEvenMoreRecipes.BLOCKS.registerBlock("ptfe_tile_slab", SlabBlock::new, ptfe());
    public static final DeferredItem<net.minecraft.world.item.BlockItem> PTFE_TILE_SLAB_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(PTFE_TILE_SLAB);
    public static final DeferredBlock<StairBlock> PTFE_TILE_STAIRS = CreateEvenMoreRecipes.BLOCKS.registerBlock("ptfe_tile_stairs",
        p -> new StairBlock(PTFE_TILES.get().defaultBlockState(), p), ptfe());
    public static final DeferredItem<net.minecraft.world.item.BlockItem> PTFE_TILE_STAIRS_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(PTFE_TILE_STAIRS);
    public static final DeferredBlock<ValveWheelBlock> VALVE_WHEEL = CreateEvenMoreRecipes.BLOCKS.registerBlock("valve_wheel", ValveWheelBlock::new,
        BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).strength(1.0f, 2.0f).sound(SoundType.COPPER).noCollission().noOcclusion());
    public static final DeferredItem<net.minecraft.world.item.BlockItem> VALVE_WHEEL_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(VALVE_WHEEL);

    private Fe3Decor() {}

    /** Loading the class registers everything above. */
    public static void init() {}

    public static List<ItemStack> tabItems() {
        return List.of(PTFE_SHEET_BLOCK_ITEM.toStack(), PTFE_TILES_ITEM.toStack(), PTFE_TILE_SLAB_ITEM.toStack(),
            PTFE_TILE_STAIRS_ITEM.toStack(), VALVE_WHEEL_ITEM.toStack());
    }

    /** JEI info pages: text key {@code createevenmorerecipes.info.fluids3.<id>}. */
    public static void registerInfo(BiConsumer<ItemStack, String> info) {
        info.accept(VALVE_WHEEL_ITEM.toStack(), "valve_wheel");
        info.accept(PTFE_TILES_ITEM.toStack(), "ptfe_decor");
    }
}
