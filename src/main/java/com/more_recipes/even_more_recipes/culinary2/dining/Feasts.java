package com.more_recipes.even_more_recipes.culinary2.dining;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.workshop.Workshop;
import com.simibubi.create.api.behaviour.display.DisplaySource;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * The six placeable Feasts of Culinary II chat 5 (the table is {@code FEASTS} in {@code tools/culinary2/culinary2_table.py}): Roast Turkey,
 * Pot Roast, Paella Pan, Hot Pot, Fondue Set and Sushi Boat. Each is a {@link FeastBlock} (one item per stack) made in the Plating Station
 * from a Dinner Plate and four ingredients; its six servings are the dishes of {@link FeastFoods}.
 */
public final class Feasts {

    private static final List<DeferredBlock<FeastBlock>> BLOCKS = new ArrayList<>();
    private static final List<DeferredItem<BlockItem>> ITEMS = new ArrayList<>();

    public static final DeferredBlock<FeastBlock> ROAST_TURKEY = feast("roast_turkey", MapColor.COLOR_ORANGE, () -> FeastFoods.SLICED_TURKEY.get());
    public static final DeferredBlock<FeastBlock> POT_ROAST = feast("pot_roast", MapColor.COLOR_BROWN, () -> FeastFoods.POT_ROAST_PLATE.get());
    public static final DeferredBlock<FeastBlock> PAELLA_PAN = feast("paella_pan", MapColor.GOLD, () -> FeastFoods.PAELLA_PORTION.get());
    public static final DeferredBlock<FeastBlock> HOT_POT = feast("hot_pot", MapColor.COLOR_RED, () -> FeastFoods.HOT_POT_BOWL.get());
    public static final DeferredBlock<FeastBlock> FONDUE_SET = feast("fondue_set", MapColor.TERRACOTTA_YELLOW, () -> FeastFoods.FONDUE_SKEWER.get());
    public static final DeferredBlock<FeastBlock> SUSHI_BOAT = feast("sushi_boat", MapColor.WOOD, () -> FeastFoods.SUSHI_SAMPLER.get());

    /** The Display Link source of every placed Feast (the servings left). */
    public static final DeferredHolder<DisplaySource, FeastDisplaySource> DISPLAY_SOURCE =
        Workshop.DISPLAY_SOURCES.register("feast", FeastDisplaySource::new);

    private Feasts() {}

    private static DeferredBlock<FeastBlock> feast(String id, MapColor colour, Supplier<Item> serving) {
        DeferredBlock<FeastBlock> block = CreateEvenMoreRecipes.BLOCKS.registerBlock(id, props -> new FeastBlock(props, serving),
            BlockBehaviour.Properties.of().mapColor(colour).forceSolidOn().noOcclusion().strength(0.5f).sound(SoundType.WOOD)
                .pushReaction(PushReaction.DESTROY));
        BLOCKS.add(block);
        ITEMS.add(CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(block, new Item.Properties().stacksTo(1)));
        return block;
    }

    /** Loading the class registers the blocks and items. */
    public static void init() {}

    /** In {@code commonSetup}'s {@code enqueueWork}: a Display Link can read the servings of every Feast. */
    public static void commonSetup() {
        for (DeferredBlock<FeastBlock> block : BLOCKS)
            DisplaySource.BY_BLOCK.add(block.get(), DISPLAY_SOURCE.get());
    }

    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        for (DeferredItem<BlockItem> item : ITEMS)
            items.add(item.toStack());
        return items;
    }
}
