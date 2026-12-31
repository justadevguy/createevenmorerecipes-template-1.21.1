package com.more_recipes.even_more_recipes.trades.late;

import com.more_recipes.even_more_recipes.frontier2.textile.ShapedBlock;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * The Tally Counter (chat 10, Brass): counts redstone pulses, 0 to 15 and back to 0. A comparator reads the count. Right-click adds
 * one, sneak + right-click resets. No block entity, no ticking: the count lives in the {@code count} block state.
 */
public class TallyCounterBlock extends ShapedBlock {

    public static final IntegerProperty COUNT = IntegerProperty.create("count", 0, 15);
    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;

    public TallyCounterBlock(Properties properties, VoxelShape shape) {
        super(properties, shape);
        registerDefaultState(defaultBlockState().setValue(COUNT, 0).setValue(POWERED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(COUNT, POWERED);
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean isMoving) {
        if (level.isClientSide)
            return;
        boolean powered = level.hasNeighborSignal(pos);
        if (powered == state.getValue(POWERED))
            return;
        BlockState next = state.setValue(POWERED, powered);
        if (powered)
            next = next.setValue(COUNT, (state.getValue(COUNT) + 1) % 16);
        level.setBlock(pos, next, 3);
        if (powered)
            level.playSound(null, pos, SoundEvents.UI_BUTTON_CLICK.value(), SoundSource.BLOCKS, 0.5F, 1.4F);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide) {
            int count = player.isShiftKeyDown() ? 0 : (state.getValue(COUNT) + 1) % 16;
            level.setBlock(pos, state.setValue(COUNT, count), 3);
            level.playSound(null, pos, SoundEvents.UI_BUTTON_CLICK.value(), SoundSource.BLOCKS, 0.5F, player.isShiftKeyDown() ? 0.8F : 1.4F);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return state.getValue(COUNT);
    }
}
