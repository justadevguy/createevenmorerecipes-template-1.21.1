package com.more_recipes.even_more_recipes.fluids2.decor;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.fluids2.cask.Casks;
import com.more_recipes.even_more_recipes.nature.NatureDecor.ShapedBlock;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Cellar decor (Fluid Expansion II X1b, no block entity): a Bar Counter and a Bar Stool in each of the five cask woods and
 * the Bottle Rack. Purely decorative (the stool cannot be sat on). Recipes are vanilla-only and generated.
 */
public final class CellarDecor {

    private static final VoxelShape COUNTER = Shapes.or(Block.box(0, 13, 0, 16, 16, 16), Block.box(1, 0, 1, 15, 13, 15));
    private static final VoxelShape STOOL = Shapes.or(Block.box(3, 10, 3, 13, 13, 13), Block.box(7, 1, 7, 9, 10, 9),
        Block.box(4, 0, 4, 12, 1, 12));
    private static final VoxelShape RACK = Block.box(0, 0, 1, 16, 16, 15);

    public static final Map<String, DeferredBlock<ShapedBlock>> COUNTERS = new LinkedHashMap<>();
    public static final Map<String, DeferredItem<BlockItem>> COUNTER_ITEMS = new LinkedHashMap<>();
    public static final Map<String, DeferredBlock<ShapedBlock>> STOOLS = new LinkedHashMap<>();
    public static final Map<String, DeferredItem<BlockItem>> STOOL_ITEMS = new LinkedHashMap<>();

    static {
        for (String wood : Casks.WOODS) {
            MapColor colour = switch (wood) {
                case "spruce" -> MapColor.PODZOL;
                case "dark_oak" -> MapColor.COLOR_BROWN;
                case "cherry" -> MapColor.TERRACOTTA_WHITE;
                case "acacia" -> MapColor.COLOR_ORANGE;
                default -> MapColor.WOOD;
            };
            DeferredBlock<ShapedBlock> counter = CreateEvenMoreRecipes.BLOCKS.registerBlock(wood + "_bar_counter",
                p -> new ShapedBlock(p, COUNTER), props(colour));
            COUNTERS.put(wood, counter);
            COUNTER_ITEMS.put(wood, CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(counter));
            DeferredBlock<ShapedBlock> stool = CreateEvenMoreRecipes.BLOCKS.registerBlock(wood + "_bar_stool",
                p -> new ShapedBlock(p, STOOL), props(colour));
            STOOLS.put(wood, stool);
            STOOL_ITEMS.put(wood, CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(stool));
        }
    }

    public static final DeferredBlock<ShapedBlock> BOTTLE_RACK = CreateEvenMoreRecipes.BLOCKS.registerBlock("bottle_rack",
        p -> new ShapedBlock(p, RACK), props(MapColor.WOOD));
    public static final DeferredItem<BlockItem> BOTTLE_RACK_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(BOTTLE_RACK);

    private CellarDecor() {}

    private static BlockBehaviour.Properties props(MapColor colour) {
        return BlockBehaviour.Properties.of().mapColor(colour).strength(1.5f, 3f).sound(SoundType.WOOD).noOcclusion();
    }

    /** Loading the class registers the blocks and items. */
    public static void init() {}

    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        for (String wood : Casks.WOODS) {
            items.add(COUNTER_ITEMS.get(wood).toStack());
            items.add(STOOL_ITEMS.get(wood).toStack());
        }
        items.add(BOTTLE_RACK_ITEM.toStack());
        return items;
    }
}
