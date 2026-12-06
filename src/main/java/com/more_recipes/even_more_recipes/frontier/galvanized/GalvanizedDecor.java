package com.more_recipes.even_more_recipes.frontier.galvanized;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChainBlock;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.RedstoneLampBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Frontier FR11: Galvanized decor (Bars, Chain, Corrugated Roofing with stairs and slab, Gutter, Duct, Lamp) and the
 * holder of the stage's hooks; the casing is in {@link GalvanizedCasing}. See {@code guide/systems/frontier.md}.
 * Galvanized Iron Bars and Chain are made by the Galvanizing Vat (FR10) from Iron Bars and Chain: no crafting route.
 */
public final class GalvanizedDecor {

    private static BlockBehaviour.Properties metal() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_BLUE).strength(3.0f, 6.0f)
            .sound(SoundType.METAL).requiresCorrectToolForDrops();
    }

    public static final DeferredBlock<IronBarsBlock> GALVANIZED_IRON_BARS = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "galvanized_iron_bars", IronBarsBlock::new, metal().strength(5.0f, 6.0f).noOcclusion());
    public static final DeferredBlock<ChainBlock> GALVANIZED_CHAIN = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "galvanized_chain", ChainBlock::new, BlockBehaviour.Properties.ofFullCopy(Blocks.CHAIN)
            .mapColor(MapColor.COLOR_LIGHT_BLUE));
    public static final DeferredBlock<Block> CORRUGATED_GALVANIZED_ROOFING = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "corrugated_galvanized_roofing", Block::new, metal());
    public static final DeferredBlock<StairBlock> CORRUGATED_GALVANIZED_ROOFING_STAIRS = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "corrugated_galvanized_roofing_stairs",
        props -> new StairBlock(CORRUGATED_GALVANIZED_ROOFING.get().defaultBlockState(), props), metal());
    public static final DeferredBlock<SlabBlock> CORRUGATED_GALVANIZED_ROOFING_SLAB = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "corrugated_galvanized_roofing_slab", SlabBlock::new, metal());
    public static final DeferredBlock<GalvanizedGutterBlock> GALVANIZED_GUTTER = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "galvanized_gutter", GalvanizedGutterBlock::new, metal().noOcclusion());
    public static final DeferredBlock<GalvanizedDuctBlock> GALVANIZED_DUCT = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "galvanized_duct", GalvanizedDuctBlock::new, metal().noOcclusion());
    /** Redstone Lamp behaviour (powered = lit, light 15) in a galvanized cage. */
    public static final DeferredBlock<RedstoneLampBlock> GALVANIZED_LAMP = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "galvanized_lamp", RedstoneLampBlock::new, metal().strength(0.5f, 3.0f).noOcclusion()
            .lightLevel(state -> state.getValue(RedstoneLampBlock.LIT) ? 15 : 0));

    public static final DeferredItem<BlockItem> GALVANIZED_IRON_BARS_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(GALVANIZED_IRON_BARS);
    public static final DeferredItem<BlockItem> GALVANIZED_CHAIN_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(GALVANIZED_CHAIN);
    public static final DeferredItem<BlockItem> CORRUGATED_GALVANIZED_ROOFING_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(CORRUGATED_GALVANIZED_ROOFING);
    public static final DeferredItem<BlockItem> CORRUGATED_GALVANIZED_ROOFING_STAIRS_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(CORRUGATED_GALVANIZED_ROOFING_STAIRS);
    public static final DeferredItem<BlockItem> CORRUGATED_GALVANIZED_ROOFING_SLAB_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(CORRUGATED_GALVANIZED_ROOFING_SLAB);
    public static final DeferredItem<BlockItem> GALVANIZED_GUTTER_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(GALVANIZED_GUTTER);
    public static final DeferredItem<BlockItem> GALVANIZED_DUCT_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(GALVANIZED_DUCT);
    public static final DeferredItem<BlockItem> GALVANIZED_LAMP_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(GALVANIZED_LAMP);

    private GalvanizedDecor() {}

    /** From {@code Frontier.init()}: loading the classes registers everything. */
    public static void init() {
        GalvanizedCasing.init();
    }

    /** From {@code Frontier.commonSetup()} (inside {@code enqueueWork}): the casing encases Shafts and Cogwheels. */
    public static void commonSetup() {
        GalvanizedCasing.commonSetup();
    }

    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        GalvanizedCasing.tabItems(items);
        items.add(GALVANIZED_IRON_BARS_ITEM.toStack());
        items.add(GALVANIZED_CHAIN_ITEM.toStack());
        items.add(CORRUGATED_GALVANIZED_ROOFING_ITEM.toStack());
        items.add(CORRUGATED_GALVANIZED_ROOFING_STAIRS_ITEM.toStack());
        items.add(CORRUGATED_GALVANIZED_ROOFING_SLAB_ITEM.toStack());
        items.add(GALVANIZED_GUTTER_ITEM.toStack());
        items.add(GALVANIZED_DUCT_ITEM.toStack());
        items.add(GALVANIZED_LAMP_ITEM.toStack());
        return items;
    }
}
