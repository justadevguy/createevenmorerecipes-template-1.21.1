package com.more_recipes.even_more_recipes.kinetic.transmission;

import com.more_recipes.even_more_recipes.kinetic.KineticTier;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

/**
 * Ratio Gearbox: a steel-cased inline gearbox. The downstream face turns at the input times a ratio chosen in its
 * value box (1/8 to 8); a redstone signal reverses it, exactly as it powers a Gearshift ({@code POWERED}).
 */
public class RatioGearboxBlock extends TransmissionBlock {

    /** True while a redstone signal reverses the downstream direction. */
    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;

    public RatioGearboxBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(POWERED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(POWERED);
        super.createBlockStateDefinition(builder);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = super.getStateForPlacement(context);
        return state == null ? null : state.setValue(POWERED, context.getLevel().hasNeighborSignal(context.getClickedPos()));
    }

    @Override
    public void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean isMoving) {
        if (level.isClientSide)
            return;
        if (state.getValue(POWERED) != level.hasNeighborSignal(pos)) {
            // Cut the downstream side off now, flip the state, and let it re-attach with the new direction next tick.
            detachKinetics(level, pos, true);
            level.setBlock(pos, state.cycle(POWERED), Block.UPDATE_CLIENTS);
        }
    }

    @Override
    public BlockEntityType<? extends TransmissionBlockEntity> getBlockEntityType() {
        return KineticTier.RATIO_GEARBOX_BE.get();
    }
}
