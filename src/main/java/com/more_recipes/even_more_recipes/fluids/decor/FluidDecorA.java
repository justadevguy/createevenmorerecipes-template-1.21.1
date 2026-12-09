package com.more_recipes.even_more_recipes.fluids.decor;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CarpetBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Fluid Expansion F11a decor: Varnished wood (planks, stairs, slab per wood set), Rubber Flooring, Checkered Rubber Mat and
 * Insulated Pipe Cladding. Assets and recipes come from {@code tools/fluids/gen_varnished_wood.py}, {@code gen_rubber_decor.py}
 * and {@code gen_cladding.py}; {@link #WOODS} mirrors the first generator's list.
 */
public final class FluidDecorA {

    /** The 11 wood sets with planks in 1.21.1 (no pale oak). */
    public static final String[] WOODS = {"oak", "spruce", "birch", "jungle", "acacia", "dark_oak", "mangrove", "cherry",
        "crimson", "warped", "bamboo"};

    private static final List<DeferredItem<? extends Item>> TAB = new ArrayList<>();

    private FluidDecorA() {}

    private static BlockBehaviour.Properties wood() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BROWN).strength(2.0f, 3.0f).sound(SoundType.WOOD);
    }

    private static <B extends Block> DeferredBlock<B> reg(String id, java.util.function.Function<BlockBehaviour.Properties, B> factory,
                                                          BlockBehaviour.Properties properties) {
        DeferredBlock<B> block = CreateEvenMoreRecipes.BLOCKS.registerBlock(id, factory, properties);
        TAB.add(CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(block));
        return block;
    }

    static {
        for (String wood : WOODS) {
            String base = "varnished_" + wood + "_";
            DeferredBlock<Block> planks = reg(base + "planks", Block::new, wood());
            reg(base + "stairs", p -> new StairBlock(planks.get().defaultBlockState(), p), wood());
            reg(base + "slab", SlabBlock::new, wood());
        }
    }

    public static final DeferredBlock<Block> RUBBER_FLOORING = reg("rubber_flooring", Block::new,
        BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).strength(1.0f, 2.0f).sound(SoundType.WOOL));
    public static final DeferredBlock<SlabBlock> RUBBER_FLOORING_SLAB = reg("rubber_flooring_slab", SlabBlock::new,
        BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).strength(1.0f, 2.0f).sound(SoundType.WOOL));
    public static final DeferredBlock<CarpetBlock> CHECKERED_RUBBER_MAT = reg("checkered_rubber_mat", CarpetBlock::new,
        BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).strength(0.2f).sound(SoundType.WOOL));
    public static final DeferredBlock<RotatedPillarBlock> INSULATED_PIPE_CLADDING = reg("insulated_pipe_cladding",
        RotatedPillarBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(1.5f, 3.0f).sound(SoundType.COPPER));
    public static final DeferredBlock<RotatedPillarBlock> INSULATED_PIPE_CLADDING_BANDED = reg("insulated_pipe_cladding_banded",
        RotatedPillarBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(1.5f, 3.0f).sound(SoundType.COPPER));

    /** Called from {@code FluidExpansion.init()}: loading the class registers everything above. */
    public static void init() {}

    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        for (DeferredItem<? extends Item> item : TAB)
            items.add(item.toStack());
        return items;
    }
}
