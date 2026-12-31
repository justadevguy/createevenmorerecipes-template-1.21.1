package com.more_recipes.even_more_recipes.logistics2.cannon;

import com.more_recipes.even_more_recipes.util.Rotations;
import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Landing Net: placed against an inventory ({@code facing} points at it; on top of a chest it faces down), it catches
 * the packages Package Cannons fire at it and puts them into that inventory. See {@link LandingNetBlockEntity}.
 */
public class LandingNetBlock extends Block implements IBE<LandingNetBlockEntity>, IWrenchable {

    public static final DirectionProperty FACING = BlockStateProperties.FACING;
    private static final VoxelShape[] SHAPES = new VoxelShape[6];

    static {
        // Half a block on the side it faces (the frame and the net sit against the inventory).
        SHAPES[Direction.DOWN.get3DDataValue()] = Block.box(0, 0, 0, 16, 8, 16);
        SHAPES[Direction.UP.get3DDataValue()] = Block.box(0, 8, 0, 16, 16, 16);
        SHAPES[Direction.NORTH.get3DDataValue()] = Block.box(0, 0, 0, 16, 16, 8);
        SHAPES[Direction.SOUTH.get3DDataValue()] = Block.box(0, 0, 8, 16, 16, 16);
        SHAPES[Direction.WEST.get3DDataValue()] = Block.box(0, 0, 0, 8, 16, 16);
        SHAPES[Direction.EAST.get3DDataValue()] = Block.box(8, 0, 0, 16, 16, 16);
    }

    public LandingNetBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.DOWN));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder.add(FACING));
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
        return defaultBlockState().setValue(FACING, context.getClickedFace().getOpposite());
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES[state.getValue(FACING).get3DDataValue()];
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    /** Comparator: packages waiting in the net (15 at {@value LandingNetBlockEntity#MAX_HELD}). */
    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return getBlockEntityOptional(level, pos).map(LandingNetBlockEntity::comparatorOutput).orElse(0);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moving) {
        IBE.onRemove(state, level, pos, newState);
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }

    @Override
    public Class<LandingNetBlockEntity> getBlockEntityClass() {
        return LandingNetBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends LandingNetBlockEntity> getBlockEntityType() {
        return PackageCannons.NET_BE.get();
    }
}
