package com.more_recipes.even_more_recipes.fluids.decor;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.TransparentBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Industrial decor blocks made from Molten Slag: dark-amber Slag Glass and Slag Glass Pane (Slag Bricks already live
 * in {@code Refinery}). Assets and crafting are written by {@code tools/fluids/gen_slag_decor.py}.
 */
public final class SlagDecor {

    private static final List<DeferredItem<? extends Item>> TAB = new ArrayList<>();

    private static <B extends Block> DeferredBlock<B> reg(String id, Function<BlockBehaviour.Properties, B> factory,
                                                          BlockBehaviour.Properties properties) {
        DeferredBlock<B> block = CreateEvenMoreRecipes.BLOCKS.registerBlock(id, factory, properties);
        TAB.add(CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(block));
        return block;
    }

    private static BlockBehaviour.Properties glassProps() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE)
            .strength(0.5f).sound(SoundType.GLASS).noOcclusion()
            .isValidSpawn((s, l, p, e) -> false).isRedstoneConductor((s, l, p) -> false)
            .isSuffocating((s, l, p) -> false).isViewBlocking((s, l, p) -> false);
    }

    public static final DeferredBlock<TransparentBlock> SLAG_GLASS = reg("slag_glass",
        TransparentBlock::new, glassProps());
    public static final DeferredBlock<IronBarsBlock> SLAG_GLASS_PANE = reg("slag_glass_pane",
        IronBarsBlock::new, glassProps());

    private SlagDecor() {}

    /** Forces class loading during mod construction. */
    public static void init() {}

    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        for (DeferredItem<? extends Item> item : TAB)
            items.add(item.toStack());
        return items;
    }
}
