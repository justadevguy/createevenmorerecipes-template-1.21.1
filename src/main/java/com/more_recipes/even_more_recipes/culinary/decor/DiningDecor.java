package com.more_recipes.even_more_recipes.culinary.decor;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Culinary chat 5: the dining decor set (Dining Table, Dining Chair, Bar Stool, Bistro Table, Plate Setting, Bakery Counter, Market
 * Stall, Striped Awning). Pure decoration; the boxes of {@link DiningPieces} are both model and shape. Chairs and stools cannot be sat on.
 */
public final class DiningDecor {

    private static final Map<String, DeferredBlock<Block>> BLOCKS = new LinkedHashMap<>();
    private static final Map<String, DeferredItem<BlockItem>> ITEMS = new LinkedHashMap<>();

    static {
        for (DiningPieces.Piece piece : DiningPieces.ALL) {
            BlockBehaviour.Properties props = BlockBehaviour.Properties.of().strength(1.5f).noOcclusion()
                .mapColor(piece.ceramic() ? MapColor.TERRACOTTA_WHITE : MapColor.WOOD)
                .sound(piece.ceramic() ? SoundType.STONE : SoundType.WOOD);
            DeferredBlock<Block> block = CreateEvenMoreRecipes.BLOCKS.registerBlock(piece.id(),
                p -> piece.facing() ? new DiningBlock.Facing(p, piece) : new DiningBlock(p, piece), props);
            BLOCKS.put(piece.id(), block);
            ITEMS.put(piece.id(), CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(block));
        }
    }

    private DiningDecor() {}

    /** Loading the class registers the blocks and items. */
    public static void init() {}

    public static java.util.Set<String> ids() {
        return ITEMS.keySet();
    }

    public static ItemStack stack(String id) {
        return ITEMS.get(id).toStack();
    }

    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        ITEMS.values().forEach(item -> items.add(item.toStack()));
        return items;
    }
}
