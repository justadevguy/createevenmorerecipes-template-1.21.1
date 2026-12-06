package com.more_recipes.even_more_recipes.foundry.decor;

import java.util.Locale;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * A Cast Iron Lamp Post: a 4 px post that stacks. {@code part} joins it to the posts above and below, like the
 * Distillation Segment's {@code shape}: {@code single} (alone: base plate and lamp head), {@code bottom} (base plate,
 * a post above), {@code middle} (joined both ways) and {@code top} (a post below, lamp head). Only a block with a
 * head ({@code single} or {@code top}) gives light (15).
 */
public class CastIronLampPostBlock extends Block implements SimpleWaterloggedBlock {

    public enum Part implements StringRepresentable {
        SINGLE, BOTTOM, MIDDLE, TOP;

        @Override
        public String getSerializedName() {
            return name().toLowerCase(Locale.ROOT);
        }

        static Part of(boolean joinedBelow, boolean joinedAbove) {
            if (joinedBelow)
                return joinedAbove ? MIDDLE : TOP;
            return joinedAbove ? BOTTOM : SINGLE;
        }

        public boolean hasHead() {
            return this == SINGLE || this == TOP;
        }
    }

    public static final EnumProperty<Part> PART = EnumProperty.create("part", Part.class);
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;

    private static final VoxelShape POST = Block.box(6, 0, 6, 10, 16, 10);
    private static final VoxelShape BASE = Block.box(4, 0, 4, 12, 2, 12);
    private static final VoxelShape HEAD = Block.box(3, 10, 3, 13, 16, 13);
    private static final VoxelShape[] SHAPES = {
        Shapes.or(POST, BASE, HEAD),   // single
        Shapes.or(POST, BASE),         // bottom
        POST,                          // middle
        Shapes.or(POST, HEAD),         // top
    };

    public CastIronLampPostBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(PART, Part.SINGLE).setValue(WATERLOGGED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(PART, WATERLOGGED);
    }

    private boolean joins(BlockState other) {
        return other.is(this);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockPos pos = context.getClickedPos();
        FluidState fluid = context.getLevel().getFluidState(pos);
        return defaultBlockState()
            .setValue(PART, Part.of(joins(context.getLevel().getBlockState(pos.below())),
                joins(context.getLevel().getBlockState(pos.above()))))
            .setValue(WATERLOGGED, fluid.getType() == Fluids.WATER);
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighbour, LevelAccessor level,
                                     BlockPos pos, BlockPos neighbourPos) {
        if (state.getValue(WATERLOGGED))
            level.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        if (direction.getAxis() != Direction.Axis.Y)
            return state;
        Part current = state.getValue(PART);
        boolean below = direction == Direction.DOWN ? joins(neighbour) : current == Part.MIDDLE || current == Part.TOP;
        boolean above = direction == Direction.UP ? joins(neighbour) : current == Part.MIDDLE || current == Part.BOTTOM;
        return state.setValue(PART, Part.of(below, above));
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES[state.getValue(PART).ordinal()];
    }

    @Override
    protected FluidState getFluidState(BlockState state) {
        return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }
}
