package com.more_recipes.even_more_recipes.fluids2.painter;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * The painted decor families of the Spray Painter (Fluid Expansion II X3), one block + slab + stairs per dye colour:
 * Painted Plaster, Painted Brick, Painted Tile, Painted Planks, Glossy Tile (the Clear Lacquer version of Painted Tile),
 * plus one Epoxy Floor block per colour. Ids {@code <colour>_<family>[_slab|_stairs]}; the assets and the paint target
 * files are written by {@code tools/fluids2/gen_x3_paints.py} from the same list.
 */
public final class PaintedDecor {

    /** Family id suffixes (the part after the colour); the generator has the same list. */
    public static final List<String> FAMILIES = List.of("_painted_plaster", "_painted_brick", "_painted_tile", "_painted_planks",
        "_glossy_tile");

    /** Every block of this class by id, in registration order. */
    public static final Map<String, DeferredBlock<? extends Block>> BLOCKS = new LinkedHashMap<>();
    private static final List<DeferredItem<BlockItem>> ITEMS = new ArrayList<>();

    static {
        for (DyeColor dye : DyeColor.values()) {
            for (String family : FAMILIES) {
                boolean wood = family.equals("_painted_planks");
                float hardness = family.equals("_painted_plaster") ? 1.2f : wood ? 2.0f : 1.5f;
                BlockBehaviour.Properties props = BlockBehaviour.Properties.of().mapColor(dye).strength(hardness, wood ? 3.0f : 6.0f)
                    .sound(wood ? SoundType.WOOD : SoundType.STONE);
                String id = dye.getName() + family;
                DeferredBlock<Block> full = reg(id, Block::new, props);
                reg(id + "_slab", SlabBlock::new, props);
                reg(id + "_stairs", p -> new StairBlock(full.get().defaultBlockState(), p), props);
            }
            reg(dye.getName() + "_epoxy_floor", Block::new, BlockBehaviour.Properties.of().mapColor(dye).strength(2.0f, 6.0f)
                .sound(SoundType.STONE));
        }
    }

    private PaintedDecor() {}

    private static <T extends Block> DeferredBlock<T> reg(String id, Function<BlockBehaviour.Properties, T> factory,
                                                          BlockBehaviour.Properties properties) {
        DeferredBlock<T> block = CreateEvenMoreRecipes.BLOCKS.registerBlock(id, factory, properties);
        ITEMS.add(CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(block));
        BLOCKS.put(id, block);
        return block;
    }

    /** Loading the class registers everything above. */
    public static void init() {}

    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        for (DeferredItem<BlockItem> item : ITEMS)
            items.add(item.toStack());
        return items;
    }
}
