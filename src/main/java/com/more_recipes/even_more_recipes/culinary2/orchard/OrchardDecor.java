package com.more_recipes.even_more_recipes.culinary2.orchard;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.culinary.decor.DiningBlock;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Culinary II chat 2, orchard decor: Fruit Crate, Orchard Ladder and Picking Basket. Pure decoration; the boxes of the
 * generated {@link OrchardPieces} are both model and collision shape (the {@link DiningBlock} pattern of the dining decor).
 */
public final class OrchardDecor {

    private static final Map<String, DeferredItem<BlockItem>> ITEMS = new LinkedHashMap<>();

    static {
        for (var piece : OrchardPieces.ALL) {
            DeferredBlock<Block> block = CreateEvenMoreRecipes.BLOCKS.registerBlock(piece.id(), p -> new DiningBlock(p, piece),
                BlockBehaviour.Properties.of().strength(1.5f).noOcclusion().mapColor(MapColor.WOOD).sound(SoundType.WOOD));
            ITEMS.put(piece.id(), CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(block));
        }
    }

    private OrchardDecor() {}

    /** Loading the class registers the blocks and items. */
    public static void init() {}

    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        ITEMS.values().forEach(item -> items.add(item.toStack()));
        return items;
    }
}
