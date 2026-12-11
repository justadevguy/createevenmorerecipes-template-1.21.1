package com.more_recipes.even_more_recipes.fluids2.neon;

import java.util.Map;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * A Neon Tube (Fluid Expansion II X3): a thin glowing tube that connects like a Create pipe to other tubes and to any block face
 * it touches. It has no collision (you walk through it), a small selection box and gives light 12.
 */
public class NeonTubeBlock extends Block {

    public static final Map<Direction, BooleanProperty> ARMS = Map.of(
        Direction.NORTH, BooleanProperty.create("north"), Direction.EAST, BooleanProperty.create("east"),
        Direction.SOUTH, BooleanProperty.create("south"), Direction.WEST, BooleanProperty.create("west"),
        Direction.UP, BooleanProperty.create("up"), Direction.DOWN, BooleanProperty.create("down"));

    private static final VoxelShape CORE = Block.box(6, 6, 6, 10, 10, 10);
    private static final Map<Direction, VoxelShape> ARM_SHAPES = Map.of(
        Direction.NORTH, Block.box(6, 6, 0, 10, 10, 6), Direction.SOUTH, Block.box(6, 6, 10, 10, 10, 16),
        Direction.WEST, Block.box(0, 6, 6, 6, 10, 10), Direction.EAST, Block.box(10, 6, 6, 16, 10, 10),
        Direction.DOWN, Block.box(6, 0, 6, 10, 6, 10), Direction.UP, Block.box(6, 10, 6, 10, 16, 10));
    /** One shape per combination of the six arms (bit i = Direction.values()[i]). */
    private static final VoxelShape[] SHAPES = new VoxelShape[64];

    static {
        for (int mask = 0; mask < 64; mask++) {
            VoxelShape shape = CORE;
            for (Direction dir : Direction.values())
                if ((mask & (1 << dir.ordinal())) != 0)
                    shape = Shapes.or(shape, ARM_SHAPES.get(dir));
            SHAPES[mask] = shape;
        }
    }

    public NeonTubeBlock(Properties properties) {
        super(properties);
        BlockState state = defaultBlockState();
        for (BooleanProperty arm : ARMS.values())
            state = state.setValue(arm, false);
        registerDefaultState(state);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        for (Direction dir : Direction.values())
            builder.add(ARMS.get(dir));
    }

    private static boolean connects(BlockGetter level, BlockPos pos, Direction dir) {
        BlockPos other = pos.relative(dir);
        BlockState state = level.getBlockState(other);
        return state.getBlock() instanceof NeonTubeBlock || state.isFaceSturdy(level, other, dir.getOpposite());
    }

    private BlockState withArms(BlockGetter level, BlockPos pos, BlockState state) {
        for (Direction dir : Direction.values())
            state = state.setValue(ARMS.get(dir), connects(level, pos, dir));
        return state;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return withArms(context.getLevel(), context.getClickedPos(), defaultBlockState());
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor level,
                                     BlockPos pos, BlockPos neighborPos) {
        return state.setValue(ARMS.get(direction), connects(level, pos, direction));
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        int mask = 0;
        for (Direction dir : Direction.values())
            if (state.getValue(ARMS.get(dir)))
                mask |= 1 << dir.ordinal();
        return SHAPES[mask];
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.empty();
    }

    @Override
    protected boolean propagatesSkylightDown(BlockState state, BlockGetter level, BlockPos pos) {
        return true;
    }
}
