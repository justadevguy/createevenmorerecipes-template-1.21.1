package com.more_recipes.even_more_recipes.frontier2.fibre;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemNameBlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * The two fibre crops of chat 1 of the Frontier + Workshop expansion: Flax and Hemp. Each row becomes a {@link FibreCropBlock}
 * {@code <id>_plant}, a seed item and a produce item (stalks for the Retting Tank). Mirrored by {@code FIBRE_CROPS} in
 * {@code tools/frontier2/gen_f2_fibre.py}, which writes the assets, loot tables and tags.
 */
public final class FibreCrops {

    public static final List<Crop> CROPS = new ArrayList<>();

    private static final BlockBehaviour.Properties CROP_PROPERTIES = BlockBehaviour.Properties.ofFullCopy(Blocks.BEETROOTS);

    // id, seed id, produce id, random-tick slowdown (1 = like wheat), ripe height in pixels
    public static final Crop FLAX = crop("flax", "flax_seeds", "flax", 1, 14);
    public static final Crop HEMP = crop("hemp", "hemp_seeds", "hemp", 2, 16);

    private FibreCrops() {}

    /** One crop: the planted block, the seed item and the produce item. */
    public static final class Crop {
        private final String id;
        private final int height, slowdown;
        private DeferredBlock<FibreCropBlock> plant;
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

        public DeferredBlock<FibreCropBlock> plant() {
            return plant;
        }

        public Supplier<Item> seed() {
            return seed;
        }

        public DeferredItem<Item> produce() {
            return produce;
        }
    }

    private static Crop crop(String id, String seedId, String produceId, int slowdown, int height) {
        Crop crop = new Crop(id, height, slowdown);
        crop.plant = CreateEvenMoreRecipes.BLOCKS.registerBlock(id + "_plant", p -> new FibreCropBlock(p, crop), CROP_PROPERTIES);
        crop.produce = CreateEvenMoreRecipes.ITEMS.registerSimpleItem(produceId);
        crop.seed = CreateEvenMoreRecipes.ITEMS.registerItem(seedId, p -> new ItemNameBlockItem(crop.plant.get(), p));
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

    /** Every seed, then every produce. */
    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        for (Crop crop : CROPS)
            items.add(crop.seed.toStack());
        for (Crop crop : CROPS)
            items.add(crop.produce.toStack());
        return items;
    }
}
