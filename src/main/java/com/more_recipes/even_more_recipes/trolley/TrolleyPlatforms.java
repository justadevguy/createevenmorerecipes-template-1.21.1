package com.more_recipes.even_more_recipes.trolley;

import static com.more_recipes.even_more_recipes.CreateEvenMoreRecipes.BLOCKS;
import static com.more_recipes.even_more_recipes.CreateEvenMoreRecipes.ITEMS;

import java.util.EnumMap;
import java.util.Map;

import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * The Platform set (Trolley Expansion chat 7): Platform Floor (a plain deck block), Platform Edge (a deck block with a yellow
 * warning strip along the side that {@code FACING} points at; it is placed facing the clicked-from side's opposite, i.e. toward
 * the track) and Platform Railing (a thin rail 14 pixels high along that side). Plain blocks with no block entity; assets come
 * from {@code tools/trolley/gen_trolley_x7.py}.
 */
public final class TrolleyPlatforms {

    /** The railing's shape for a block facing north (the rail is on the north side); the others are turned from it. */
    private static final Map<Direction, VoxelShape> RAILING = new EnumMap<>(Direction.class);

    static {
        RAILING.put(Direction.NORTH, Block.box(0, 0, 0, 16, 14, 2));
        RAILING.put(Direction.EAST, Block.box(14, 0, 0, 16, 14, 16));
        RAILING.put(Direction.SOUTH, Block.box(0, 0, 14, 16, 14, 16));
        RAILING.put(Direction.WEST, Block.box(0, 0, 0, 2, 14, 16));
    }

    private static BlockBehaviour.Properties props() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).sound(SoundType.STONE).strength(2.0f, 6.0f)
            .requiresCorrectToolForDrops();
    }

    /** A block that faces a side; the railing gets a thin shape, the edge is a full cube. */
    public static class FacingBlock extends HorizontalDirectionalBlock {
        public static final MapCodec<FacingBlock> CODEC = simpleCodec(p -> new FacingBlock(p, false));
        private final boolean railing;

        public FacingBlock(Properties properties, boolean railing) {
            super(properties);
            this.railing = railing;
            registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
        }

        @Override
        protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
            return CODEC;
        }

        @Override
        protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
            builder.add(FACING);
        }

        /** Faces the player's look direction, so the strip or railing is on the far side (toward the track). */
        @Override
        public BlockState getStateForPlacement(BlockPlaceContext context) {
            return defaultBlockState().setValue(FACING, context.getHorizontalDirection());
        }

        @Override
        protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
            return railing ? RAILING.get(state.getValue(FACING)) : super.getShape(state, level, pos, context);
        }
    }

    public static final DeferredBlock<Block> FLOOR = BLOCKS.registerBlock("platform_floor", Block::new, props());
    public static final DeferredBlock<FacingBlock> EDGE =
        BLOCKS.registerBlock("platform_edge", p -> new FacingBlock(p, false), props());
    public static final DeferredBlock<FacingBlock> RAILING_BLOCK =
        BLOCKS.registerBlock("platform_railing", p -> new FacingBlock(p, true), props().noOcclusion());

    public static final DeferredItem<BlockItem> FLOOR_ITEM = ITEMS.registerSimpleBlockItem(FLOOR);
    public static final DeferredItem<BlockItem> EDGE_ITEM = ITEMS.registerSimpleBlockItem(EDGE);
    public static final DeferredItem<BlockItem> RAILING_ITEM = ITEMS.registerSimpleBlockItem(RAILING_BLOCK);

    private TrolleyPlatforms() {}

    /** Loading the class adds the blocks and items to our registers. */
    static void init() {}
}
