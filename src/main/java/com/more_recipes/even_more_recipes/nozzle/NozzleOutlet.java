package com.more_recipes.even_more_recipes.nozzle;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.content.kinetics.fan.AirCurrent;
import com.simibubi.create.content.kinetics.fan.IAirCurrentSource;
import com.simibubi.create.content.kinetics.fan.processing.FanProcessingType;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;

/**
 * One side of a nozzle, blowing (or pulling) like an Encased Fan facing that way. Its {@link NozzleAirCurrent} is a
 * normal Create air current, so it processes and pushes exactly as a fan's does. The nozzle block entity owns and
 * ticks it; speed, range, carried type and boost all come from the nozzle's active feed.
 */
public class NozzleOutlet implements IAirCurrentSource {
    public final NozzleBlockEntity nozzle;
    public final Direction side;
    public final NozzleAirCurrent current;

    public NozzleOutlet(NozzleBlockEntity nozzle, Direction side) {
        this.nozzle = nozzle;
        this.side = side;
        this.current = new NozzleAirCurrent(this);
    }

    @Override
    public AirCurrent getAirCurrent() {
        return current;
    }

    @Override
    @Nullable
    public Level getAirCurrentWorld() {
        return nozzle.getLevel();
    }

    @Override
    public BlockPos getAirCurrentPos() {
        return nozzle.getBlockPos();
    }

    /** Positive while pushing, negative while pulling (as a fan's), zero when the nozzle is idle or this vent is shut. */
    @Override
    public float getSpeed() {
        if (!nozzle.isOutletActive(side))
            return 0;
        float speed = nozzle.outletSpeed();
        return nozzle.outletsPushing() ? speed : -speed;
    }

    @Override
    public Direction getAirflowOriginSide() {
        return side;
    }

    @Override
    @Nullable
    public Direction getAirFlowDirection() {
        if (getSpeed() == 0)
            return null;
        return nozzle.outletsPushing() ? side : side.getOpposite();
    }

    @Override
    public float getMaxDistance() {
        return nozzle.outletRange();
    }

    @Override
    public boolean isSourceRemoved() {
        return nozzle.isRemoved();
    }

    /** The processing type this outlet starts with (AirCurrentNozzleMixin): the feed's, only while pushing. */
    @Nullable
    public FanProcessingType inheritedType() {
        return nozzle.outletsPushing() ? nozzle.carriedType() : null;
    }

    /** The root fan's Fan Extension multiplier, carried through every nozzle. */
    public int boost() {
        return nozzle.boost();
    }

    /** The nozzle's hop count (1 when fed straight from a fan). */
    public int hop() {
        return nozzle.hop();
    }
}
