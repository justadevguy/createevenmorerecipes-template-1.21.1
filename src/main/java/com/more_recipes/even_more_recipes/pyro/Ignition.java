package com.more_recipes.even_more_recipes.pyro;

import org.jetbrains.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.block.CandleCakeBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.gameevent.GameEvent;

/** What the Pyro ignition tools light: an {@link Ignitable} block, a campfire, candle or candle cake, else fire on the clicked face. */
public final class Ignition {

    private Ignition() {}

    /** Cheap check, safe on the client: does {@link #light} have a target? */
    public static boolean canLight(Level level, BlockPos pos, Direction face, @Nullable Player player) {
        BlockState state = level.getBlockState(pos);
        if (state.getBlock() instanceof Ignitable ignitable)
            return ignitable.canIgnite(level, pos, state);
        if (CampfireBlock.canLight(state) || CandleBlock.canLight(state) || CandleCakeBlock.canLight(state))
            return true;
        return BaseFireBlock.canBePlacedAt(level, pos.relative(face), player != null ? player.getDirection() : Direction.NORTH);
    }

    /** Lights the target (server side); true when something was lit. {@code pitch} colours the click. */
    public static boolean light(Level level, BlockPos pos, Direction face, @Nullable Player player, float pitch) {
        BlockState state = level.getBlockState(pos);
        if (state.getBlock() instanceof Ignitable ignitable)
            return ignitable.canIgnite(level, pos, state) && ignitable.ignite(level, pos, state, player);
        if (CampfireBlock.canLight(state) || CandleBlock.canLight(state) || CandleCakeBlock.canLight(state)) {
            level.playSound(null, pos, SoundEvents.FLINTANDSTEEL_USE, SoundSource.BLOCKS, 1.0f, pitch);
            level.setBlock(pos, state.setValue(BlockStateProperties.LIT, true), 11);
            level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
            return true;
        }
        BlockPos firePos = pos.relative(face);
        if (BaseFireBlock.canBePlacedAt(level, firePos, player != null ? player.getDirection() : Direction.NORTH)) {
            level.playSound(null, firePos, SoundEvents.FLINTANDSTEEL_USE, SoundSource.BLOCKS, 1.0f, pitch);
            level.setBlock(firePos, BaseFireBlock.getState(level, firePos), 11);
            level.gameEvent(player, GameEvent.BLOCK_PLACE, firePos);
            return true;
        }
        return false;
    }
}
