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
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * The Carillon (chat 10, Bronze): a rack of cast bells. Every time the redstone signal into it changes to a new strength from 1 to 15
 * it rings one bell: strength 1 is the deepest, 15 the brightest (a full octave and a half of semitones around the Church Bell).
 * No block entity, no ticking; the last strength is kept in the {@code power} block state.
 */
public class CarillonBlock extends ShapedBlock {

    public static final IntegerProperty POWER = BlockStateProperties.POWER;

    public CarillonBlock(Properties properties, VoxelShape shape) {
        super(properties, shape);
        registerDefaultState(defaultBlockState().setValue(POWER, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(POWER);
    }

    /** Pitch of strength 1..15: 2^((n - 8) / 12), 0.63 to 1.5. */
    public static float pitch(int strength) {
        return (float) Math.pow(2.0, (strength - 8) / 12.0);
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean isMoving) {
        if (level.isClientSide)
            return;
        int signal = level.getBestNeighborSignal(pos);
        if (signal != state.getValue(POWER)) {
            level.setBlock(pos, state.setValue(POWER, signal), 3);
            if (signal > 0)
                level.playSound(null, pos, SoundEvents.BELL_BLOCK, SoundSource.BLOCKS, 1.6F, pitch(signal));
        }
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        level.playSound(null, pos, SoundEvents.BELL_BLOCK, SoundSource.BLOCKS, 1.6F, pitch(8));
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
