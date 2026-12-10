package com.more_recipes.even_more_recipes.nature;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

/** Nature stage 6: three decor blocks (no block entity): Scarecrow, Bird Bath and Bee Box. */
public final class NatureDecor {

    /** A block with a fixed shape. */
    public static class ShapedBlock extends Block {
        private final VoxelShape shape;

        public ShapedBlock(Properties properties, VoxelShape shape) {
            super(properties);
            this.shape = shape;
        }

        @Override
        protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
            return shape;
        }
    }

    public static final DeferredBlock<ShapedBlock> SCARECROW = CreateEvenMoreRecipes.BLOCKS.registerBlock("scarecrow",
        p -> new ShapedBlock(p, Block.box(5, 0, 5, 11, 16, 11)),
        BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_YELLOW).strength(0.8f).sound(SoundType.GRASS).noOcclusion());
    public static final DeferredItem<BlockItem> SCARECROW_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(SCARECROW);
    public static final DeferredBlock<ShapedBlock> BIRD_BATH = CreateEvenMoreRecipes.BLOCKS.registerBlock("bird_bath",
        p -> new ShapedBlock(p, Shapes.or(Block.box(6, 0, 6, 10, 10, 10), Block.box(2, 10, 2, 14, 13, 14))),
        BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(1.5f, 6f).sound(SoundType.STONE).noOcclusion().requiresCorrectToolForDrops());
    public static final DeferredItem<BlockItem> BIRD_BATH_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(BIRD_BATH);
    public static final DeferredBlock<ShapedBlock> BEE_BOX = CreateEvenMoreRecipes.BLOCKS.registerBlock("bee_box",
        p -> new ShapedBlock(p, Block.box(1, 0, 1, 15, 12, 15)),
        BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(1.5f).sound(SoundType.WOOD).noOcclusion());
    public static final DeferredItem<BlockItem> BEE_BOX_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(BEE_BOX);

    private NatureDecor() {}

    public static void init() {}

    public static List<ItemStack> tabItems() {
        return List.of(SCARECROW_ITEM.toStack(), BIRD_BATH_ITEM.toStack(), BEE_BOX_ITEM.toStack());
    }
}
