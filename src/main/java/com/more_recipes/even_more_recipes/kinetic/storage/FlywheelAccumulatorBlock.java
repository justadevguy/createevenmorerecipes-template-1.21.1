package com.more_recipes.even_more_recipes.kinetic.storage;

import com.more_recipes.even_more_recipes.kinetic.KineticTier;
import com.simibubi.create.content.kinetics.base.RotatedPillarKineticBlock;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.pathfinder.PathComputationType;

/**
 * Flywheel Accumulator, Compressed Flywheel Accumulator and Clockwork Spring: a frame on a shaft ({@code AXIS}) with
 * a flywheel (or spring drum) turning inside. {@code CHARGE} 0..4 lights the lamp strips on the frame posts; a
 * comparator reads the charge as 0..15. See {@link FlywheelAccumulatorBlockEntity}.
 */
public class FlywheelAccumulatorBlock extends RotatedPillarKineticBlock implements IBE<FlywheelAccumulatorBlockEntity> {

    public static final IntegerProperty CHARGE = IntegerProperty.create("charge", 0, 4);

    private final AccumulatorKind kind;

    public FlywheelAccumulatorBlock(Properties properties, AccumulatorKind kind) {
        super(properties);
        this.kind = kind;
        registerDefaultState(defaultBlockState().setValue(CHARGE, 0));
    }

    public AccumulatorKind kind() {
        return kind;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(CHARGE);
        super.createBlockStateDefinition(builder);
    }

    @Override
    public boolean hasShaftTowards(LevelReader world, BlockPos pos, BlockState state, Direction face) {
        return face.getAxis() == state.getValue(AXIS);
    }

    @Override
    public Axis getRotationAxis(BlockState state) {
        return state.getValue(AXIS);
    }

    /** Its stress impact changes with what it is doing, so item tooltips don't quote one. */
    @Override
    public boolean hideStressImpact() {
        return true;
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof FlywheelAccumulatorBlockEntity be ? be.comparatorLevel() : 0;
    }

    @Override
    public Class<FlywheelAccumulatorBlockEntity> getBlockEntityClass() {
        return FlywheelAccumulatorBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends FlywheelAccumulatorBlockEntity> getBlockEntityType() {
        return switch (kind) {
            case ACCUMULATOR -> KineticTier.FLYWHEEL_ACCUMULATOR_BE.get();
            case COMPRESSED -> KineticTier.COMPRESSED_FLYWHEEL_ACCUMULATOR_BE.get();
            case SPRING -> KineticTier.CLOCKWORK_SPRING_BE.get();
            case PUMPED -> KineticTier.PUMPED_STORAGE_BE.get();
        };
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }
}
