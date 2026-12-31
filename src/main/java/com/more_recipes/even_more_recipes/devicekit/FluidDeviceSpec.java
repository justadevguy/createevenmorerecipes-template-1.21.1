package com.more_recipes.even_more_recipes.devicekit;

import java.util.ArrayList;
import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.fluids.cold.ColdLevel;
import com.simibubi.create.content.processing.recipe.HeatCondition;

/** What a {@link DeviceKit#fluid} device does: up to two fluids in, or a source block lifted from below, and one fluid out. */
public final class FluidDeviceSpec {

    record In(String match, int mb) {}

    final int ticks;
    final List<In> in = new ArrayList<>(2);
    double stress = 8;
    float minRpm = 16;
    @Nullable String out;
    int outMb;
    int depth;
    @Nullable String only;
    int lift;
    HeatCondition heat = HeatCondition.NONE;
    ColdLevel cold = ColdLevel.NONE;
    boolean pausable;

    private FluidDeviceSpec(int ticks) {
        this.ticks = ticks;
    }

    /** One batch every {@code ticks} ticks at 64 RPM. */
    public static FluidDeviceSpec every(int ticks) {
        return new FluidDeviceSpec(ticks);
    }

    /** A fluid id or "#tag" one batch uses. At most two. */
    public FluidDeviceSpec takes(String match, int mb) {
        in.add(new In(match, mb));
        return this;
    }

    public FluidDeviceSpec gives(String fluid, int mb) {
        out = fluid;
        outMb = mb;
        return this;
    }

    /** Lifts the source block up to {@code depth} blocks below, {@code mb} a batch; water with two sources beside it never runs out. */
    public FluidDeviceSpec lifts(int depth, int mb, @Nullable String only) {
        this.depth = depth;
        this.lift = mb;
        this.only = only;
        return this;
    }

    public FluidDeviceSpec stress(double perRpm) {
        stress = perRpm;
        return this;
    }

    public FluidDeviceSpec minRpm(float rpm) {
        minRpm = rpm;
        return this;
    }

    public FluidDeviceSpec heated(HeatCondition condition) {
        heat = condition;
        return this;
    }

    public FluidDeviceSpec cooled(ColdLevel level) {
        cold = level;
        return this;
    }

    public FluidDeviceSpec pausedByRedstone() {
        pausable = true;
        return this;
    }
}
