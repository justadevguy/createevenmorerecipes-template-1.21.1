package com.more_recipes.even_more_recipes.infrastructure.decor.classic;

import java.util.Locale;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * A decor pillar that stacks. {@code part} joins it to the pillars above and below (like the Cast Iron Lamp Post):
 * {@code single} (base and capital), {@code bottom} (base), {@code middle} (bare shaft) and {@code top} (capital).
 */
public class ClassicPillarBlock extends Block {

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
    }

    public static final EnumProperty<Part> PART = EnumProperty.create("part", Part.class);

    private static final VoxelShape SHAFT = Block.box(4, 0, 4, 12, 16, 12);
    private static final VoxelShape BASE = Block.box(3, 0, 3, 13, 3, 13);
    private static final VoxelShape CAP = Block.box(3, 13, 3, 13, 16, 13);
    private static final VoxelShape[] SHAPES = {
        Shapes.or(SHAFT, BASE, CAP),   // single
        Shapes.or(SHAFT, BASE),        // bottom
        SHAFT,                         // middle
        Shapes.or(SHAFT, CAP),         // top
    };

    public ClassicPillarBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(PART, Part.SINGLE));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(PART);
    }

    private boolean joins(BlockState other) {
        return other.is(this);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockPos pos = context.getClickedPos();
        return defaultBlockState().setValue(PART, Part.of(joins(context.getLevel().getBlockState(pos.below())),
            joins(context.getLevel().getBlockState(pos.above()))));
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighbour, LevelAccessor level,
                                     BlockPos pos, BlockPos neighbourPos) {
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
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }
}
