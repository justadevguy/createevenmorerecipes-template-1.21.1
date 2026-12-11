package com.more_recipes.even_more_recipes.revolution.drafting;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

public final class DraftingTables {

    public static final DeferredBlock<DraftingTableBlock> DRAFTING_TABLE =
        CreateEvenMoreRecipes.BLOCKS.registerBlock("drafting_table", DraftingTableBlock::new,
            BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS).mapColor(MapColor.COLOR_ORANGE).strength(2.5f).noOcclusion());

    public static final DeferredItem<BlockItem> DRAFTING_TABLE_ITEM =
        CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem("drafting_table", DRAFTING_TABLE);

    private DraftingTables() {}

    public static void init() {}

    public static List<ItemStack> tabItems() {
        return List.of(DRAFTING_TABLE_ITEM.toStack());
    }
}
