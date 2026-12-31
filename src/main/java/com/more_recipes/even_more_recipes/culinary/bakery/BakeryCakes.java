package com.more_recipes.even_more_recipes.culinary.bakery;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.culinary.kitchen.Dishes;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * The eight placeable flavour cakes of Bakery chat 1 and the Cake Knife. A cake is a {@link FlavorCakeBlock} (stacks to 1 as an item),
 * made in the Decorating Station from sponge layers, toppings and a frosting; cut into 7 slices with a Mechanical Saw (as an item) or
 * the Cake Knife (placed). The table is {@code CAKES} in {@code tools/culinary/culinary_bakery_table.py}. Carrot Cake's slice is the
 * existing {@code carrot_cake_slice}.
 */
public final class BakeryCakes {

    private static final List<DeferredBlock<FlavorCakeBlock>> CAKES = new ArrayList<>();
    private static final List<DeferredItem<BlockItem>> CAKE_ITEMS = new ArrayList<>();

    public static final DeferredItem<Item> CAKE_KNIFE = CreateEvenMoreRecipes.ITEMS.registerItem("cake_knife", CakeKnifeItem::new,
        new Item.Properties().stacksTo(1).durability(128));

    public static final DeferredBlock<FlavorCakeBlock> VANILLA_CAKE = cake("vanilla_cake", MapColor.SAND, () -> BakeryFoods.VANILLA_CAKE_SLICE.get());
    public static final DeferredBlock<FlavorCakeBlock> CHOCOLATE_CAKE = cake("chocolate_cake", MapColor.COLOR_BROWN, () -> BakeryFoods.CHOCOLATE_CAKE_SLICE.get());
    public static final DeferredBlock<FlavorCakeBlock> CARROT_CAKE = cake("carrot_cake", MapColor.COLOR_ORANGE, () -> Dishes.CARROT_CAKE_SLICE.get());
    public static final DeferredBlock<FlavorCakeBlock> RED_VELVET_CAKE = cake("red_velvet_cake", MapColor.COLOR_RED, () -> BakeryFoods.RED_VELVET_CAKE_SLICE.get());
    public static final DeferredBlock<FlavorCakeBlock> HONEY_CAKE = cake("honey_cake", MapColor.GOLD, () -> BakeryFoods.HONEY_CAKE_SLICE.get());
    public static final DeferredBlock<FlavorCakeBlock> CHEESECAKE = cake("cheesecake", MapColor.TERRACOTTA_YELLOW, () -> BakeryFoods.CHEESECAKE_SLICE.get());
    public static final DeferredBlock<FlavorCakeBlock> STRAWBERRY_CAKE = cake("strawberry_cake", MapColor.COLOR_PINK, () -> BakeryFoods.STRAWBERRY_CAKE_SLICE.get());
    public static final DeferredBlock<FlavorCakeBlock> BLACK_FOREST_CAKE = cake("black_forest_cake", MapColor.TERRACOTTA_BROWN, () -> BakeryFoods.BLACK_FOREST_CAKE_SLICE.get());

    private BakeryCakes() {}

    private static DeferredBlock<FlavorCakeBlock> cake(String id, MapColor colour, Supplier<Item> slice) {
        DeferredBlock<FlavorCakeBlock> block = CreateEvenMoreRecipes.BLOCKS.registerBlock(id, props -> new FlavorCakeBlock(props, slice),
            BlockBehaviour.Properties.of().mapColor(colour).forceSolidOn().strength(0.5f).sound(SoundType.WOOL).pushReaction(
                net.minecraft.world.level.material.PushReaction.DESTROY));
        CAKES.add(block);
        CAKE_ITEMS.add(CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(block, new Item.Properties().stacksTo(1)));
        return block;
    }

    /** Loading the class registers the blocks and items. */
    public static void init() {}

    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        items.add(CAKE_KNIFE.toStack());
        for (DeferredItem<BlockItem> item : CAKE_ITEMS)
            items.add(item.toStack());
        return items;
    }
}
