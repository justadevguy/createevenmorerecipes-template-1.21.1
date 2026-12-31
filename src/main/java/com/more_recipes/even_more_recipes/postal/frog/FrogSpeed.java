package com.more_recipes.even_more_recipes.postal.frog;

import com.more_recipes.even_more_recipes.casing_expansion.logistics.TieredFrogportBlockEntity;
import com.more_recipes.even_more_recipes.compat.sable.SableCompat;
import com.more_recipes.even_more_recipes.compressed_frogport.CompressedFrogport;
import com.more_recipes.even_more_recipes.network.frogport.CargoFrogportBlockEntity;
import com.simibubi.create.content.logistics.packagePort.frogport.FrogportBlockEntity;
import com.simibubi.create.infrastructure.config.AllConfigs;

/**
 * Throw / catch speed and reach of any frogport, for FrogportBlockEntityMixin (which can't hold helpers), the goggles and the
 * Frogport Whistle. Create chases the throw animation to 1 at a fixed step per tick; the step is multiplied by the frogport's
 * own speed (Cargo 2x, Tiered Cast Iron 1.5x / Steel 2x / Titanium 3x) and by {@link #POND_MULTIPLIER} next to a Frog Pond.
 */
public final class FrogSpeed {

    /** Throw speed multiplier of a frogport with a Frog Pond on any of its six sides. */
    public static final float POND_MULTIPLIER = 1.5F;

    public static float multiplier(FrogportBlockEntity be) {
        return ownSpeed(be) * (be instanceof PondAware pond && pond.createevenmorerecipes$nearPond() ? POND_MULTIPLIER : 1);
    }

    /** The frogport's own speed, without the pond. */
    public static float ownSpeed(FrogportBlockEntity be) {
        if (be instanceof CargoFrogportBlockEntity cargo)
            return cargo.throwSpeed();
        if (be instanceof TieredFrogportBlockEntity tiered)
            return tiered.tier().frogportSpeedMultiplier;
        return 1;
    }

    /** Placement reach in blocks: Create's {@code packagePortRange}, or our frogport's own when longer. */
    public static int reach(FrogportBlockEntity be) {
        return (Integer) CompressedFrogport.range(AllConfigs.server().logistics.packagePortRange.get(), CompressedFrogport.block(be));
    }

    /** Whether the two blocks are within {@code range} blocks of each other (Sable: either may be on a sub-level). */
    public static boolean within(net.minecraft.world.level.Level level, net.minecraft.core.BlockPos a, net.minecraft.core.BlockPos b, int range) {
        return SableCompat.distanceSqr(level, a, b) <= (double) range * range;
    }

    private FrogSpeed() {}
}
