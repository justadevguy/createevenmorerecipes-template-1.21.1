package com.more_recipes.even_more_recipes.homestead.kinetics;

import com.simibubi.create.content.kinetics.base.HorizontalKineticBlock;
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
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

/**
 * Gravity battery: hoists a counterweight when unpowered and driven; outputs steady SU when powered by redstone.
 */
public class CounterweightWinchBlock extends HorizontalKineticBlock implements IBE<CounterweightWinchBlockEntity> {

    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;

    public CounterweightWinchBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(POWERED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(POWERED);
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighborBlock,
                                   BlockPos neighborPos, boolean isMoving) {
        if (level.isClientSide) return;
        boolean powered = level.hasNeighborSignal(pos);
        if (powered != state.getValue(POWERED)) {
            level.setBlock(pos, state.setValue(POWERED, powered), 3);
            if (level.getBlockEntity(pos) instanceof CounterweightWinchBlockEntity be) {
                be.onModeChanged();
            }
        }
    }

    @Override
    public Axis getRotationAxis(BlockState state) {
        return state.getValue(HORIZONTAL_FACING).getAxis();
    }

    @Override
    public boolean hasShaftTowards(LevelReader world, BlockPos pos, BlockState state, Direction face) {
        return face.getAxis() == getRotationAxis(state);
    }

    @Override
    public Class<CounterweightWinchBlockEntity> getBlockEntityClass() {
        return CounterweightWinchBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends CounterweightWinchBlockEntity> getBlockEntityType() {
        return HomesteadKinetics.COUNTERWEIGHT_WINCH_BE.get();
    }
}
