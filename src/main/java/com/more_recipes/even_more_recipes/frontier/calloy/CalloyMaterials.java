package com.more_recipes.even_more_recipes.frontier.calloy;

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
 * Frontier FR22: Calloy materials (grade 1.75, between Galvanized Iron and Brass).
 * Made in the Alloy Crucible (FR23) from Galvanized Iron Sheet + 2 Andesite Alloy.
 */
public final class CalloyMaterials {

    public static final DeferredItem<Item> CALLOY_INGOT = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("calloy_ingot");
    public static final DeferredItem<Item> CALLOY_NUGGET = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("calloy_nugget");
    public static final DeferredItem<Item> CALLOY_SHEET = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("calloy_sheet");
    public static final DeferredItem<Item> CALLOY_ROD = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("calloy_rod");
    public static final DeferredItem<Item> CALLOY_GEAR = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("calloy_gear");

    public static final DeferredItem<Item> CALLOY_MECHANISM = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("calloy_mechanism");
    public static final DeferredItem<SequencedAssemblyItem> INCOMPLETE_CALLOY_MECHANISM = CreateEvenMoreRecipes.ITEMS.registerItem(
        "incomplete_calloy_mechanism", SequencedAssemblyItem::new, new Item.Properties().stacksTo(1));

    public static final DeferredBlock<Block> CALLOY_BLOCK = CreateEvenMoreRecipes.BLOCKS.registerSimpleBlock(
        "calloy_block",
        BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).mapColor(MapColor.COLOR_GRAY));
    public static final DeferredItem<BlockItem> CALLOY_BLOCK_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(CALLOY_BLOCK);

    public static final DeferredBlock<Block> CALLOY_SHEET_BLOCK = CreateEvenMoreRecipes.BLOCKS.registerSimpleBlock(
        "calloy_sheet_block",
        BlockBehaviour.Properties.ofFullCopy(Blocks.COPPER_BLOCK).mapColor(MapColor.COLOR_GRAY));
    public static final DeferredItem<BlockItem> CALLOY_SHEET_BLOCK_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(CALLOY_SHEET_BLOCK);

    private CalloyMaterials() {}

    /** Called from {@code Frontier.init()}: loading the class registers all items and blocks. */
    public static void init() {
        CalloyCasing.init();
    }

    /** Called from {@code Frontier.commonSetup()}: registers Calloy Casing encasing variants. */
    public static void commonSetup() {
        CalloyCasing.commonSetup();
    }

    /** Creative tab entries, in order. */
    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        items.add(CALLOY_INGOT.toStack());
        items.add(CALLOY_NUGGET.toStack());
        items.add(CALLOY_SHEET.toStack());
        items.add(CALLOY_ROD.toStack());
        items.add(CALLOY_GEAR.toStack());
        items.add(CALLOY_MECHANISM.toStack());
        items.add(CALLOY_BLOCK_ITEM.toStack());
        items.add(CALLOY_SHEET_BLOCK_ITEM.toStack());
        CalloyCasing.tabItems(items);
        return items;
    }
}
