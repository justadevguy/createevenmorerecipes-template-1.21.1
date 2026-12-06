package com.more_recipes.even_more_recipes.industry.decor;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.TransparentBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Industrial steel decor: a Steel Catwalk (thin grate floor, bottom or top of the block), Catwalk Stairs, a Steel
 * Railing (a guard rail on one edge, 1.5 blocks high to stop mobs and players), a Steel Ladder and a full Steel
 * Grating block (see-through, light and skylight pass). Metal sound, hardness 3, pickaxe to drop.
 */
public final class SteelDecor {

    private static BlockBehaviour.Properties properties() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(3.0f, 6.0f).sound(SoundType.METAL)
            .requiresCorrectToolForDrops().noOcclusion();
    }

    public static final DeferredBlock<SteelCatwalkBlock> STEEL_CATWALK = CreateEvenMoreRecipes.BLOCKS.registerBlock("steel_catwalk",
        SteelCatwalkBlock::new, properties());
    public static final DeferredBlock<StairBlock> STEEL_CATWALK_STAIRS = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "steel_catwalk_stairs", props -> new StairBlock(STEEL_CATWALK.get().defaultBlockState(), props), properties());
    public static final DeferredBlock<SteelRailingBlock> STEEL_RAILING = CreateEvenMoreRecipes.BLOCKS.registerBlock("steel_railing",
        SteelRailingBlock::new, properties());
    public static final DeferredBlock<LadderBlock> STEEL_LADDER = CreateEvenMoreRecipes.BLOCKS.registerBlock("steel_ladder",
        LadderBlock::new, properties().strength(2.0f, 6.0f));
    public static final DeferredBlock<TransparentBlock> STEEL_GRATING = CreateEvenMoreRecipes.BLOCKS.registerBlock("steel_grating",
        TransparentBlock::new, properties().isSuffocating((state, level, pos) -> false)
            .isViewBlocking((state, level, pos) -> false).isRedstoneConductor((state, level, pos) -> false));

    public static final DeferredItem<BlockItem> STEEL_CATWALK_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(STEEL_CATWALK);
    public static final DeferredItem<BlockItem> STEEL_CATWALK_STAIRS_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(STEEL_CATWALK_STAIRS);
    public static final DeferredItem<BlockItem> STEEL_RAILING_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(STEEL_RAILING);
    public static final DeferredItem<BlockItem> STEEL_LADDER_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(STEEL_LADDER);
    public static final DeferredItem<BlockItem> STEEL_GRATING_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(STEEL_GRATING);

    private SteelDecor() {}

    /** Called from {@code Industry.init()}: loading the class registers everything above. */
    public static void init() {}

    public static List<ItemStack> tabItems() {
        return List.of(STEEL_CATWALK_ITEM.toStack(), STEEL_CATWALK_STAIRS_ITEM.toStack(), STEEL_RAILING_ITEM.toStack(),
            STEEL_LADDER_ITEM.toStack(), STEEL_GRATING_ITEM.toStack());
    }
}
