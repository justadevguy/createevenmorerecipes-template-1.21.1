package com.more_recipes.even_more_recipes.culinary;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Supplier;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.culinary.bakery.FlavorCakeBlock;
import com.more_recipes.even_more_recipes.culinary.chocolate.GiantBarBlock;
import com.more_recipes.even_more_recipes.culinary2.dining.FeastBlock;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Placeable foods of the one-line food table (the "servings" option of tools/culinary/foods_table.py): a cake or a giant bar gives
 * seven slices (by hand or with a Cake Knife), a feast six servings (by hand or onto a Dinner Plate).
 */
public final class Servings {

    private static final List<DeferredItem<BlockItem>> ITEMS = new ArrayList<>();

    private Servings() {}

    public static DeferredBlock<Block> cake(String id, Supplier<Item> serving) {
        return block(id, serving, FlavorCakeBlock::new, SoundType.WOOL);
    }

    public static DeferredBlock<Block> bar(String id, Supplier<Item> serving) {
        return block(id, serving, GiantBarBlock::new, SoundType.WOOD);
    }

    public static DeferredBlock<Block> feast(String id, Supplier<Item> serving) {
        return block(id, serving, FeastBlock::new, SoundType.WOOD);
    }

    private static DeferredBlock<Block> block(String id, Supplier<Item> serving,
                                              BiFunction<BlockBehaviour.Properties, Supplier<Item>, Block> factory, SoundType sound) {
        DeferredBlock<Block> block = CreateEvenMoreRecipes.BLOCKS.registerBlock(id, props -> factory.apply(props, serving),
            BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).forceSolidOn().strength(0.5f).sound(sound)
                .pushReaction(PushReaction.DESTROY));
        ITEMS.add(CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(block, new Item.Properties().stacksTo(1)));
        return block;
    }

    public static List<ItemStack> tabItems() {
        return ITEMS.stream().map(DeferredItem::toStack).toList();
    }
}
