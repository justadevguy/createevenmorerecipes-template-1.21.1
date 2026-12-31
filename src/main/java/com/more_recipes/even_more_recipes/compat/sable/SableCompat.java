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

    /**
     * The other way round from {@link #toFrameOf}: a point in the frame of the block at {@code anchor} (inside a
     * sub-level's plot when the block is on one) as a global world point. Unchanged without Sable or off a sub-level.
     */
    public static Vec3 toGlobal(Level level, BlockPos anchor, Vec3 local) {
        SubLevelAccess subLevel = SableCompanion.INSTANCE.getContaining(level, anchor);
        return subLevel == null ? local : subLevel.logicalPose().transformPosition(local);
    }

    /** Whether two blocks share a frame: both in the world, or both on the same sub-level (always true without Sable). */
    public static boolean sameFrame(Level level, BlockPos a, BlockPos b) {
        return SableCompanion.INSTANCE.getContaining(level, a) == SableCompanion.INSTANCE.getContaining(level, b);
    }

    /** Whether the block at {@code pos} is on a Sable sub-level (always false without Sable). */
    public static boolean onSubLevel(Level level, BlockPos pos) {
        return SableCompanion.INSTANCE.getContaining(level, pos) != null;
    }

    /**
     * The angle in degrees (0 to 180) between {@code up}, a direction in the block's own frame, and world up, including the
     * rotation of the sub-level the block is on. Returns -1 when the block is not on a sub-level (Sable absent too), so the
     * caller falls back to the plain direction.
     */
    public static double tiltDegrees(Level level, BlockPos pos, net.minecraft.core.Direction up) {
        SubLevelAccess subLevel = SableCompanion.INSTANCE.getContaining(level, pos);
        if (subLevel == null)
            return -1;
        org.joml.Vector3d v = subLevel.logicalPose().orientation().transform(new org.joml.Vector3d(up.getStepX(), up.getStepY(), up.getStepZ()));
        double length = v.length();
        return length < 1.0E-9 ? 0 : Math.toDegrees(Math.acos(Math.max(-1, Math.min(1, v.y / length))));
    }

    /**
     * The compass bearing in degrees (0 = north, 90 = east, clockwise, 0 to 360) of the block frame's north (-Z) once the
     * sub-level the block is on has been rotated; -1 when the block is not on a sub-level (Sable absent too), so the caller
     * falls back to the player's own heading. Not tested on a live sub-level.
     */
    public static double headingDegrees(Level level, BlockPos pos) {
        SubLevelAccess subLevel = SableCompanion.INSTANCE.getContaining(level, pos);
        if (subLevel == null)
            return -1;
        org.joml.Vector3d v = subLevel.logicalPose().orientation().transform(new org.joml.Vector3d(0, 0, -1));
        double bearing = Math.toDegrees(Math.atan2(v.x, -v.z));
        return (bearing % 360 + 360) % 360;
    }

    /**
     * The speed (length of the global velocity Sable reports, metres per second) of the sub-level the block at {@code pos} is on, at
     * that block; -1 when the block is not on a sub-level. Not tested on a live sub-level.
     */
    public static double speedAt(Level level, BlockPos pos) {
        if (!onSubLevel(level, pos))
            return -1;
        return SableCompanion.INSTANCE.getVelocity(level, (net.minecraft.core.Position) Vec3.atCenterOf(pos)).length();
    }

    private SableCompat() {}
}
