package com.more_recipes.even_more_recipes.ironworks.cookware;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * I12: Cookware — Dutch Oven, Griddle, Kettle and buffed foods.
 */
public final class Cookware {

    public static final DeferredBlock<Block> DUTCH_OVEN = CreateEvenMoreRecipes.BLOCKS.register(
        "dutch_oven",
        () -> new Block(BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_GRAY)
            .strength(3.0f, 6.0f)
            .sound(SoundType.METAL)
            .requiresCorrectToolForDrops()
            .noOcclusion()));

    public static final DeferredItem<BlockItem> DUTCH_OVEN_ITEM = CreateEvenMoreRecipes.ITEMS.register(
        "dutch_oven",
        () -> new BlockItem(DUTCH_OVEN.get(), new Item.Properties()));

    public static final DeferredBlock<Block> CAST_IRON_GRIDDLE = CreateEvenMoreRecipes.BLOCKS.register(
        "cast_iron_griddle",
        () -> new Block(BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_GRAY)
            .strength(3.0f, 6.0f)
            .sound(SoundType.METAL)
            .requiresCorrectToolForDrops()
            .noOcclusion()));

    public static final DeferredItem<BlockItem> CAST_IRON_GRIDDLE_ITEM = CreateEvenMoreRecipes.ITEMS.register(
        "cast_iron_griddle",
        () -> new BlockItem(CAST_IRON_GRIDDLE.get(), new Item.Properties()));

    public static final DeferredBlock<Block> CAST_IRON_KETTLE = CreateEvenMoreRecipes.BLOCKS.register(
        "cast_iron_kettle",
        () -> new Block(BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_GRAY)
            .strength(3.0f, 6.0f)
            .sound(SoundType.METAL)
            .requiresCorrectToolForDrops()
            .noOcclusion()));

    public static final DeferredItem<BlockItem> CAST_IRON_KETTLE_ITEM = CreateEvenMoreRecipes.ITEMS.register(
        "cast_iron_kettle",
        () -> new BlockItem(CAST_IRON_KETTLE.get(), new Item.Properties()));

    public static final DeferredItem<Item> CAST_IRON_STEW = CreateEvenMoreRecipes.ITEMS.register(
        "cast_iron_stew",
        () -> new Item(new Item.Properties().food(new FoodProperties.Builder()
            .nutrition(8)
            .saturationModifier(0.8f)
            .effect(() -> new MobEffectInstance(MobEffects.REGENERATION, 200, 0), 1.0f)
            .build())));

    public static final DeferredItem<Item> GRIDDLED_STEAK = CreateEvenMoreRecipes.ITEMS.register(
        "griddled_steak",
        () -> new Item(new Item.Properties().food(new FoodProperties.Builder()
            .nutrition(10)
            .saturationModifier(0.9f)
            .effect(() -> new MobEffectInstance(MobEffects.DAMAGE_BOOST, 600, 0), 1.0f)
            .build())));

    public static final DeferredItem<Item> SPICED_TEA = CreateEvenMoreRecipes.ITEMS.register(
        "spiced_tea",
        () -> new Item(new Item.Properties().food(new FoodProperties.Builder()
            .nutrition(4)
            .saturationModifier(0.6f)
            .alwaysEdible()
            .effect(() -> new MobEffectInstance(MobEffects.DIG_SPEED, 600, 0), 1.0f)
            .build())));

    private Cookware() {}

    public static void init() {}

    public static List<ItemStack> tabItems() {
        return List.of(
            new ItemStack(DUTCH_OVEN_ITEM.get()),
            new ItemStack(CAST_IRON_GRIDDLE_ITEM.get()),
            new ItemStack(CAST_IRON_KETTLE_ITEM.get()),
            new ItemStack(CAST_IRON_STEW.get()),
            new ItemStack(GRIDDLED_STEAK.get()),
            new ItemStack(SPICED_TEA.get()));
    }
}
