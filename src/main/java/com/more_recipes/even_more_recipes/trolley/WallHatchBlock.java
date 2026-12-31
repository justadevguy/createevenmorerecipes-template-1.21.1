package com.more_recipes.even_more_recipes.trolley;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * The Wall Hatch: a wall block with an arched opening that a rail passes through, so a line can leave a building or cross a
 * wall. It joins rails only along its {@code AXIS} (the way the opening runs), carries every trolley and caps nothing
 * (like the Rail Cover). The opening is 12 pixels wide and 12 high, open at the bottom for the hanging trolleys.
 */
public class WallHatchBlock extends RailPartBlock<RailPartBlockEntity> {

    public static final EnumProperty<Direction.Axis> AXIS = BlockStateProperties.HORIZONTAL_AXIS;

    /** Walls on both sides and a lintel; the opening runs along z. */
    private static final VoxelShape ALONG_Z = Shapes.or(Block.box(0, 0, 0, 2, 16, 16), Block.box(14, 0, 0, 16, 16, 16),
        Block.box(2, 12, 0, 14, 16, 16));
    private static final VoxelShape ALONG_X = Shapes.or(Block.box(0, 0, 0, 16, 16, 2), Block.box(0, 0, 14, 16, 16, 16),
        Block.box(0, 12, 2, 16, 16, 14));

    public WallHatchBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(AXIS, Direction.Axis.Z));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(AXIS);
    }

    @Override
    protected boolean canConnect(BlockState state, Direction side) {
        return side.getAxis() == state.getValue(AXIS);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return withConnections(defaultBlockState().setValue(AXIS, context.getHorizontalDirection().getAxis()),
            context.getLevel(), context.getClickedPos());
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        if (rotation == Rotation.CLOCKWISE_90 || rotation == Rotation.COUNTERCLOCKWISE_90)
            return super.rotate(state, rotation).setValue(AXIS, state.getValue(AXIS) == Direction.Axis.X ? Direction.Axis.Z : Direction.Axis.X);
        return super.rotate(state, rotation);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(AXIS) == Direction.Axis.Z ? ALONG_Z : ALONG_X;
    }

    @Override
    protected VoxelShape coreShape(BlockState state) {
        return getShape(state, null, null, null);
    }

    @Override
    public Class<RailPartBlockEntity> getBlockEntityClass() {
        return RailPartBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends RailPartBlockEntity> getBlockEntityType() {
        return Trolleys.COVER_BE.get();
    }
}
