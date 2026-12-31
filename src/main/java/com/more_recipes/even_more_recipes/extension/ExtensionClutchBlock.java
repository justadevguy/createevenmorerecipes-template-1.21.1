package com.more_recipes.even_more_recipes.extension;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

/**
 * Extension Clutch: a redstone block that holds down the stage of every Extension touching it. The strongest redstone
 * signal it receives sets {@link #STAGE}: 0 = disengaged (no boost, no stress), 1 to 5 = stage 1, 6 to 10 = stage 2, 11
 * to 15 = stage 3 (no limit). Several clutches on one extension: the lowest counts. It has no block entity: the extension
 * reads the block state of its six neighbours when it refreshes ({@link ExtensionBlockEntity}), and a state change here
 * reaches it as a neighbour update.
 */
public class ExtensionClutchBlock extends Block {

    public static final IntegerProperty STAGE = IntegerProperty.create("stage", 0, ExtensionBlockEntity.MAX_STAGE);

    public ExtensionClutchBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(STAGE, 0));
    }

    /** 0 for no signal, 1 for 1 to 5, 2 for 6 to 10, 3 for 11 to 15. */
    public static int stageFor(int signal) {
        return signal <= 0 ? 0 : (signal - 1) / 5 + 1;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(STAGE);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(STAGE, stageFor(context.getLevel().getBestNeighborSignal(context.getClickedPos())));
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos,
                                   boolean isMoving) {
        if (level.isClientSide)
            return;
        int stage = stageFor(level.getBestNeighborSignal(pos));
        if (stage != state.getValue(STAGE))
            level.setBlock(pos, state.setValue(STAGE, stage), Block.UPDATE_ALL);
    }
}
