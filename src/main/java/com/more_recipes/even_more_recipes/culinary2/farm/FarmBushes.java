package com.more_recipes.even_more_recipes.culinary2.farm;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Supplier;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.culinary.crops.PerennialBlock;

import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemNameBlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Culinary II chat 1: three berry bushes (Strawberry, Blueberry, Raspberry; the berries are foods) and four herbs (Basil, Mint,
 * Rosemary, Thyme; not edible, kept in a Spice Rack). All seven are {@link PerennialBlock}s like the Tea Bush: right click a ripe
 * plant, it grows back from stage 1, and Create's Mechanical Harvester and the Crop Harvester handle them. Mirrored by
 * {@code culinary2_table.PERENNIALS2}.
 */
public final class FarmBushes {

    private static final BlockBehaviour.Properties PROPERTIES = BlockBehaviour.Properties.ofFullCopy(Blocks.SWEET_BERRY_BUSH);

    /** One plant: its block, the cuttings that plant it and the produce it bears. */
    public record Bush(String id, DeferredBlock<PerennialBlock> block, DeferredItem<Item> cuttings, DeferredItem<Item> produce) {}

    public static final List<Bush> BUSHES = new ArrayList<>();

    // block id, cuttings id, produce id, nutrition (0: not edible), saturation
    public static final Bush STRAWBERRY = bush("strawberry_bush", "strawberry_cuttings", "strawberry", 2, 0.3f);
    public static final Bush BLUEBERRY = bush("blueberry_bush", "blueberry_cuttings", "blueberries", 2, 0.3f);
    public static final Bush RASPBERRY = bush("raspberry_bush", "raspberry_cuttings", "raspberries", 2, 0.3f);
    public static final Bush BASIL = bush("basil_bush", "basil_cuttings", "basil", 0, 0f);
    public static final Bush MINT = bush("mint_bush", "mint_cuttings", "mint", 0, 0f);
    public static final Bush ROSEMARY = bush("rosemary_bush", "rosemary_cuttings", "rosemary", 0, 0f);
    public static final Bush THYME = bush("thyme_bush", "thyme_cuttings", "thyme", 0, 0f);

    private FarmBushes() {}

    /** Registers one bush; every bush joins {@link #BUSHES}. */
    public static Bush bush(String id, String cuttingsId, String produceId, int nutrition, float saturation) {
        DeferredItem<Item> produce = nutrition > 0
            ? CreateEvenMoreRecipes.ITEMS.registerItem(produceId, Item::new, new Item.Properties()
                .food(new FoodProperties.Builder().nutrition(nutrition).saturationModifier(saturation).build()))
            : CreateEvenMoreRecipes.ITEMS.registerSimpleItem(produceId);
        AtomicReference<Supplier<Item>> cuttings = new AtomicReference<>();
        DeferredBlock<PerennialBlock> block = CreateEvenMoreRecipes.BLOCKS.registerBlock(id,
            p -> new PerennialBlock(p, produce, () -> cuttings.get().get()), PROPERTIES);
        DeferredItem<Item> cut = CreateEvenMoreRecipes.ITEMS.registerItem(cuttingsId, p -> new ItemNameBlockItem(block.get(), p));
        cuttings.set(cut);
        Bush bush = new Bush(id, block, cut, produce);
        BUSHES.add(bush);
        return bush;
    }

    /** Loading the class registers the blocks and items. */
    public static void init() {}

    /** Every cutting, then every produce. */
    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        for (Bush bush : BUSHES)
            items.add(bush.cuttings().toStack());
        for (Bush bush : BUSHES)
            items.add(bush.produce().toStack());
        return items;
    }
}
