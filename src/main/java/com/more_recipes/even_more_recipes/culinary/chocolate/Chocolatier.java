package com.more_recipes.even_more_recipes.culinary.chocolate;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.neoforge.registries.DeferredBlock;

/**
 * Chocolatier II (Dessert Expansion chat 2): the assortment box, the fondue pot and the four chocolate sculptures. The Enrober is in
 * {@link Chocolate}, the pralines, coated treats and surprise egg in {@link ChocolateFoods}.
 */
public final class Chocolatier {

    private static final List<Supplier<ItemStack>> TAB = new ArrayList<>();

    public static final DeferredBlock<AssortmentBoxBlock> ASSORTMENT_BOX = block("chocolate_assortment_box",
        props -> new AssortmentBoxBlock(props, List.of(ChocolateFoods.CARAMEL_PRALINE::get, ChocolateFoods.HONEY_PRALINE::get,
            ChocolateFoods.BERRY_PRALINE::get, ChocolateFoods.MATCHA_PRALINE::get, ChocolateFoods.ENROBED_MARSHMALLOW::get,
            ChocolateFoods.ENROBED_SHORTBREAD::get, ChocolateFoods.ENROBED_APPLE::get)),
        MapColor.COLOR_RED, SoundType.WOOD, new Item.Properties().stacksTo(1));
    public static final DeferredBlock<FonduePotBlock> FONDUE_POT = block("chocolate_fondue_pot", FonduePotBlock::new,
        MapColor.COLOR_ORANGE, SoundType.COPPER, new Item.Properties());
    public static final DeferredBlock<SculptureBlock> BUNNY = sculpture("chocolate_bunny", MapColor.TERRACOTTA_BROWN);
    public static final DeferredBlock<SculptureBlock> SWAN = sculpture("chocolate_swan", MapColor.SAND);
    public static final DeferredBlock<SculptureBlock> CASTLE = sculpture("chocolate_castle", MapColor.COLOR_BROWN);
    public static final DeferredBlock<SculptureBlock> HEART = sculpture("chocolate_heart", MapColor.COLOR_PINK);

    private Chocolatier() {}

    private static DeferredBlock<SculptureBlock> sculpture(String id, MapColor colour) {
        return block(id, SculptureBlock::new, colour, SoundType.WOOD, new Item.Properties());
    }

    private static <B extends Block> DeferredBlock<B> block(String id, java.util.function.Function<BlockBehaviour.Properties, B> factory,
            MapColor colour, SoundType sound, Item.Properties item) {
        DeferredBlock<B> block = CreateEvenMoreRecipes.BLOCKS.registerBlock(id, factory,
            BlockBehaviour.Properties.of().mapColor(colour).noOcclusion().strength(0.5f).sound(sound).pushReaction(PushReaction.DESTROY));
        var blockItem = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(block, item);
        TAB.add(() -> blockItem.toStack());
        return block;
    }

    /** Loading the class registers the blocks and items. */
    public static void init() {}

    public static List<ItemStack> tabItems() {
        return TAB.stream().map(Supplier::get).toList();
    }
}
