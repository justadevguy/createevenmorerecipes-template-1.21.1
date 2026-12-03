package com.more_recipes.even_more_recipes.blazesteel;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.ore_processing.OreProcessing;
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
 * Blazesteel, the metal above Steel (tags c:ingots/blazesteel, c:plates/blazesteel), and the Ignition Core line
 * it needs. Every step is a data-pack recipe on
 * Create's machines or our fans (recipe/<type>/blazesteel/):
 * <ol>
 *   <li>Crushing Wheels: Magma Block -> Cinder Dust</li>
 *   <li>Mixer, superheated: Cinder Dust + Blaze Powder + Lava -> Molten Blaze (a bucketless fluid)</li>
 *   <li>Compacting, heated: Nether Quartz + Molten Blaze -> Ember Quartz</li>
 *   <li>Bulk Melting: Ember Quartz -> Tempered Ember Quartz</li>
 *   <li>Sequenced Assembly on a Steel Sheet (deploy Tempered Ember Quartz, fill Molten Blaze, press) -> Ignition Core</li>
 * </ol>
 */
public final class Blazesteel {
    /** Molten Blaze's tint over the shared slurry textures. */
    public static final int MOLTEN_BLAZE_TINT = 0xFFFF8A26;

    public static final DeferredItem<Item> CINDER_DUST = hotItem("cinder_dust");
    public static final OreProcessing.Slurry MOLTEN_BLAZE = OreProcessing.slurry("molten_blaze", MOLTEN_BLAZE_TINT, true);
    public static final DeferredItem<Item> EMBER_QUARTZ = hotItem("ember_quartz");
    public static final DeferredItem<Item> TEMPERED_EMBER_QUARTZ = hotItem("tempered_ember_quartz");
    public static final DeferredItem<Item> IGNITION_CORE = hotItem("ignition_core");
    public static final DeferredItem<SequencedAssemblyItem> INCOMPLETE_IGNITION_CORE =
        CreateEvenMoreRecipes.ITEMS.registerItem("incomplete_ignition_core", SequencedAssemblyItem::new,
            new Item.Properties().stacksTo(1).fireResistant());

    // The metal: 4 Steel + 2 Netherite Scrap + 4 Blaze Powder + 1 Ignition Core make a Blend (superheated mixer),
    // and only Bulk Fluxing (an Ultra-heated Extreme Blaze Burner) turns a Blend into 4 ingots. The Blend has no
    // smelting or blasting recipe, so Ultra heat is the only way in. Sheets and sheet blocks mirror Steel's.
    public static final DeferredItem<Item> BLEND = hotItem("blazesteel_blend");
    public static final DeferredItem<Item> INGOT = hotItem("blazesteel_ingot");
    public static final DeferredItem<Item> SHEET = hotItem("blazesteel_sheet");
    public static final DeferredBlock<Block> SHEET_BLOCK = CreateEvenMoreRecipes.BLOCKS.registerSimpleBlock(
        "blazesteel_sheet_block",
        BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).mapColor(MapColor.COLOR_ORANGE));
    public static final DeferredItem<BlockItem> SHEET_BLOCK_ITEM =
        CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(SHEET_BLOCK, new Item.Properties().fireResistant());

    private Blazesteel() {}

    private static DeferredItem<Item> hotItem(String id) {
        return CreateEvenMoreRecipes.ITEMS.registerSimpleItem(id, new Item.Properties().fireResistant());
    }

    /** Called from the mod constructor: loading the class adds the items, block and fluid to our registers. */
    public static void init() {}

    public static List<ItemStack> tabItems() {
        return List.of(CINDER_DUST.toStack(), EMBER_QUARTZ.toStack(), TEMPERED_EMBER_QUARTZ.toStack(),
            IGNITION_CORE.toStack(), BLEND.toStack(), INGOT.toStack(), SHEET.toStack(), SHEET_BLOCK_ITEM.toStack());
    }
}
