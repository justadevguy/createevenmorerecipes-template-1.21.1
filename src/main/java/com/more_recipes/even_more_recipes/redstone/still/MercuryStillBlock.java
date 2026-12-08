package com.more_recipes.even_more_recipes.redstone.still;

import java.util.function.Supplier;

import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.pathfinder.PathComputationType;

/**
 * Mercury Still: a glass alembic over a cast-iron base. It sits on a heater and needs no shaft. The {@code distilling}
 * state swaps to the lit, bubbling model; the Still sets it when its running flag changes. Comparator = output fill.
 */
public class MercuryStillBlock extends Block implements IBE<MercuryStillBlockEntity>, IWrenchable {

    public static final BooleanProperty DISTILLING = BooleanProperty.create("distilling");

    private final Supplier<BlockEntityType<? extends MercuryStillBlockEntity>> type;

    public MercuryStillBlock(Properties properties, Supplier<BlockEntityType<? extends MercuryStillBlockEntity>> type) {
        super(properties);
        this.type = type;
        registerDefaultState(stateDefinition.any().setValue(DISTILLING, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(DISTILLING);
    }

    /** The burner below may have changed its heat: look again on the next tick. */
    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean isMoving) {
        super.neighborChanged(state, level, pos, block, fromPos, isMoving);
        if (!level.isClientSide)
            withBlockEntityDo(level, pos, MercuryStillBlockEntity::requestHeatScan);
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return getBlockEntityOptional(level, pos).map(MercuryStillBlockEntity::comparatorSignal).orElse(0);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        IBE.onRemove(state, level, pos, newState);
    }

    @Override
    public Class<MercuryStillBlockEntity> getBlockEntityClass() {
        return MercuryStillBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends MercuryStillBlockEntity> getBlockEntityType() {
        return type.get();
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType pathType) {
        return false;
    }
}
