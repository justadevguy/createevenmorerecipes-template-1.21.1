package com.more_recipes.even_more_recipes.culinary2.farm;

import com.more_recipes.even_more_recipes.culinary.crops.CulinaryCrops;
import com.more_recipes.even_more_recipes.culinary.crops.CulinaryCrops.Crop;

/**
 * The ten Culinary II crops (chat 1; {@code guide/systems/culinary-2.md}). They are registered through {@link CulinaryCrops#crop}
 * so they join {@link CulinaryCrops#CROPS}: the grass seed drop, the creative tab, JEI and Create's harvesters treat them exactly
 * like the first ten. Soybean, Ginger, Sesame, Sweet Potato and Peanut plant their own produce. The table is mirrored by
 * {@code tools/culinary2/culinary2_table.py} ({@code CROPS2}); {@code tools/check_food2.py} compares the two.
 */
public final class FarmCrops {

    // id, seed id (the produce id when it plants itself), produce id, nutrition (0: not edible), saturation, slowdown, ripe height, effect
    public static final Crop SOYBEAN = CulinaryCrops.crop("soybean", "soybeans", "soybeans", 0, 0.0f, 1, 12, null);
    public static final Crop GINGER = CulinaryCrops.crop("ginger", "ginger", "ginger", 0, 0.0f, 2, 12, null);
    public static final Crop SESAME = CulinaryCrops.crop("sesame", "sesame_seeds", "sesame_seeds", 0, 0.0f, 1, 16, null);
    public static final Crop BELL_PEPPER = CulinaryCrops.crop("bell_pepper", "bell_pepper_seeds", "bell_pepper", 2, 0.3f, 1, 12, null);
    public static final Crop EGGPLANT = CulinaryCrops.crop("eggplant", "eggplant_seeds", "eggplant", 2, 0.2f, 1, 14, null);
    public static final Crop CABBAGE = CulinaryCrops.crop("cabbage", "cabbage_seeds", "cabbage", 2, 0.3f, 1, 8, null);
    public static final Crop SPINACH = CulinaryCrops.crop("spinach", "spinach_seeds", "spinach", 2, 0.3f, 1, 8, null);
    public static final Crop ZUCCHINI = CulinaryCrops.crop("zucchini", "zucchini_seeds", "zucchini", 2, 0.3f, 1, 12, null);
    public static final Crop SWEET_POTATO = CulinaryCrops.crop("sweet_potato", "sweet_potato", "sweet_potato", 2, 0.3f, 1, 10, null);
    public static final Crop PEANUT = CulinaryCrops.crop("peanut", "peanuts", "peanuts", 1, 0.1f, 2, 8, null);

    private FarmCrops() {}

    /** Loading the class registers the blocks and items. */
    public static void init() {}
}
