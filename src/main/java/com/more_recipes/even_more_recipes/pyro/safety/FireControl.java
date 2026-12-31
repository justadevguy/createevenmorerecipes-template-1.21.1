package com.more_recipes.even_more_recipes.pyro.safety;

import java.util.Map;
import java.util.WeakHashMap;

import com.more_recipes.even_more_recipes.infrastructure.signals.FactorySirenBlock;
import com.more_recipes.even_more_recipes.infrastructure.signals.WarningBeaconBlock;
import com.more_recipes.even_more_recipes.infrastructure.water.SprinklerBlock;

import it.unimi.dsi.fastutil.longs.Long2LongOpenHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * What a Fire Control Panel in alarm drives: Factory Sirens and Sprinklers are told by {@link #driven} (they check it next to their own
 * redstone input; a driven Sprinkler sprays whatever its mode), Warning Beacons are lit directly. A drive is a game-time deadline that
 * the panel refreshes every check, so a removed or unloaded panel lets go by itself.
 */
public final class FireControl {

    private static final Map<Level, Long2LongOpenHashMap> DRIVEN = new WeakHashMap<>();

    private FireControl() {}

    public enum Role { INPUT, OUTPUT, NONE }

    /** Sirens, Sprinklers and Warning Beacons are outputs; any other redstone source (Smoke, Heat, Gas Detector, ...) is an input. */
    public static Role roleOf(BlockState state) {
        if (state.getBlock() instanceof FactorySirenBlock || state.getBlock() instanceof SprinklerBlock
            || state.getBlock() instanceof WarningBeaconBlock)
            return Role.OUTPUT;
        if (state.getBlock() instanceof FireControlPanelBlock)
            return Role.NONE;
        return state.isSignalSource() ? Role.INPUT : Role.NONE;
    }

    public static void drive(Level level, BlockPos pos, long until) {
        DRIVEN.computeIfAbsent(level, l -> new Long2LongOpenHashMap()).put(pos.asLong(), until);
    }

    public static void release(Level level, BlockPos pos) {
        Long2LongOpenHashMap map = DRIVEN.get(level);
        if (map != null)
            map.remove(pos.asLong());
    }

    /** Whether a panel in alarm currently drives the output at {@code pos}. */
    public static boolean driven(Level level, BlockPos pos) {
        if (level == null || level.isClientSide)
            return false;
        Long2LongOpenHashMap map = DRIVEN.get(level);
        if (map == null || map.isEmpty())
            return false;
        long until = map.getOrDefault(pos.asLong(), Long.MIN_VALUE);
        return until >= level.getGameTime();
    }
}
