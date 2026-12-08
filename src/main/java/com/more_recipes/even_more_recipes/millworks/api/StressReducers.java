package com.more_recipes.even_more_recipes.millworks.api;

import java.util.Iterator;
import java.util.Map;

import com.simibubi.create.content.kinetics.KineticNetwork;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;

import net.minecraft.core.BlockPos;

/**
 * Network-wide stress reduction (Bronze Shaft Bushing). A reducer reports itself from its {@code lazyTick}; the network
 * it is in subtracts the sum of the reductions reported in the last {@link #HOLD_TICKS} ticks, capped at {@link #MAX},
 * from every member's positive stress ({@code KineticNetworkStressReducerMixin}; it multiplies with the Gear Oil
 * factor, and skips Flywheel Accumulators as Gear Oil does).
 */
public final class StressReducers {

    private StressReducers() {}

    /** A report holds this long; lazy ticks come every 20. */
    public static final int HOLD_TICKS = 40;
    /** Total reduction cap (20%). */
    public static final float MAX = 0.20f;

    /** Implemented by Create's {@code KineticNetwork} through the mixin. */
    public interface ReducedNetwork {
        /** Reporter position → {reduction, expiry game time}. */
        Map<BlockPos, float[]> createevenmorerecipes$reducers();

        float createevenmorerecipes$reduction();

        void createevenmorerecipes$setReduction(float reduction);
    }

    /** Report from a reducer's {@code lazyTick}; refreshes the network's stress when the total changes. */
    public static void report(KineticBlockEntity be, float reduction) {
        if (be.getLevel() == null || be.getLevel().isClientSide || !be.hasNetwork())
            return;
        KineticNetwork network = be.getOrCreateNetwork();
        if (!(network instanceof ReducedNetwork reduced))
            return;
        long now = be.getLevel().getGameTime();
        reduced.createevenmorerecipes$reducers().put(be.getBlockPos().immutable(), new float[] { reduction, now + HOLD_TICKS });
        refresh(network, reduced, now);
    }

    /** Call when a reducer stops reducing (removed, grease ran out, network changed). */
    public static void withdraw(KineticBlockEntity be) {
        if (be.getLevel() == null || be.getLevel().isClientSide || !be.hasNetwork())
            return;
        KineticNetwork network = be.getOrCreateNetwork();
        if (!(network instanceof ReducedNetwork reduced))
            return;
        if (reduced.createevenmorerecipes$reducers().remove(be.getBlockPos()) != null)
            refresh(network, reduced, be.getLevel().getGameTime());
    }

    /** The network's current total reduction (0 to {@link #MAX}). */
    public static float reductionOf(KineticNetwork network) {
        return network instanceof ReducedNetwork reduced ? reduced.createevenmorerecipes$reduction() : 0;
    }

    private static void refresh(KineticNetwork network, ReducedNetwork reduced, long now) {
        float total = 0;
        for (Iterator<float[]> it = reduced.createevenmorerecipes$reducers().values().iterator(); it.hasNext(); ) {
            float[] entry = it.next();
            if (entry[1] < now)
                it.remove();
            else
                total += entry[0];
        }
        total = Math.min(MAX, total);
        if (Math.abs(total - reduced.createevenmorerecipes$reduction()) > 1.0e-4f) {
            reduced.createevenmorerecipes$setReduction(total);
            network.updateStress();
        }
    }
}
