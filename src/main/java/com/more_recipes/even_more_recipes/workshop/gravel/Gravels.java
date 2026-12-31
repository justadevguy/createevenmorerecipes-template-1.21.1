package com.more_recipes.even_more_recipes.workshop.gravel;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import net.minecraft.util.ColorRGBA;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ColoredFallingBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import java.util.ArrayList;
import java.util.stream.Stream;

/**
 * The eighteen sifting gravels: falling blocks that behave like vanilla gravel (properties copied from it), one per stone
 * (tuff, deepslate, blackstone, calcite, Create's ochrum, veridium, asurine and crimsite, then granite, diorite, andesite,
 * dripstone, Create's limestone, scoria and scorchia, netherrack, basalt and end stone). The Kinetic Sifter sifts them
 * into metal nuggets; their recipes are data (see the Sifter's guide entry).
 */
public final class Gravels {

    public static final DeferredBlock<ColoredFallingBlock> TUFF_GRAVEL = gravel("tuff_gravel", 0x6B6D63, MapColor.TERRACOTTA_GRAY);
    public static final DeferredBlock<ColoredFallingBlock> DEEPSLATE_GRAVEL = gravel("deepslate_gravel", 0x474749, MapColor.DEEPSLATE);
    public static final DeferredBlock<ColoredFallingBlock> BLACKSTONE_GRAVEL = gravel("blackstone_gravel", 0x2B2630, MapColor.COLOR_BLACK);
    public static final DeferredBlock<ColoredFallingBlock> CALCITE_GRAVEL = gravel("calcite_gravel", 0xDDDDD6, MapColor.TERRACOTTA_WHITE);
    public static final DeferredBlock<ColoredFallingBlock> OCHRUM_GRAVEL = gravel("ochrum_gravel", 0xC49A52, MapColor.TERRACOTTA_YELLOW);
    public static final DeferredBlock<ColoredFallingBlock> VERIDIUM_GRAVEL = gravel("veridium_gravel", 0x3F9A7E, MapColor.WARPED_NYLIUM);
    public static final DeferredBlock<ColoredFallingBlock> ASURINE_GRAVEL = gravel("asurine_gravel", 0x5878A8, MapColor.COLOR_BLUE);
    public static final DeferredBlock<ColoredFallingBlock> CRIMSITE_GRAVEL = gravel("crimsite_gravel", 0x7E2C34, MapColor.CRIMSON_NYLIUM);
    public static final DeferredBlock<ColoredFallingBlock> GRANITE_GRAVEL = gravel("granite_gravel", 0x9A6B57, MapColor.DIRT);
    public static final DeferredBlock<ColoredFallingBlock> DIORITE_GRAVEL = gravel("diorite_gravel", 0xBDBDBD, MapColor.QUARTZ);
    public static final DeferredBlock<ColoredFallingBlock> ANDESITE_GRAVEL = gravel("andesite_gravel", 0x888888, MapColor.STONE);
    public static final DeferredBlock<ColoredFallingBlock> DRIPSTONE_GRAVEL = gravel("dripstone_gravel", 0x866B5C, MapColor.TERRACOTTA_BROWN);
    public static final DeferredBlock<ColoredFallingBlock> LIMESTONE_GRAVEL = gravel("limestone_gravel", 0xA7A68E, MapColor.SAND);
    public static final DeferredBlock<ColoredFallingBlock> SCORIA_GRAVEL = gravel("scoria_gravel", 0x5E4A42, MapColor.COLOR_BROWN);
    public static final DeferredBlock<ColoredFallingBlock> SCORCHIA_GRAVEL = gravel("scorchia_gravel", 0x3A3430, MapColor.TERRACOTTA_GRAY);
    public static final DeferredBlock<ColoredFallingBlock> NETHERRACK_GRAVEL = gravel("netherrack_gravel", 0x6F3535, MapColor.NETHER);
    public static final DeferredBlock<ColoredFallingBlock> BASALT_GRAVEL = gravel("basalt_gravel", 0x4A4A4F, MapColor.COLOR_BLACK);
    public static final DeferredBlock<ColoredFallingBlock> END_STONE_GRAVEL = gravel("end_stone_gravel", 0xDCDEA0, MapColor.SAND);

    public static final DeferredItem<BlockItem> TUFF_GRAVEL_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(TUFF_GRAVEL);
    public static final DeferredItem<BlockItem> DEEPSLATE_GRAVEL_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(DEEPSLATE_GRAVEL);
    public static final DeferredItem<BlockItem> BLACKSTONE_GRAVEL_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(BLACKSTONE_GRAVEL);
    public static final DeferredItem<BlockItem> CALCITE_GRAVEL_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(CALCITE_GRAVEL);
    public static final DeferredItem<BlockItem> OCHRUM_GRAVEL_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(OCHRUM_GRAVEL);
    public static final DeferredItem<BlockItem> VERIDIUM_GRAVEL_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(VERIDIUM_GRAVEL);
    public static final DeferredItem<BlockItem> ASURINE_GRAVEL_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(ASURINE_GRAVEL);
    public static final DeferredItem<BlockItem> CRIMSITE_GRAVEL_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(CRIMSITE_GRAVEL);
    public static final DeferredItem<BlockItem> GRANITE_GRAVEL_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(GRANITE_GRAVEL);
    public static final DeferredItem<BlockItem> DIORITE_GRAVEL_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(DIORITE_GRAVEL);
    public static final DeferredItem<BlockItem> ANDESITE_GRAVEL_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(ANDESITE_GRAVEL);
    public static final DeferredItem<BlockItem> DRIPSTONE_GRAVEL_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(DRIPSTONE_GRAVEL);
    public static final DeferredItem<BlockItem> LIMESTONE_GRAVEL_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(LIMESTONE_GRAVEL);
    public static final DeferredItem<BlockItem> SCORIA_GRAVEL_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(SCORIA_GRAVEL);
    public static final DeferredItem<BlockItem> SCORCHIA_GRAVEL_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(SCORCHIA_GRAVEL);
    public static final DeferredItem<BlockItem> NETHERRACK_GRAVEL_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(NETHERRACK_GRAVEL);
    public static final DeferredItem<BlockItem> BASALT_GRAVEL_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(BASALT_GRAVEL);
    public static final DeferredItem<BlockItem> END_STONE_GRAVEL_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(END_STONE_GRAVEL);

    /** Every gravel block, in creative tab order. */
    private static final List<DeferredBlock<ColoredFallingBlock>> BUILT_IN = List.of(TUFF_GRAVEL, DEEPSLATE_GRAVEL,
        BLACKSTONE_GRAVEL, CALCITE_GRAVEL, OCHRUM_GRAVEL, VERIDIUM_GRAVEL, ASURINE_GRAVEL, CRIMSITE_GRAVEL,
        GRANITE_GRAVEL, DIORITE_GRAVEL, ANDESITE_GRAVEL, DRIPSTONE_GRAVEL, LIMESTONE_GRAVEL,
        SCORIA_GRAVEL, SCORCHIA_GRAVEL, NETHERRACK_GRAVEL, BASALT_GRAVEL, END_STONE_GRAVEL);

    /** The ones above and those of the table (GeneratedGravels). */
    public static final List<DeferredBlock<ColoredFallingBlock>> ALL =
        Stream.concat(BUILT_IN.stream(), GeneratedGravels.BLOCKS.stream()).toList();

    private Gravels() {}

    private static DeferredBlock<ColoredFallingBlock> gravel(String id, int dust, MapColor map) {
        return CreateEvenMoreRecipes.BLOCKS.registerBlock(id, p -> new ColoredFallingBlock(new ColorRGBA(0xFF000000 | dust), p),
            BlockBehaviour.Properties.ofFullCopy(Blocks.GRAVEL).mapColor(map));
    }

    /** Called from {@code Workshop.init()}: loading the class registers everything above. */
    public static void init() {}

    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>(List.of(TUFF_GRAVEL_ITEM.toStack(), DEEPSLATE_GRAVEL_ITEM.toStack(), BLACKSTONE_GRAVEL_ITEM.toStack(),
            CALCITE_GRAVEL_ITEM.toStack(), OCHRUM_GRAVEL_ITEM.toStack(), VERIDIUM_GRAVEL_ITEM.toStack(),
            ASURINE_GRAVEL_ITEM.toStack(), CRIMSITE_GRAVEL_ITEM.toStack(),
            GRANITE_GRAVEL_ITEM.toStack(), DIORITE_GRAVEL_ITEM.toStack(), ANDESITE_GRAVEL_ITEM.toStack(), DRIPSTONE_GRAVEL_ITEM.toStack(), LIMESTONE_GRAVEL_ITEM.toStack(),
            SCORIA_GRAVEL_ITEM.toStack(), SCORCHIA_GRAVEL_ITEM.toStack(), NETHERRACK_GRAVEL_ITEM.toStack(), BASALT_GRAVEL_ITEM.toStack(), END_STONE_GRAVEL_ITEM.toStack()));
        GeneratedGravels.ITEMS.forEach(item -> items.add(item.toStack()));
        return items;
    }
}
