package com.more_recipes.even_more_recipes.fluids.decor;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * F11b: Poured Concrete in the 16 dye colours (block, slab, stairs, wall), Reinforced Concrete (blast resistance 1200)
 * and the Concrete Barrier (plain and hazard-striped). The Formwork makes the blocks. Ids mirror
 * {@code tools/fluids/gen_concrete.py}, which writes the assets, tags, lang and recipes.
 */
public final class ConcreteDecor {

    /** The four blocks of one concrete family. */
    public record Family(DeferredBlock<Block> block, DeferredBlock<SlabBlock> slab, DeferredBlock<StairBlock> stairs,
                         DeferredBlock<WallBlock> wall) {}

    private static final List<DeferredItem<BlockItem>> ITEMS = new ArrayList<>();

    public static final Map<DyeColor, Family> POURED = new EnumMap<>(DyeColor.class);
    public static final Family REINFORCED;
    public static final DeferredBlock<Block> REINFORCED_CONCRETE;
    public static final DeferredBlock<ConcreteBarrierBlock> CONCRETE_BARRIER;
    public static final DeferredBlock<ConcreteBarrierBlock> CONCRETE_BARRIER_STRIPED;

    private static <B extends Block> DeferredBlock<B> block(String id, Function<BlockBehaviour.Properties, B> factory,
                                                            BlockBehaviour.Properties props) {
        DeferredBlock<B> block = CreateEvenMoreRecipes.BLOCKS.registerBlock(id, factory, props);
        ITEMS.add(CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(block));
        return block;
    }

    private static Family family(String base, String stem, BlockBehaviour.Properties props) {
        DeferredBlock<Block> full = block(base, Block::new, props);
        DeferredBlock<StairBlock> stairs = block(stem + "_stairs", p -> new StairBlock(full.get().defaultBlockState(), p), props);
        DeferredBlock<SlabBlock> slab = block(stem + "_slab", SlabBlock::new, props);
        DeferredBlock<WallBlock> wall = block(stem + "_wall", WallBlock::new, props);
        return new Family(full, slab, stairs, wall);
    }

    static {
        for (DyeColor colour : DyeColor.values()) {
            String id = colour.getName() + "_poured_concrete";
            POURED.put(colour, family(id, id, BlockBehaviour.Properties.ofFullCopy(Blocks.GRAY_CONCRETE)
                .mapColor(colour.getMapColor()).strength(1.8f, 6.0f)));
        }
        REINFORCED = family("reinforced_concrete", "reinforced_concrete", BlockBehaviour.Properties.ofFullCopy(Blocks.GRAY_CONCRETE)
            .mapColor(MapColor.COLOR_GRAY).strength(3.0f, 1200.0f));
        REINFORCED_CONCRETE = REINFORCED.block();
        BlockBehaviour.Properties barrier = BlockBehaviour.Properties.ofFullCopy(Blocks.GRAY_CONCRETE)
            .mapColor(MapColor.COLOR_GRAY).strength(2.5f, 30.0f).noOcclusion();
        CONCRETE_BARRIER = block("concrete_barrier", ConcreteBarrierBlock::new, barrier);
        CONCRETE_BARRIER_STRIPED = block("concrete_barrier_striped", ConcreteBarrierBlock::new, barrier);
    }

    private ConcreteDecor() {}

    /** From {@code FluidExpansion.init}: loading the class registers everything. */
    public static void init() {}

    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        for (DeferredItem<BlockItem> item : ITEMS)
            items.add(item.toStack());
        return items;
    }
}
