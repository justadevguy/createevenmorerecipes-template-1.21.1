package com.more_recipes.even_more_recipes.frontier.calloy_decor;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.frontier.catwalk.CatwalkBlock;
import com.more_recipes.even_more_recipes.frontier.catwalk.CatwalkRailingBlock;
import com.more_recipes.even_more_recipes.frontier.catwalk.CatwalkStairsBlock;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * FR27: Calloy Decor (catwalks, stairs, railings, bars, panels, grate).
 */
public final class CalloyDecor {

    private static BlockBehaviour.Properties metal() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(2.5f, 4.0f)
            .sound(SoundType.METAL).requiresCorrectToolForDrops();
    }

    public static final DeferredBlock<CatwalkBlock> CALLOY_CATWALK = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "calloy_catwalk", CatwalkBlock::new, metal().noOcclusion());
    public static final DeferredBlock<CatwalkStairsBlock> CALLOY_CATWALK_STAIRS = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "calloy_catwalk_stairs", CatwalkStairsBlock::new, metal().noOcclusion());
    public static final DeferredBlock<CatwalkRailingBlock> CALLOY_CATWALK_RAILING = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "calloy_catwalk_railing", CatwalkRailingBlock::new, metal().noOcclusion());
    public static final DeferredBlock<IronBarsBlock> CALLOY_BARS = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "calloy_bars", IronBarsBlock::new, metal().strength(5.0f, 6.0f).noOcclusion());
    public static final DeferredBlock<Block> CALLOY_PANEL = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "calloy_panel", Block::new, metal());
    public static final DeferredBlock<Block> CALLOY_GRATE = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "calloy_grate", Block::new, metal().noOcclusion());

    public static final DeferredItem<BlockItem> CALLOY_CATWALK_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(CALLOY_CATWALK);
    public static final DeferredItem<BlockItem> CALLOY_CATWALK_STAIRS_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(CALLOY_CATWALK_STAIRS);
    public static final DeferredItem<BlockItem> CALLOY_CATWALK_RAILING_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(CALLOY_CATWALK_RAILING);
    public static final DeferredItem<BlockItem> CALLOY_BARS_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(CALLOY_BARS);
    public static final DeferredItem<BlockItem> CALLOY_PANEL_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(CALLOY_PANEL);
    public static final DeferredItem<BlockItem> CALLOY_GRATE_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(CALLOY_GRATE);

    private CalloyDecor() {}

    public static void init() {}

    public static List<ItemStack> tabItems() {
        return List.of(
            CALLOY_CATWALK_ITEM.toStack(),
            CALLOY_CATWALK_STAIRS_ITEM.toStack(),
            CALLOY_CATWALK_RAILING_ITEM.toStack(),
            CALLOY_BARS_ITEM.toStack(),
            CALLOY_PANEL_ITEM.toStack(),
            CALLOY_GRATE_ITEM.toStack()
        );
    }
}
