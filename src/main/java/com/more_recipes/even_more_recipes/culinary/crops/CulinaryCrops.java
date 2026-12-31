package com.more_recipes.even_more_recipes.culinary.crops;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemNameBlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * The ten Culinary crops (chat 1 of the Culinary update; {@code guide/systems/culinary.md}). Each row below becomes a
 * {@link CulinaryCropBlock} {@code <id>_plant}, a produce item, and (unless the produce is its own seed) a seed item. The table
 * is mirrored by {@code tools/culinary/culinary_table.py}, which writes the assets, loot tables and tags; {@code check_food.py}
 * compares the two.
 *
 * <ul>
 * <li>{@code tomato}, {@code corn}, {@code chili}, {@code lettuce}, {@code cucumber}, {@code vanilla}: a separate seed item.</li>
 * <li>{@code rice}, {@code onion}, {@code garlic}, {@code pepper}: the produce is planted (like carrots).</li>
 * </ul>
 */
public final class CulinaryCrops {

    public static final List<Crop> CROPS = new ArrayList<>();

    private static final BlockBehaviour.Properties CROP_PROPERTIES = BlockBehaviour.Properties.ofFullCopy(Blocks.BEETROOTS);

    // id, seed id (the produce id when it plants itself), produce id, nutrition (0: not edible), saturation, random-tick
    // slowdown (1 = like wheat), ripe height in pixels, effect (or null)
    public static final Crop TOMATO = crop("tomato", "tomato_seeds", "tomato", 2, 0.3f, 1, 14, null);
    public static final Crop RICE = crop("rice", "rice", "rice", 0, 0f, 1, 14, null);
    public static final Crop CORN = crop("corn", "corn_kernels", "corn_cob", 3, 0.4f, 2, 16, null);
    public static final Crop ONION = crop("onion", "onion", "onion", 0, 0f, 1, 10, null);
    public static final Crop CHILI = crop("chili", "chili_seeds", "chili_pepper", 1, 0.1f, 1, 12,
        new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 15 * 20, 0));
    public static final Crop LETTUCE = crop("lettuce", "lettuce_seeds", "lettuce", 2, 0.3f, 1, 8, null);
    public static final Crop GARLIC = crop("garlic", "garlic", "garlic", 0, 0f, 1, 10, null);
    public static final Crop CUCUMBER = crop("cucumber", "cucumber_seeds", "cucumber", 2, 0.3f, 1, 14, null);
    public static final Crop VANILLA = crop("vanilla", "vanilla_cuttings", "vanilla_pod", 0, 0f, 3, 16, null);
    public static final Crop PEPPER = crop("pepper", "peppercorns", "peppercorns", 0, 0f, 2, 14, null);

    private CulinaryCrops() {}

    /** One crop: the planted block, the seed item and the produce item (the same item for a crop that plants itself). */
    public static final class Crop {
        private final String id;
        private final int height, slowdown;
        private DeferredBlock<CulinaryCropBlock> plant;
        private DeferredItem<Item> seed, produce;

        private Crop(String id, int height, int slowdown) {
            this.id = id;
            this.height = height;
            this.slowdown = slowdown;
        }

        public String id() {
            return id;
        }

        public int height() {
            return height;
        }

        public int slowdown() {
            return slowdown;
        }

        public DeferredBlock<CulinaryCropBlock> plant() {
            return plant;
        }

        public Supplier<Item> seed() {
            return seed;
        }

        public DeferredItem<Item> produce() {
            return produce;
        }

        public boolean selfSeeded() {
            return seed == produce;
        }
    }

    /** Registers one crop (also used by Culinary II's {@code FarmCrops}); every crop joins {@link #CROPS}. */
    public static Crop crop(String id, String seedId, String produceId, int nutrition, float saturation, int slowdown, int height,
                             MobEffectInstance effect) {
        Crop crop = new Crop(id, height, slowdown);
        crop.plant = CreateEvenMoreRecipes.BLOCKS.registerBlock(id + "_plant", p -> new CulinaryCropBlock(p, crop), CROP_PROPERTIES);
        Item.Properties props = new Item.Properties();
        if (nutrition > 0) {
            FoodProperties.Builder food = new FoodProperties.Builder().nutrition(nutrition).saturationModifier(saturation);
            if (effect != null)
                food.effect(effect, 1.0f);
            props = props.food(food.build());
        }
        if (seedId.equals(produceId)) {
            crop.produce = CreateEvenMoreRecipes.ITEMS.registerItem(produceId, p -> new ItemNameBlockItem(crop.plant.get(), p), props);
            crop.seed = crop.produce;
        } else {
            crop.produce = CreateEvenMoreRecipes.ITEMS.registerItem(produceId, Item::new, props);
            crop.seed = CreateEvenMoreRecipes.ITEMS.registerItem(seedId, p -> new ItemNameBlockItem(crop.plant.get(), p));
        }
        CROPS.add(crop);
        return crop;
    }

    /** Loading the class registers the blocks and items. */
    public static void init() {}

    /** Seed items of every crop (what the tall grass drops and farmers sell). */
    public static List<Item> seeds() {
        List<Item> seeds = new ArrayList<>();
        for (Crop crop : CROPS)
            seeds.add(crop.seed.get());
        return seeds;
    }

    /** Every seed, then every produce that is not its own seed. */
    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        for (Crop crop : CROPS)
            items.add(crop.seed.toStack());
        for (Crop crop : CROPS)
            if (!crop.selfSeeded())
                items.add(crop.produce.toStack());
        return items;
    }
}
