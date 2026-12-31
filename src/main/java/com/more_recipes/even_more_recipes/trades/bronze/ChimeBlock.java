package com.more_recipes.even_more_recipes.trades.bronze;

import com.more_recipes.even_more_recipes.frontier2.textile.ShapedBlock;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.VoxelShape;

/** A cast bell or gong (chat 9): a fixed-shape decor block that rings at its own pitch when right-clicked. */
public class ChimeBlock extends ShapedBlock {

    private final float pitch;

    public ChimeBlock(Properties properties, VoxelShape shape, float pitch) {
        super(properties, shape);
        this.pitch = pitch;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        level.playSound(null, pos, SoundEvents.BELL_BLOCK, SoundSource.BLOCKS, 1.5F, pitch);
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
