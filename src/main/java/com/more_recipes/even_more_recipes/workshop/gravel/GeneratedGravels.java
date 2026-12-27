package com.more_recipes.even_more_recipes.workshop.gravel;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import net.minecraft.util.ColorRGBA;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ColoredFallingBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

/** Table lines written by tools/tables/gen_sift_gravels.py: never edit them by hand, add to tools/tables/sift_gravels_table.py. */
public final class GeneratedGravels {

    public static final List<DeferredBlock<ColoredFallingBlock>> BLOCKS = new ArrayList<>();
    public static final List<DeferredItem<BlockItem>> ITEMS = new ArrayList<>();

    static {
        // <table>
        // </table>
    }

    private GeneratedGravels() {}

    private static void gravel(String id, int dust, MapColor map) {
        DeferredBlock<ColoredFallingBlock> block = CreateEvenMoreRecipes.BLOCKS.registerBlock(id,
            p -> new ColoredFallingBlock(new ColorRGBA(0xFF000000 | dust), p),
            BlockBehaviour.Properties.ofFullCopy(Blocks.GRAVEL).mapColor(map));
        BLOCKS.add(block);
        ITEMS.add(CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(block));
    }
}
