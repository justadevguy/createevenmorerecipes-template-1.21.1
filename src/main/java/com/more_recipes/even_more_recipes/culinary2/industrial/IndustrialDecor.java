package com.more_recipes.even_more_recipes.culinary2.industrial;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.culinary.decor.DiningBlock;
import com.more_recipes.even_more_recipes.culinary.decor.DiningPieces;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Culinary II chat 6, kitchen decor II: Range Hood, Stove, Prep Counter and Hanging Pot Rack. Pure decoration; the boxes of the generated
 * {@link IndustrialPieces} are both model and collision shape (the {@link DiningBlock} pattern). The Range Hood and the Stove face away from you.
 */
public final class IndustrialDecor {

    private static final Map<String, DeferredItem<BlockItem>> ITEMS = new LinkedHashMap<>();

    static {
        for (DiningPieces.Piece piece : IndustrialPieces.ALL) {
            DeferredBlock<Block> block = CreateEvenMoreRecipes.BLOCKS.registerBlock(piece.id(),
                p -> piece.facing() ? new DiningBlock.Facing(p, piece) : new DiningBlock(p, piece),
                BlockBehaviour.Properties.of().strength(2.0f).noOcclusion().mapColor(piece.ceramic() ? MapColor.METAL : MapColor.WOOD)
                    .sound(piece.ceramic() ? SoundType.METAL : SoundType.WOOD));
            ITEMS.put(piece.id(), CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(block));
        }
    }

    private IndustrialDecor() {}

    /** Loading the class registers the blocks and items. */
    public static void init() {}

    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        ITEMS.values().forEach(item -> items.add(item.toStack()));
        return items;
    }
}
