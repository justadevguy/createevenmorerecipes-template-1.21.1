package com.more_recipes.even_more_recipes.titanium;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.ore_processing.OreProcessing;
import com.more_recipes.even_more_recipes.titanium.decor.TitaniumDecor;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Titanium: the Grade 6 metal between Steel (4) and Blazesteel (8), gated behind Fluid Expansion's Kroll + Argon
 * process and required for Blazesteel's Ignition Core.
 */
public final class Titanium {

    public static final DeferredItem<Item> SPONGE = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("titanium_sponge");
    public static final DeferredItem<Item> INGOT = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("titanium_ingot");
    public static final DeferredItem<Item> NUGGET = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("titanium_nugget");
    public static final DeferredItem<Item> SHEET = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("titanium_sheet");
    public static final DeferredBlock<Block> SHEET_BLOCK = CreateEvenMoreRecipes.BLOCKS.registerSimpleBlock(
        "titanium_sheet_block",
        BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).mapColor(MapColor.COLOR_LIGHT_GRAY).strength(6.0f, 8.0f));
    public static final DeferredItem<BlockItem> SHEET_BLOCK_ITEM =
        CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(SHEET_BLOCK);

    // Hardware & Fabrication parts
    public static final DeferredItem<Item> ROD = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("titanium_rod");
    public static final DeferredItem<Item> GEAR = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("titanium_gear");
    public static final DeferredItem<Item> BOLTS = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("titanium_bolts");
    public static final DeferredItem<Item> SPRING = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("titanium_spring");
    public static final DeferredItem<Item> OFFCUTS = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("titanium_offcuts");

    /** Molten Titanium (90 mB = 1 ingot). Bucketless, blockless hot fluid rendered with molten textures. */
    public static final OreProcessing.Slurry MOLTEN_TITANIUM = OreProcessing.molten("molten_titanium", 0xFFD4DAF0);

    private Titanium() {}

    /** Called from the mod constructor: loading the class registers items, blocks, fluids and decor. */
    public static void init() {
        TitaniumDecor.init();
    }

    public static void commonSetup() {
        TitaniumDecor.commonSetup();
    }

    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        items.add(SPONGE.toStack());
        items.add(INGOT.toStack());
        items.add(NUGGET.toStack());
        items.add(SHEET.toStack());
        items.add(SHEET_BLOCK_ITEM.toStack());
        items.add(ROD.toStack());
        items.add(GEAR.toStack());
        items.add(BOLTS.toStack());
        items.add(SPRING.toStack());
        items.add(OFFCUTS.toStack());
        items.addAll(TitaniumDecor.tabItems());
        return items;
    }
}
