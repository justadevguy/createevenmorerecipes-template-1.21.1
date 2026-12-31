package com.more_recipes.even_more_recipes.homestead.decor;

import com.more_recipes.even_more_recipes.util.Rotations;
import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * H11 Homestead Architecture & Decor: Canvas Awnings/Tents, Split-Rail Fence, Chinked Log Wall,
 * Wood & Slate Shingle Roofs, Directional Milepost, Hitching Post, and Scarecrow.
 */
public final class HomesteadDecor {

    private HomesteadDecor() {}

    private static final VoxelShape AWNING_SHAPE = Block.box(0, 12, 0, 16, 16, 16);
    private static final VoxelShape POST_SHAPE = Block.box(5, 0, 5, 11, 16, 11);

    public static final DeferredBlock<Block> CANVAS_AWNING =
        CreateEvenMoreRecipes.BLOCKS.register("canvas_awning",
            () -> new Block(BlockBehaviour.Properties.of()
                .mapColor(MapColor.WOOL).strength(0.8f).sound(SoundType.WOOL).noOcclusion()) {
                @Override
                protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
                    return AWNING_SHAPE;
                }
            });
    public static final DeferredItem<BlockItem> CANVAS_AWNING_ITEM =
        CreateEvenMoreRecipes.ITEMS.register("canvas_awning",
            () -> new BlockItem(CANVAS_AWNING.get(), new Item.Properties()));

    public static final DeferredBlock<StairBlock> CANVAS_TENT =
        CreateEvenMoreRecipes.BLOCKS.register("canvas_tent",
            () -> new StairBlock(Blocks.WHITE_WOOL.defaultBlockState(), BlockBehaviour.Properties.of()
                .mapColor(MapColor.WOOL).strength(0.8f).sound(SoundType.WOOL).noOcclusion()));
    public static final DeferredItem<BlockItem> CANVAS_TENT_ITEM =
        CreateEvenMoreRecipes.ITEMS.register("canvas_tent",
            () -> new BlockItem(CANVAS_TENT.get(), new Item.Properties()));

    public static final DeferredBlock<FenceBlock> SPLIT_RAIL_FENCE =
        CreateEvenMoreRecipes.BLOCKS.register("split_rail_fence",
            () -> new FenceBlock(BlockBehaviour.Properties.of()
                .mapColor(MapColor.WOOD).strength(2.0f).sound(SoundType.WOOD)));
    public static final DeferredItem<BlockItem> SPLIT_RAIL_FENCE_ITEM =
        CreateEvenMoreRecipes.ITEMS.register("split_rail_fence",
            () -> new BlockItem(SPLIT_RAIL_FENCE.get(), new Item.Properties()));

    public static final DeferredBlock<WallBlock> CHINKED_LOG_WALL =
        CreateEvenMoreRecipes.BLOCKS.register("chinked_log_wall",
            () -> new WallBlock(BlockBehaviour.Properties.of()
                .mapColor(MapColor.WOOD).strength(2.0f).sound(SoundType.WOOD)));
    public static final DeferredItem<BlockItem> CHINKED_LOG_WALL_ITEM =
        CreateEvenMoreRecipes.ITEMS.register("chinked_log_wall",
            () -> new BlockItem(CHINKED_LOG_WALL.get(), new Item.Properties()));

    public static final DeferredBlock<StairBlock> WOOD_SHINGLE_ROOF =
        CreateEvenMoreRecipes.BLOCKS.register("wood_shingle_roof",
            () -> new StairBlock(Blocks.OAK_PLANKS.defaultBlockState(), BlockBehaviour.Properties.of()
                .mapColor(MapColor.WOOD).strength(2.0f).sound(SoundType.WOOD)));
    public static final DeferredItem<BlockItem> WOOD_SHINGLE_ROOF_ITEM =
        CreateEvenMoreRecipes.ITEMS.register("wood_shingle_roof",
            () -> new BlockItem(WOOD_SHINGLE_ROOF.get(), new Item.Properties()));

    public static final DeferredBlock<StairBlock> SLATE_SHINGLE_ROOF =
        CreateEvenMoreRecipes.BLOCKS.register("slate_shingle_roof",
            () -> new StairBlock(Blocks.DEEPSLATE_TILES.defaultBlockState(), BlockBehaviour.Properties.of()
                .mapColor(MapColor.DEEPSLATE).strength(2.5f).sound(SoundType.DEEPSLATE_TILES)));
    public static final DeferredItem<BlockItem> SLATE_SHINGLE_ROOF_ITEM =
        CreateEvenMoreRecipes.ITEMS.register("slate_shingle_roof",
            () -> new BlockItem(SLATE_SHINGLE_ROOF.get(), new Item.Properties()));

    public static final DeferredBlock<FacingPostBlock> DIRECTIONAL_MILEPOST =
        CreateEvenMoreRecipes.BLOCKS.register("directional_milepost",
            () -> new FacingPostBlock(BlockBehaviour.Properties.of()
                .mapColor(MapColor.WOOD).strength(1.5f).sound(SoundType.WOOD).noOcclusion(), POST_SHAPE));
    public static final DeferredItem<BlockItem> DIRECTIONAL_MILEPOST_ITEM =
        CreateEvenMoreRecipes.ITEMS.register("directional_milepost",
            () -> new BlockItem(DIRECTIONAL_MILEPOST.get(), new Item.Properties()));

    public static final DeferredBlock<HitchingPostBlock> HITCHING_POST =
        CreateEvenMoreRecipes.BLOCKS.register("hitching_post",
            () -> new HitchingPostBlock(BlockBehaviour.Properties.of()
                .mapColor(MapColor.WOOD).strength(2.0f).sound(SoundType.WOOD).noOcclusion()));
    public static final DeferredItem<BlockItem> HITCHING_POST_ITEM =
        CreateEvenMoreRecipes.ITEMS.register("hitching_post",
            () -> new BlockItem(HITCHING_POST.get(), new Item.Properties()));

    public static final DeferredBlock<FacingPostBlock> SCARECROW =
        CreateEvenMoreRecipes.BLOCKS.register("frontier_scarecrow",
            () -> new FacingPostBlock(BlockBehaviour.Properties.of()
                .mapColor(MapColor.COLOR_ORANGE).strength(1.0f).sound(SoundType.WOOD).noOcclusion(), POST_SHAPE));
    public static final DeferredItem<BlockItem> SCARECROW_ITEM =
        CreateEvenMoreRecipes.ITEMS.register("frontier_scarecrow",
            () -> new BlockItem(SCARECROW.get(), new Item.Properties()));

    public static void init() {}

    public static void tabItems(List<ItemStack> items) {
        items.add(CANVAS_AWNING_ITEM.toStack());
        items.add(CANVAS_TENT_ITEM.toStack());
        items.add(SPLIT_RAIL_FENCE_ITEM.toStack());
        items.add(CHINKED_LOG_WALL_ITEM.toStack());
        items.add(WOOD_SHINGLE_ROOF_ITEM.toStack());
        items.add(SLATE_SHINGLE_ROOF_ITEM.toStack());
        items.add(DIRECTIONAL_MILEPOST_ITEM.toStack());
        items.add(HITCHING_POST_ITEM.toStack());
        items.add(SCARECROW_ITEM.toStack());
    }

    public static class FacingPostBlock extends Block {
        public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
        private final VoxelShape shape;

        public FacingPostBlock(Properties properties, VoxelShape shape) {
            super(properties);
            this.shape = shape;
            registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH));
        }

        @Override
        protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
            builder.add(FACING);
        }

        @Override
        public BlockState rotate(BlockState state, Rotation rotation) {
            return Rotations.facing(state, FACING, rotation);
        }

        @Override
        public BlockState mirror(BlockState state, Mirror mirror) {
            return Rotations.facing(state, FACING, mirror);
        }

        @Override
        public BlockState getStateForPlacement(BlockPlaceContext context) {
            return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
        }

        @Override
        protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
            return shape;
        }
    }
}
