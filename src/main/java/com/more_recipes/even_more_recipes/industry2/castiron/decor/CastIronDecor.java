package com.more_recipes.even_more_recipes.industry2.castiron.decor;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.industry.decor.SteelCatwalkBlock;
import com.more_recipes.even_more_recipes.industry.decor.SteelRailingBlock;
import com.more_recipes.even_more_recipes.infrastructure.smokestack.SmokestackBlock;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.TransparentBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Industry II B: Cast Iron decor (the Steel decor classes in a darker metal) and the Cast Iron Smokestack, a decorative
 * chimney: it joins only its own kind and gives no draft (the Smokestack and Compressed Smokestack are the draft columns).
 */
public final class CastIronDecor {

    private static BlockBehaviour.Properties properties() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).strength(3.0f, 6.0f).sound(SoundType.METAL)
            .requiresCorrectToolForDrops().noOcclusion();
    }

    public static final DeferredBlock<SteelCatwalkBlock> CATWALK = CreateEvenMoreRecipes.BLOCKS.registerBlock("cast_iron_catwalk",
        SteelCatwalkBlock::new, properties());
    public static final DeferredBlock<StairBlock> CATWALK_STAIRS = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "cast_iron_catwalk_stairs", props -> new StairBlock(CATWALK.get().defaultBlockState(), props), properties());
    public static final DeferredBlock<SteelRailingBlock> RAILING = CreateEvenMoreRecipes.BLOCKS.registerBlock("cast_iron_railing",
        SteelRailingBlock::new, properties());
    public static final DeferredBlock<LadderBlock> LADDER = CreateEvenMoreRecipes.BLOCKS.registerBlock("cast_iron_ladder",
        LadderBlock::new, properties().strength(2.0f, 6.0f));
    public static final DeferredBlock<TransparentBlock> GRATING = CreateEvenMoreRecipes.BLOCKS.registerBlock("cast_iron_grating",
        TransparentBlock::new, properties().isSuffocating((state, level, pos) -> false)
            .isViewBlocking((state, level, pos) -> false).isRedstoneConductor((state, level, pos) -> false));
    public static final DeferredBlock<SmokestackBlock> SMOKESTACK = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "cast_iron_smokestack", p -> new SmokestackBlock(p, false),
        BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).strength(4f, 6f).sound(SoundType.NETHERITE_BLOCK)
            .requiresCorrectToolForDrops().noOcclusion().pushReaction(PushReaction.BLOCK));

    public static final DeferredItem<BlockItem> CATWALK_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(CATWALK);
    public static final DeferredItem<BlockItem> CATWALK_STAIRS_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(CATWALK_STAIRS);
    public static final DeferredItem<BlockItem> RAILING_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(RAILING);
    public static final DeferredItem<BlockItem> LADDER_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(LADDER);
    public static final DeferredItem<BlockItem> GRATING_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(GRATING);
    public static final DeferredItem<BlockItem> SMOKESTACK_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(SMOKESTACK);

    private CastIronDecor() {}

    public static void init() {}

    public static List<ItemStack> tabItems() {
        return List.of(GRATING_ITEM.toStack(), CATWALK_ITEM.toStack(), CATWALK_STAIRS_ITEM.toStack(), RAILING_ITEM.toStack(),
            LADDER_ITEM.toStack(), SMOKESTACK_ITEM.toStack());
    }
}
