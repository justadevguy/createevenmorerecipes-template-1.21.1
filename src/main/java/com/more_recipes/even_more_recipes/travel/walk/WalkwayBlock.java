package com.more_recipes.even_more_recipes.travel.walk;

import com.simibubi.create.content.kinetics.base.HorizontalKineticBlock;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * A moving walkway. The shaft runs along the way of travel, so a row powers itself from one end; the sign of the rotation
 * sets the direction. Its 4 pixel height matters: a thinner plate would not get {@code stepOn}.
 */
public class WalkwayBlock extends HorizontalKineticBlock implements IBE<FlowBlockEntity> {

    private static final VoxelShape SHAPE = Block.box(0, 0, 0, 16, 4, 16);

    private final double perRpm;
    private final double cap;

    public WalkwayBlock(Properties properties, double perRpm, double cap) {
        super(properties);
        this.perRpm = perRpm;
        this.cap = cap;
        registerDefaultState(defaultBlockState().setValue(Flow.PROPERTY, Flow.STILL));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder.add(Flow.PROPERTY));
    }

    @Override
    public Direction.Axis getRotationAxis(BlockState state) {
        return state.getValue(HORIZONTAL_FACING).getAxis();
    }

    @Override
    public boolean hasShaftTowards(LevelReader world, BlockPos pos, BlockState state, Direction face) {
        return face.getAxis() == getRotationAxis(state);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
        if (level.getBlockEntity(pos) instanceof FlowBlockEntity walkway && !walkway.isOverStressed()) {
            float rpm = walkway.getSpeed();
            Direction.AxisDirection sign = rpm > 0 ? Direction.AxisDirection.POSITIVE : Direction.AxisDirection.NEGATIVE;
            Conveyance.carry(level, pos, entity, Direction.get(sign, getRotationAxis(state)),
                Conveyance.speed(rpm, perRpm, cap));
        }
        super.stepOn(level, pos, state, entity);
    }

    @Override
    public Class<FlowBlockEntity> getBlockEntityClass() {
        return FlowBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends FlowBlockEntity> getBlockEntityType() {
        return Walks.WALKWAY_BE.get();
    }
}
