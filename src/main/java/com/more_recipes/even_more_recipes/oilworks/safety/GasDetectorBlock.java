package com.more_recipes.even_more_recipes.oilworks.safety;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

/**
 * Gas Detector: emits redstone 0-15 from the flammable / toxic vapour within {@value #RADIUS} blocks
 * ({@link VapourField}). Re-checks itself every {@value #INTERVAL} ticks with a scheduled tick; no block entity.
 */
public class GasDetectorBlock extends Block {
    public static final IntegerProperty POWER = BlockStateProperties.POWER;
    public static final int RADIUS = 6;
    public static final int INTERVAL = 10;
    /** Vapour units per redstone step. */
    public static final float PER_STEP = 0.7f;

    public GasDetectorBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(POWER, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(POWER);
    }

    @Override
    protected boolean isSignalSource(BlockState state) {
        return true;
    }

    @Override
    protected int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return state.getValue(POWER);
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        if (!level.isClientSide && !oldState.is(this))
            level.scheduleTick(pos, this, INTERVAL);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        float vapour = VapourField.get(level).level(pos, RADIUS, true, true);
        int power = Math.min(15, (int) Math.ceil(vapour / PER_STEP));
        if (power != state.getValue(POWER)) {
            level.setBlock(pos, state.setValue(POWER, power), 3);
            level.updateNeighborsAt(pos, this);
        }
        level.scheduleTick(pos, this, INTERVAL);
    }
}
