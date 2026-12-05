package com.more_recipes.even_more_recipes.fan_extension;

import com.simibubi.create.content.kinetics.fan.EncasedFanBlock;
import com.simibubi.create.content.kinetics.fan.EncasedFanBlockEntity;
import com.simibubi.create.content.kinetics.fan.IAirCurrentSource;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.level.Level;

/**
 * Holds the processing speed-up for the air current that is ticking right now.
 *
 * AirCurrentMixin calls {@link #begin} at the start of each AirCurrent.tick() and {@link #end} when it
 * finishes. FanProcessingMixin reads {@link #current()} while Create processes the items in that current.
 * Only the server thread touches this (the client never processes fan recipes).
 */
public final class FanBoost {
    private static int current = 1;
    private static BlockPos origin = null;

    private FanBoost() {}

    public static int current() {
        return current;
    }

    /** Position of the fan whose air current is ticking right now, or null outside AirCurrent.tick. */
    public static BlockPos origin() {
        return origin;
    }

    public static void begin(IAirCurrentSource source) {
        Level level = source.getAirCurrentWorld();
        if (level == null || level.isClientSide)
            return;
        origin = source.getAirCurrentPos();
        current = source instanceof EncasedFanBlockEntity fan ? multiplierFor(level, fan) : 1;
    }

    public static void end(IAirCurrentSource source) {
        Level level = source.getAirCurrentWorld();
        if (level == null || level.isClientSide)
            return;
        current = 1;
        origin = null;
    }

    /**
     * Best speed-up among extensions pointing at this fan's four sides. Only one counts (they don't stack). Also used
     * by the Flotation Cell, which is driven by the air of a fan.
     */
    public static int multiplierFor(Level level, EncasedFanBlockEntity fan) {
        BlockPos fanPos = fan.getBlockPos();
        Axis fanAxis = fan.getBlockState().getValue(EncasedFanBlock.FACING).getAxis();
        int best = 1;
        for (Direction side : Direction.values()) {
            if (side.getAxis() == fanAxis)
                continue;
            BlockPos pos = fanPos.relative(side);
            if (!level.isLoaded(pos))
                continue;
            if (level.getBlockEntity(pos) instanceof FanExtensionBlockEntity extension
                && extension.getBlockState().getValue(FanExtensionBlock.FACING) == side.getOpposite())
                best = Math.max(best, extension.getProcessingMultiplier());
        }
        return best;
    }
}
