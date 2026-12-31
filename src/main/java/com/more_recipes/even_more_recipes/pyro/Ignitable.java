package com.more_recipes.even_more_recipes.pyro;

import org.jetbrains.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A block the Pyro ignition tools (Flint Striker, Tinderbox, Oil Lighter) can light: implement it on the block (Fire Pit, Bonfire,
 * Fireplace, ...). {@link Ignition} asks it before the vanilla campfire / candle / fire cases.
 */
public interface Ignitable {

    /** True when {@link #ignite} would light the block (cheap: asked on the client too). */
    boolean canIgnite(Level level, BlockPos pos, BlockState state);

    /** Lights the block; true when something happened. Server side only. */
    boolean ignite(Level level, BlockPos pos, BlockState state, @Nullable Player player);
}
