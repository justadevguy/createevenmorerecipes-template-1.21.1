package com.more_recipes.even_more_recipes.gasworks.pressure;

import com.more_recipes.even_more_recipes.gasworks.Gasworks;
import com.simibubi.create.content.kinetics.base.KineticBlock;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.pathfinder.PathComputationType;

/**
 * A compressor driven by a vertical shaft (top or bottom). While it turns at {@link #minRpm()} or more it is
 * {@code active} and gives its {@link #pressure()} to the machines beside it.
 */
public class PressureBoosterBlock extends KineticBlock implements IBE<PressureBoosterBlockEntity> {

    public static final BooleanProperty ACTIVE = BooleanProperty.create("active");

    private final PressureLevel pressure;
    private final int minRpm;

    public PressureBoosterBlock(Properties properties, PressureLevel pressure, int minRpm) {
        super(properties);
        this.pressure = pressure;
        this.minRpm = minRpm;
        registerDefaultState(defaultBlockState().setValue(ACTIVE, false));
    }

    public PressureLevel pressure() {
        return pressure;
    }

    public int minRpm() {
        return minRpm;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(ACTIVE);
        super.createBlockStateDefinition(builder);
    }

    @Override
    public Direction.Axis getRotationAxis(BlockState state) {
        return Direction.Axis.Y;
    }

    @Override
    public boolean hasShaftTowards(LevelReader world, BlockPos pos, BlockState state, Direction face) {
        return face.getAxis() == Direction.Axis.Y;
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }

    @Override
    public Class<PressureBoosterBlockEntity> getBlockEntityClass() {
        return PressureBoosterBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends PressureBoosterBlockEntity> getBlockEntityType() {
        return Gasworks.BOOSTER_BE.get();
    }
}
