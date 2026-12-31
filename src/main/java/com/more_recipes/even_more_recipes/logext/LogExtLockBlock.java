package com.more_recipes.even_more_recipes.logext;

import java.util.function.Supplier;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

/** The Vault Lock's block: {@link #POWERED} is what the lock listens to (any redstone signal at its position). */
public class LogExtLockBlock extends LogExtBlock {

    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;

    /** Whether a block state of a powered-aware extension is powered (false for other blocks). */
    public static boolean isPowered(BlockState state) {
        return state.hasProperty(POWERED) && state.getValue(POWERED);
    }

    public LogExtLockBlock(Properties properties, LogExtKind kind,
                           Supplier<? extends BlockEntityType<? extends LogExtBlockEntity>> type) {
        super(properties, kind, type);
        registerDefaultState(defaultBlockState().setValue(POWERED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(POWERED);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = super.getStateForPlacement(context);
        return state == null ? null : state.setValue(POWERED, context.getLevel().hasNeighborSignal(context.getClickedPos()));
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean moving) {
        if (level.isClientSide)
            return;
        boolean powered = level.hasNeighborSignal(pos);
        if (powered != state.getValue(POWERED)) {
            level.setBlock(pos, state.setValue(POWERED, powered), Block.UPDATE_CLIENTS);
            if (level.getBlockEntity(pos) instanceof LogExtBlockEntity extension)
                extension.onStateChanged();
        }
        super.neighborChanged(state, level, pos, block, fromPos, moving);
    }
}
