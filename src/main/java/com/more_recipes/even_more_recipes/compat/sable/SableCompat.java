package com.more_recipes.even_more_recipes.compat.sable;

import dev.ryanhcode.sable.companion.SableCompanion;
import dev.ryanhcode.sable.companion.SubLevelAccess;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Sable compatibility, through Sable Companion (jar-in-jar). Blocks on a Sable sub-level sit at far-away "plot"
 * coordinates, so any check that mixes a block's position with a global one (a player's eyes, a block in the world)
 * must convert first. Without Sable installed, Companion's default implementation makes all of these the plain
 * vanilla calculation.
 */
public final class SableCompat {

    /** Squared distance between two points, either of which may be inside a sub-level's plot. */
    public static double distanceSqr(Level level, Vec3 a, Vec3 b) {
        // Not the (Position, Position) overload: Companion 1.6.0's fallback (no Sable) ignores Y and Z there.
        return SableCompanion.INSTANCE.distanceSquaredWithSubLevels(level, a.x, a.y, a.z, b.x, b.y, b.z);
    }

    /** {@link #distanceSqr} between the centres of two blocks. */
    public static double distanceSqr(Level level, BlockPos a, BlockPos b) {
        return distanceSqr(level, Vec3.atCenterOf(a), Vec3.atCenterOf(b));
    }

    /**
     * A global point (such as a player's eye position) in the frame of the block at {@code anchor}: unchanged in the
     * world, moved into the plot when {@code anchor} is on a sub-level.
     */
    public static Vec3 toFrameOf(Level level, BlockPos anchor, Vec3 global) {
        SubLevelAccess subLevel = SableCompanion.INSTANCE.getContaining(level, anchor);
        return subLevel == null ? global : subLevel.logicalPose().transformPositionInverse(global);
    }

    private SableCompat() {}
}
