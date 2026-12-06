package com.more_recipes.even_more_recipes.frontier.materials;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.simibubi.create.content.processing.sequenced.SequencedAssemblyItem;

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
 * The Frontier update's FR1 materials: the Andesite Mechanism (the Andesite tier's crafting part, with its Sequenced
 * Assembly transitional item) and Galvanized Iron (sheet and sheet block, made only by the Galvanizing Vat, FR10).
 * The recipes are hand-written JSON under {@code recipe/<type>/frontier/}; see {@code guide/systems/frontier.md}.
 */
public final class FrontierMaterials {

    public static final DeferredItem<Item> ANDESITE_MECHANISM = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("andesite_mechanism");
    public static final DeferredItem<SequencedAssemblyItem> INCOMPLETE_ANDESITE_MECHANISM = CreateEvenMoreRecipes.ITEMS.registerItem(
        "incomplete_andesite_mechanism", SequencedAssemblyItem::new, new Item.Properties().stacksTo(1));

    public static final DeferredItem<Item> GALVANIZED_IRON_SHEET = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("galvanized_iron_sheet");

    public static final DeferredBlock<Block> GALVANIZED_SHEET_BLOCK = CreateEvenMoreRecipes.BLOCKS.registerSimpleBlock(
        "galvanized_sheet_block",
        BlockBehaviour.Properties.ofFullCopy(Blocks.COPPER_BLOCK).mapColor(MapColor.COLOR_LIGHT_BLUE));
    public static final DeferredItem<BlockItem> GALVANIZED_SHEET_BLOCK_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(GALVANIZED_SHEET_BLOCK);

    private FrontierMaterials() {}

    /** Called from {@code Frontier.init()}: loading the class adds the items and blocks to our registers. */
    public static void init() {}

    /** Creative tab entries, in order. */
    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        items.add(ANDESITE_MECHANISM.toStack());
        items.add(GALVANIZED_IRON_SHEET.toStack());
        items.add(GALVANIZED_SHEET_BLOCK_ITEM.toStack());
        return items;
    }
}
