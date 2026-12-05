package com.more_recipes.even_more_recipes.workshop.coke_oven;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Treated Wood: planks soaked in Creosote (a Spout fills 1 plank with 50 mB, a Mixer treats 8 planks with 400 mB).
 * Tar-soaked planks are dark, strong and, on purpose, <b>not flammable</b>: the blocks are never registered with the
 * fire block, and they are not ignited by lava. They are not in {@code #minecraft:planks}, so the Spout never treats
 * Treated Planks again. Stairs, slab, fence and fence gate, plus a Treated Wood Casing (connected textures like
 * Create's casings) made like Create's andesite casing.
 */
public final class TreatedWood {

    public static final DeferredBlock<Block> PLANKS = CreateEvenMoreRecipes.BLOCKS.registerSimpleBlock("treated_planks", properties());
    public static final DeferredBlock<StairBlock> STAIRS = CreateEvenMoreRecipes.BLOCKS.registerBlock("treated_stairs",
        props -> new StairBlock(PLANKS.get().defaultBlockState(), props), properties());
    public static final DeferredBlock<SlabBlock> SLAB = CreateEvenMoreRecipes.BLOCKS.registerBlock("treated_slab", SlabBlock::new,
        properties());
    public static final DeferredBlock<FenceBlock> FENCE = CreateEvenMoreRecipes.BLOCKS.registerBlock("treated_fence", FenceBlock::new,
        properties());
    public static final DeferredBlock<FenceGateBlock> FENCE_GATE = CreateEvenMoreRecipes.BLOCKS.registerBlock("treated_fence_gate",
        props -> new FenceGateBlock(WoodType.OAK, props), properties());
    public static final DeferredBlock<Block> CASING = CreateEvenMoreRecipes.BLOCKS.registerSimpleBlock("treated_wood_casing",
        properties());

    public static final DeferredItem<BlockItem> PLANKS_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(PLANKS);
    public static final DeferredItem<BlockItem> STAIRS_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(STAIRS);
    public static final DeferredItem<BlockItem> SLAB_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(SLAB);
    public static final DeferredItem<BlockItem> FENCE_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(FENCE);
    public static final DeferredItem<BlockItem> FENCE_GATE_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(FENCE_GATE);
    public static final DeferredItem<BlockItem> CASING_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(CASING);

    private TreatedWood() {}

    private static BlockBehaviour.Properties properties() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BROWN).instrument(NoteBlockInstrument.BASS)
            .strength(2.5f, 4f).sound(SoundType.WOOD);
    }

    /** Called from {@link CokeOvens}: loading the class registers everything above. */
    static void init() {}

    public static List<ItemStack> tabItems() {
        return List.of(PLANKS_ITEM.toStack(), STAIRS_ITEM.toStack(), SLAB_ITEM.toStack(), FENCE_ITEM.toStack(),
            FENCE_GATE_ITEM.toStack(), CASING_ITEM.toStack());
    }
}
