package com.more_recipes.even_more_recipes.travel.launch;

import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** A lobbed flight from {@code from} to {@code to} that rises {@code height} above the straight line halfway. */
public record LaunchArc(Vec3 from, Vec3 to, double height) {

    /** Blocks near either end that are not checked (the cannon, the marker and their surroundings). */
    private static final double END_GAP = 1.8;

    public Vec3 point(double u) {
        return from.lerp(to, u).add(0, 4 * height * u * (1 - u), 0);
    }

    public int ticks(double speed) {
        double flat = Math.hypot(to.x - from.x, to.z - from.z);
        return (int) Math.max(20, Math.ceil(Math.max(flat, Math.abs(to.y - from.y) + height) / speed));
    }

    /** True where a player's body at {@code point} is in no block. */
    public boolean clearAt(Level level, Vec3 point) {
        if (point.distanceToSqr(from) < END_GAP * END_GAP || point.distanceToSqr(to) < END_GAP * END_GAP)
            return true;
        return level.noCollision(new AABB(point.x - 0.3, point.y, point.z - 0.3, point.x + 0.3, point.y + 1.8, point.z + 0.3));
    }

    private boolean clear(Level level) {
        int steps = (int) Math.ceil((from.distanceTo(to) + 2 * height) / 0.6);
        for (int i = 1; i < steps; i++)
            if (!clearAt(level, point((double) i / steps)))
                return false;
        return true;
    }

    /** The lowest clear arc between the two points, or null when terrain is in the way of every one tried. */
    public static LaunchArc find(Level level, Vec3 from, Vec3 to) {
        double base = Math.max(Math.min(40, from.distanceTo(to) * 0.25), Math.abs(to.y - from.y) / 2 + 4);
        base = Math.max(6, base);
        for (double factor : new double[] { 1, 1.5, 2.25 }) {
            LaunchArc arc = new LaunchArc(from, to, base * factor);
            if (arc.clear(level))
                return arc;
        }
        return null;
    }
}
