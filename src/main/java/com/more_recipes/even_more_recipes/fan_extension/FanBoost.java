package com.more_recipes.even_more_recipes.fan_extension;

import com.more_recipes.even_more_recipes.extension.ExtensionBlock;
import com.more_recipes.even_more_recipes.maintenance.MachineBuffs;
import com.simibubi.create.content.kinetics.fan.EncasedFanBlock;
import com.simibubi.create.content.kinetics.fan.EncasedFanBlockEntity;
import com.simibubi.create.content.kinetics.fan.IAirCurrentSource;
import com.more_recipes.even_more_recipes.millworks.kinetic.IndustrialFans;
import com.more_recipes.even_more_recipes.nozzle.NozzleOutlet;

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
    private static boolean fromNozzle = false;
    /** Maintenance speed buffs of the ticking fan (Lubrication, Cooling, Overdrive; cap applied). */
    private static float buff = 1;

    private FanBoost() {}

    public static int current() {
        return current;
    }

    /** The ticking fan's Maintenance speed factor (1 outside AirCurrent.tick or for nozzle outlets). */
    public static float buff() {
        return buff;
    }

    /** Position of the fan whose air current is ticking right now, or null outside AirCurrent.tick. */
    public static BlockPos origin() {
        return origin;
    }

    /** True while the ticking air current is a nozzle outlet's (for the nozzle advancements). */
    public static boolean fromNozzle() {
        return fromNozzle;
    }

    public static void begin(IAirCurrentSource source) {
        Level level = source.getAirCurrentWorld();
        if (level == null || level.isClientSide)
            return;
        origin = source.getAirCurrentPos();
        current = multiplierFor(level, source);
        buff = source instanceof EncasedFanBlockEntity fan ? MachineBuffs.speedFactor(fan) : 1;
        fromNozzle = source instanceof NozzleOutlet;
    }

    public static void end(IAirCurrentSource source) {
        Level level = source.getAirCurrentWorld();
        if (level == null || level.isClientSide)
            return;
        current = 1;
        buff = 1;
        origin = null;
        fromNozzle = false;
    }

    /**
     * The Fan Extension multiplier of any air current source: a fan's best extension, a nozzle outlet's root fan's
     * (carried through every nozzle), otherwise 1.
     */
    public static int multiplierFor(Level level, IAirCurrentSource source) {
        if (source instanceof EncasedFanBlockEntity fan)
            return multiplierFor(level, fan);
        if (source instanceof NozzleOutlet outlet)
            return outlet.boost();
        return 1;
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
                && extension.getBlockState().getValue(ExtensionBlock.FACING) == side.getOpposite())
                best = Math.max(best, extension.getProcessingMultiplier());
        }
        // M10: an Industrial Fan processes 2x as fast by itself (multiplied with its extension).
        return best * IndustrialFans.processingMultiplier(fan);
    }
}
