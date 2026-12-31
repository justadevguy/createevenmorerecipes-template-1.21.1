package com.more_recipes.even_more_recipes.culinary.crops;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.culinary2.farm.FarmBushes;
import com.more_recipes.even_more_recipes.util.TradeKit;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;

/** Table lines written by tools/tables/gen_crops.py: never edit them by hand, add an entry to tools/tables/crops_table.py instead. */
public final class GeneratedCrops {

    private GeneratedCrops() {}

    /** Registers everything; called once by the mod constructor. */
    public static void init() {
        // <table>
        wild("wild_cassava_plant", CulinaryCrops.crop("cassava", "cassava_cuttings", "cassava", 0, 0f, 2, 15, null));
        TradeKit.buys("minecraft:farmer", 1, "createevenmorerecipes:cassava", 20, 1);
        TradeKit.sells("wanderer", 1, "createevenmorerecipes:cassava_cuttings", 2, 1);
        wild("wild_taro_plant", CulinaryCrops.crop("taro", "taro", "taro", 0, 0f, 1, 12, null));
        TradeKit.buys("minecraft:farmer", 2, "createevenmorerecipes:taro", 20, 1);
        TradeKit.sells("wanderer", 1, "createevenmorerecipes:taro", 2, 1);
        wild("wild_gloomroot_plant", CulinaryCrops.crop("gloomroot", "gloomroot_seeds", "gloomroot", 0, 0f, 1, 13, null));
        TradeKit.sells("wanderer", 1, "createevenmorerecipes:gloomroot_seeds", 2, 1);
        FarmBushes.bush("warding_herb_bush", "warding_herb_cuttings", "warding_herb", 0, 0f);
        TradeKit.sells("wanderer", 1, "createevenmorerecipes:warding_herb_cuttings", 2, 2);
        TradeKit.buys("minecraft:farmer", 3, "createevenmorerecipes:warding_herb", 18, 1);
        // </table>
    }

    /** The plant that grows wild and gives the crop's first seeds. */
    private static void wild(String id, CulinaryCrops.Crop crop) {
        CreateEvenMoreRecipes.BLOCKS.registerBlock(id, properties -> new WildCropBlock(properties, crop.seed()),
            BlockBehaviour.Properties.ofFullCopy(Blocks.DANDELION));
    }
}
