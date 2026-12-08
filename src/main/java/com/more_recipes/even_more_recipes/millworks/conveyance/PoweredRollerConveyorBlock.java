package com.more_recipes.even_more_recipes.millworks.conveyance;

import com.simibubi.create.content.kinetics.base.KineticBlock;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * The powered Roller Conveyor: a kinetic block with a shaft into either side (the axis across FACING). Its speed is
 * {@code |RPM| / 160} blocks per tick (cap {@link #MAX_SPEED}); a positive RPM carries along FACING, a negative one against it.
 */
public class PoweredRollerConveyorBlock extends KineticBlock implements IBE<PoweredRollerConveyorBlockEntity> {

    public static final double RPM_DIVISOR = 160;
    public static final double MAX_SPEED = 0.5;

    public PoweredRollerConveyorBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(RollerConveyorBlock.FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder.add(RollerConveyorBlock.FACING));
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(RollerConveyorBlock.FACING, context.getHorizontalDirection());
    }

    @Override
    public boolean hasShaftTowards(LevelReader world, BlockPos pos, BlockState state, Direction face) {
        return face.getAxis() == getRotationAxis(state);
    }

    @Override
    public Direction.Axis getRotationAxis(BlockState state) {
        return state.getValue(RollerConveyorBlock.FACING).getClockWise().getAxis();
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return RollerConveyorBlock.SHAPE;
    }

    @Override
    public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
        if (!(level.getBlockEntity(pos) instanceof PoweredRollerConveyorBlockEntity be))
            return;
        float rpm = be.getSpeed();
        if (rpm == 0)
            return;
        double speed = Math.min(Math.abs(rpm) / RPM_DIVISOR, MAX_SPEED);
        Direction dir = state.getValue(RollerConveyorBlock.FACING);
        RollerConveyorBlock.carry(level, pos, entity, rpm > 0 ? dir : dir.getOpposite(), speed);
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(RollerConveyorBlock.FACING, rotation.rotate(state.getValue(RollerConveyorBlock.FACING)));
    }

    @Override
    @SuppressWarnings("deprecation")
    public BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(RollerConveyorBlock.FACING)));
    }

    @Override
    public Class<PoweredRollerConveyorBlockEntity> getBlockEntityClass() {
        return PoweredRollerConveyorBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends PoweredRollerConveyorBlockEntity> getBlockEntityType() {
        return Conveyance.POWERED_ROLLER_CONVEYOR_BE.get();
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }
}
