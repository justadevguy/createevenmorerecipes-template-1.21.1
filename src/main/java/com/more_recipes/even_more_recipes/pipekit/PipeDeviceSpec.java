package com.more_recipes.even_more_recipes.pipekit;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.neoforged.neoforge.fluids.FluidStack;
import org.jetbrains.annotations.Nullable;

/**
 * What an inline pipe device does to the fluid that goes through it: takes it in at the back, gives it out at the front ({@code FACING}).
 * {@link #of} alone only measures; every device measures its flow (goggles, comparator, Display Link).
 */
public final class PipeDeviceSpec {

    public static final int COMPRESSED_FACTOR = 4;

    /** What a redstone signal does. DOSE: each new signal lets one dose through. */
    public enum Redstone { NOTHING, STOPS, OPENS, DOSE }

    /** The dial on its sides: none, the flow in mB a tick, or the dose in steps of 10 mB. */
    public enum Dial { NONE, FLOW, DOSE }

    final int rate;
    Redstone redstone = Redstone.NOTHING;
    Dial dial = Dial.NONE;
    int maxDose;
    boolean heat;
    @Nullable String only;
    @Nullable String into;
    int in = 1;
    int out = 1;

    private PipeDeviceSpec(int rate) {
        this.rate = rate;
    }

    /** @param rate the most that goes through, in mB a tick */
    public static PipeDeviceSpec of(int rate) {
        return new PipeDeviceSpec(rate);
    }

    public PipeDeviceSpec redstone(Redstone redstone) {
        this.redstone = redstone;
        return this;
    }

    /** A dial for the flow, from 1 mB a tick to the rate. */
    public PipeDeviceSpec flowDial() {
        dial = Dial.FLOW;
        return this;
    }

    /** Closed, but for one dose (set by a dial up to {@code max} mB) at each new redstone signal. */
    public PipeDeviceSpec doses(int max) {
        dial = Dial.DOSE;
        redstone = Redstone.DOSE;
        maxDose = max;
        return this;
    }

    /** Only this fluid ("ns:id" or "#ns:tag") passes. */
    public PipeDeviceSpec only(String fluid) {
        only = fluid;
        return this;
    }

    /** Turns {@code in} mB of what passes into {@code out} mB of another fluid. Use with {@link #only}. */
    public PipeDeviceSpec turnsInto(String fluid, int in, int out) {
        into = fluid;
        this.in = in;
        this.out = out;
        return this;
    }

    /** Works only over a burner. */
    public PipeDeviceSpec needsHeat() {
        heat = true;
        return this;
    }

    boolean accepts(FluidStack stack) {
        if (stack.isEmpty())
            return false;
        if (only == null)
            return true;
        return only.startsWith("#") ? stack.is(TagKey.create(Registries.FLUID, ResourceLocation.parse(only.substring(1))))
            : BuiltInRegistries.FLUID.getKey(stack.getFluid()).equals(ResourceLocation.parse(only));
    }

    /** {@code amount} mB of what comes out for {@code stack}. */
    FluidStack result(FluidStack stack, int amount) {
        return into == null ? stack.copyWithAmount(amount)
            : new FluidStack(BuiltInRegistries.FLUID.get(ResourceLocation.parse(into)), amount);
    }
}
