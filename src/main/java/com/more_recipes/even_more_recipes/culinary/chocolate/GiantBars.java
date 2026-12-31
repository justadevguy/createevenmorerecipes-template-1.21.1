package com.more_recipes.even_more_recipes.culinary.chocolate;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.culinary.larder.LarderFoods;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

/** The four giant chocolate bars: placeable, seven squares each (one square is one plain bar). */
public final class GiantBars {

    private static final List<DeferredItem<BlockItem>> ITEMS = new ArrayList<>();
    private static final List<DeferredBlock<GiantBarBlock>> BLOCKS = new ArrayList<>();

    public static final DeferredBlock<GiantBarBlock> DARK =
        bar("giant_dark_chocolate_bar", MapColor.COLOR_BROWN, () -> ChocolateFoods.DARK_CHOCOLATE_BAR.get());
    public static final DeferredBlock<GiantBarBlock> MILK =
        bar("giant_milk_chocolate_bar", MapColor.TERRACOTTA_BROWN, () -> LarderFoods.CHOCOLATE_BAR.get());
    public static final DeferredBlock<GiantBarBlock> WHITE =
        bar("giant_white_chocolate_bar", MapColor.SAND, () -> LarderFoods.WHITE_CHOCOLATE_BAR.get());
    public static final DeferredBlock<GiantBarBlock> RUBY =
        bar("giant_ruby_chocolate_bar", MapColor.COLOR_PINK, () -> ChocolateFoods.RUBY_CHOCOLATE_BAR.get());

    private GiantBars() {}

    private static DeferredBlock<GiantBarBlock> bar(String id, MapColor colour, Supplier<Item> square) {
        DeferredBlock<GiantBarBlock> block = CreateEvenMoreRecipes.BLOCKS.registerBlock(id, props -> new GiantBarBlock(props, square),
            BlockBehaviour.Properties.of().mapColor(colour).forceSolidOn().strength(0.5f).sound(SoundType.WOOD)
                .pushReaction(PushReaction.DESTROY));
        BLOCKS.add(block);
        ITEMS.add(CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(block, new Item.Properties().stacksTo(1)));
        return block;
    }

    /** Loading the class registers the blocks and items. */
    public static void init() {}

    public static List<ItemStack> tabItems() {
        return ITEMS.stream().map(DeferredItem::toStack).toList();
    }
}
