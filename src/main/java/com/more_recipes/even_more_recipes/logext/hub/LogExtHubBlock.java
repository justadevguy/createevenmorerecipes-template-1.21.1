package com.more_recipes.even_more_recipes.logext.hub;

import java.util.function.Supplier;

import com.more_recipes.even_more_recipes.logext.LogExtLockBlock;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;

/** The Compressed Hub: a cube that serves the hosts touching it. {@code powered} is its redstone input. */
public class LogExtHubBlock extends Block implements IBE<LogExtHubBlockEntity> {

    private final Supplier<? extends BlockEntityType<? extends LogExtHubBlockEntity>> type;

    public LogExtHubBlock(Properties properties, Supplier<? extends BlockEntityType<? extends LogExtHubBlockEntity>> type) {
        super(properties);
        this.type = type;
        registerDefaultState(defaultBlockState().setValue(LogExtLockBlock.POWERED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LogExtLockBlock.POWERED);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(LogExtLockBlock.POWERED, context.getLevel().hasNeighborSignal(context.getClickedPos()));
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean moving) {
        if (level.isClientSide)
            return;
        boolean powered = level.hasNeighborSignal(pos);
        if (powered != state.getValue(LogExtLockBlock.POWERED)) {
            state = state.setValue(LogExtLockBlock.POWERED, powered);
            level.setBlock(pos, state, Block.UPDATE_CLIENTS);
            if (level.getBlockEntity(pos) instanceof LogExtHubBlockEntity hub)
                hub.onStateChanged();
        }
        if (level.getBlockEntity(pos) instanceof LogExtHubBlockEntity hub)
            hub.refreshHosts();
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof LogExtHubBlockEntity hub ? hub.comparatorSignal() : 0;
    }

    @Override
    public Class<LogExtHubBlockEntity> getBlockEntityClass() {
        return LogExtHubBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends LogExtHubBlockEntity> getBlockEntityType() {
        return type.get();
    }
}
