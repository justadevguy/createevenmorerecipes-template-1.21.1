package com.more_recipes.even_more_recipes.culinary.decor;

import java.util.EnumMap;
import java.util.Map;

import org.jetbrains.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * A dining decor piece without a facing (table, stool, bistro table, plate setting): a plain block whose shape is the union of the
 * boxes of its model ({@link DiningPieces}, generated). {@link Facing} is the same with a facing property (chair, counter, stall, awning).
 */
public class DiningBlock extends Block {

    private final VoxelShape shape;

    public DiningBlock(Properties properties, DiningPieces.Piece piece) {
        super(properties);
        this.shape = shape(piece.boxes(), 0);
    }

    /** The union of the boxes after {@code turns} quarter turns clockwise (the blockstate's y rotation / 90). */
    static VoxelShape shape(double[][] boxes, int turns) {
        VoxelShape shape = Shapes.empty();
        for (double[] b : boxes) {
            double x0 = b[0], z0 = b[2], x1 = b[3], z1 = b[5];
            for (int i = 0; i < turns; i++) { // (x, z) -> (16 - z, x) about the block centre
                double nx0 = 16 - z1, nx1 = 16 - z0;
                z1 = x1;
                z0 = x0;
                x0 = nx0;
                x1 = nx1;
            }
            shape = Shapes.or(shape, Block.box(x0, b[1], z0, x1, b[4], z1));
        }
        return shape;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return shape;
    }

    public static class Facing extends DiningBlock {

        public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;

        private final Map<Direction, VoxelShape> shapes = new EnumMap<>(Direction.class);

        public Facing(Properties properties, DiningPieces.Piece piece) {
            super(properties, piece);
            shapes.put(Direction.NORTH, shape(piece.boxes(), 0));
            shapes.put(Direction.EAST, shape(piece.boxes(), 1));
            shapes.put(Direction.SOUTH, shape(piece.boxes(), 2));
            shapes.put(Direction.WEST, shape(piece.boxes(), 3));
            registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
        }

        @Override
        protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
            builder.add(FACING);
        }

        @Override
        @Nullable
        public BlockState getStateForPlacement(BlockPlaceContext context) {
            return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
        }

        @Override
        protected BlockState rotate(BlockState state, Rotation rotation) {
            return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
        }

        @Override
        protected BlockState mirror(BlockState state, Mirror mirror) {
            return state.rotate(mirror.getRotation(state.getValue(FACING)));
        }

        @Override
        protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
            return shapes.get(state.getValue(FACING));
        }
    }
}
