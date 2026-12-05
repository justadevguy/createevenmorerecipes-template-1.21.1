package com.more_recipes.even_more_recipes.thermal;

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
 * The Thermal Mechanism, the heat and fluid sibling of the Logistics Mechanism, and the Forged Bronze Sheet it is
 * built from. Both are made by Create sequenced assembly (recipe/sequenced_assembly/): the Forged Bronze Sheet from a
 * Bronze Sheet (lava, press, water, three loops) and the Thermal Mechanism from a Precision Mechanism plus Forged
 * Bronze Sheets. Later stages make the Thermal Mechanism gate the Bronze and Steel tier items, the Centrifuge, the Fan
 * Extension, steam engines and so on.
 */
public final class Thermal {
    public static final DeferredItem<Item> FORGED_BRONZE_SHEET =
        CreateEvenMoreRecipes.ITEMS.registerSimpleItem("forged_bronze_sheet");
    public static final DeferredItem<SequencedAssemblyItem> INCOMPLETE_FORGED_BRONZE_SHEET =
        CreateEvenMoreRecipes.ITEMS.registerItem("incomplete_forged_bronze_sheet", SequencedAssemblyItem::new,
            new Item.Properties().stacksTo(1));
    public static final DeferredBlock<Block> FORGED_BRONZE_SHEET_BLOCK = CreateEvenMoreRecipes.BLOCKS.registerSimpleBlock(
        "forged_bronze_sheet_block",
        BlockBehaviour.Properties.ofFullCopy(Blocks.COPPER_BLOCK).mapColor(MapColor.COLOR_ORANGE));
    public static final DeferredItem<BlockItem> FORGED_BRONZE_SHEET_BLOCK_ITEM =
        CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(FORGED_BRONZE_SHEET_BLOCK);

    public static final DeferredItem<Item> THERMAL_MECHANISM =
        CreateEvenMoreRecipes.ITEMS.registerSimpleItem("thermal_mechanism");
    public static final DeferredItem<SequencedAssemblyItem> INCOMPLETE_THERMAL_MECHANISM =
        CreateEvenMoreRecipes.ITEMS.registerItem("incomplete_thermal_mechanism", SequencedAssemblyItem::new,
            new Item.Properties().stacksTo(1));

    private Thermal() {}

    /** Called from the mod constructor: loading the class adds the items and block to our registers. */
    public static void init() {}

    public static List<ItemStack> tabItems() {
        return List.of(FORGED_BRONZE_SHEET.toStack(), FORGED_BRONZE_SHEET_BLOCK_ITEM.toStack(),
            THERMAL_MECHANISM.toStack());
    }
}
