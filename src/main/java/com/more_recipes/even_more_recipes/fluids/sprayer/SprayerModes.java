package com.more_recipes.even_more_recipes.fluids.sprayer;

import java.util.HashMap;
import java.util.Map;

import org.jetbrains.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluid;

/**
 * Registry of extra Liquid Sprayer modes: a fluid (by its source id path, e.g. {@code plaster}) and what spraying it
 * does. Stages register in their {@code commonSetup}; {@link LiquidSprayerBlockEntity} and
 * {@link LiquidSprayerMovementBehaviour} consult it for any fluid that is not one of the built-in four.
 */
public final class SprayerModes {

    /** What a fluid does when sprayed at a block. */
    public interface Mode {
        /** mB per spray. */
        int cost();

        /** Applies one spray at {@code target} (the block in front); true if something changed (and the fluid is spent). */
        boolean apply(Level level, BlockPos target, Direction facing, boolean contraption);
    }

    private static final Map<String, Mode> MODES = new HashMap<>();

    /**
     * Set by a stationary sprayer around its {@code applyAt} call (the server thread is single-threaded): whether its
     * wrench "bee safe" toggle is on. Contraption sprayers never touch it, so they are always bee safe. // X4
     */
    public static boolean beeSafe = true;

    private SprayerModes() {}

    public static void register(String fluidId, Mode mode) {
        MODES.put(fluidId, mode);
    }

    /** The mode of a fluid (source or flowing), or null. */
    public static @Nullable Mode of(Fluid fluid) {
        if (MODES.isEmpty())
            return null;
        String path = BuiltInRegistries.FLUID.getKey(fluid).getPath();
        if (path.startsWith("flowing_"))
            path = path.substring("flowing_".length());
        return MODES.get(path);
    }
}
