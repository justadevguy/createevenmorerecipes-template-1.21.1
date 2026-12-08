package com.more_recipes.even_more_recipes.foundry.materials;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.BoneMealItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * The Foundry's F1 materials: Cast Iron (made only in the Blast Furnace, F5), the firebrick line (Fireclay Ball ->
 * Firebrick -> Firebricks / Compressed Firebricks) and the casting and lining materials. The recipes are hand-written
 * JSON under {@code recipe/<type>/foundry/}; see {@code guide/systems/foundry.md}.
 */
public final class FoundryMaterials {

    // ---- Cast Iron -------------------------------------------------------------------------------------------

    public static final DeferredItem<Item> CAST_IRON_INGOT = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("cast_iron_ingot");
    public static final DeferredItem<Item> CAST_IRON_NUGGET = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("cast_iron_nugget");
    public static final DeferredItem<Item> CAST_IRON_SHEET = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("cast_iron_sheet");
    public static final DeferredItem<Item> CAST_IRON_GEAR = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("cast_iron_gear");
    public static final DeferredItem<Item> CAST_IRON_FLANGE = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("cast_iron_flange");
    public static final DeferredItem<Item> CAST_IRON_OFFCUTS = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("cast_iron_offcuts");

    public static final DeferredBlock<Block> CAST_IRON_SHEET_BLOCK = CreateEvenMoreRecipes.BLOCKS.registerSimpleBlock(
        "cast_iron_sheet_block",
        BlockBehaviour.Properties.ofFullCopy(Blocks.COPPER_BLOCK).mapColor(MapColor.COLOR_GRAY));
    public static final DeferredItem<BlockItem> CAST_IRON_SHEET_BLOCK_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(CAST_IRON_SHEET_BLOCK);

    // ---- Firebrick -------------------------------------------------------------------------------------------

    public static final DeferredItem<Item> FIRECLAY_BALL = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("fireclay_ball");
    public static final DeferredItem<Item> FIREBRICK = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("firebrick");
    public static final DeferredItem<com.more_recipes.even_more_recipes.foundry.bessemer.RefractoryLiningItem> REFRACTORY_LINING =
        CreateEvenMoreRecipes.ITEMS.registerItem("refractory_lining",
            props -> new com.more_recipes.even_more_recipes.foundry.bessemer.RefractoryLiningItem(props, 8),
            new Item.Properties().stacksTo(16));

    public static final DeferredBlock<Block> FIREBRICKS = CreateEvenMoreRecipes.BLOCKS.registerSimpleBlock(
        "firebricks", firebrickProperties());
    public static final DeferredItem<BlockItem> FIREBRICKS_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(FIREBRICKS);

    public static final DeferredBlock<StairBlock> FIREBRICK_STAIRS = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "firebrick_stairs", p -> new StairBlock(FIREBRICKS.get().defaultBlockState(), p), firebrickProperties());
    public static final DeferredItem<BlockItem> FIREBRICK_STAIRS_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(FIREBRICK_STAIRS);

    public static final DeferredBlock<SlabBlock> FIREBRICK_SLAB = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "firebrick_slab", SlabBlock::new, firebrickProperties());
    public static final DeferredItem<BlockItem> FIREBRICK_SLAB_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(FIREBRICK_SLAB);

    public static final DeferredBlock<WallBlock> FIREBRICK_WALL = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "firebrick_wall", WallBlock::new, firebrickProperties());
    public static final DeferredItem<BlockItem> FIREBRICK_WALL_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(FIREBRICK_WALL);

    public static final DeferredBlock<Block> COMPRESSED_FIREBRICKS = CreateEvenMoreRecipes.BLOCKS.registerSimpleBlock(
        "compressed_firebricks",
        BlockBehaviour.Properties.ofFullCopy(Blocks.BRICKS).strength(4.0f, 8.0f).mapColor(MapColor.SAND));
    public static final DeferredItem<BlockItem> COMPRESSED_FIREBRICKS_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(COMPRESSED_FIREBRICKS);

    // ---- Casting and slag -----------------------------------------------------------------------------------

    /** Sand Caster moulding sand: one is used per cast. */
    public static final DeferredItem<Item> CASTING_SAND = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("casting_sand");
    /** Bone-meal-like slag (a real bone-meal item; its Dispenser behaviour is registered by F4's FoundryDecor). */
    public static final DeferredItem<BoneMealItem> BASIC_SLAG = CreateEvenMoreRecipes.ITEMS.registerItem("basic_slag", BoneMealItem::new);

    private FoundryMaterials() {}

    /** Shared by the firebrick block, its stairs, slab and wall: brick-like, pickaxe-mined. */
    private static BlockBehaviour.Properties firebrickProperties() {
        return BlockBehaviour.Properties.ofFullCopy(Blocks.BRICKS).strength(2.5f, 6.0f).mapColor(MapColor.SAND);
    }

    /** Called from {@code Foundry.init()}: loading the class adds the items and blocks to our registers. */
    public static void init() {}

    /** Creative tab entries, in order. */
    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        items.add(CAST_IRON_INGOT.toStack());
        items.add(CAST_IRON_NUGGET.toStack());
        items.add(CAST_IRON_SHEET.toStack());
        items.add(CAST_IRON_SHEET_BLOCK_ITEM.toStack());
        items.add(CAST_IRON_GEAR.toStack());
        items.add(CAST_IRON_FLANGE.toStack());
        items.add(CAST_IRON_OFFCUTS.toStack());
        items.add(FIRECLAY_BALL.toStack());
        items.add(FIREBRICK.toStack());
        items.add(FIREBRICKS_ITEM.toStack());
        items.add(FIREBRICK_STAIRS_ITEM.toStack());
        items.add(FIREBRICK_SLAB_ITEM.toStack());
        items.add(FIREBRICK_WALL_ITEM.toStack());
        items.add(COMPRESSED_FIREBRICKS_ITEM.toStack());
        items.add(REFRACTORY_LINING.toStack());
        items.add(CASTING_SAND.toStack());
        items.add(BASIC_SLAG.toStack());
        return items;
    }
}
