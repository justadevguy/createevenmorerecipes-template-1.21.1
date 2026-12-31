package com.more_recipes.even_more_recipes.logistics2.cannon;

import org.jetbrains.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;

/**
 * The path of a shot: a parabola from the muzzle to the net, its top {@link #height} above the straight line between
 * them (2 blocks plus 0.3 per block of horizontal distance, so a mortar-like lob). The server and the client share this
 * maths; all points are global world points (Sable sub-level blocks are converted before).
 */
public record CannonArc(Vec3 from, Vec3 to, double height) {

    /** Distance between two checked points along the arc. */
    private static final double STEP = 1.5;

    public static CannonArc between(Vec3 from, Vec3 to) {
        double dx = to.x - from.x, dz = to.z - from.z;
        return new CannonArc(from, to, 2 + Math.sqrt(dx * dx + dz * dz) * 0.3);
    }

    public Vec3 at(double t) {
        return from.lerp(to, t).add(0, 4 * height * t * (1 - t), 0);
    }

    private int samples() {
        double dx = to.x - from.x, dz = to.z - from.z;
        return Math.max(4, (int) Math.ceil((Math.sqrt(dx * dx + dz * dz) + 2 * height + Math.abs(to.y - from.y)) / STEP));
    }

    /** The arc's length, summed over its samples. */
    public double length() {
        int n = samples();
        double length = 0;
        Vec3 last = from;
        for (int i = 1; i <= n; i++) {
            Vec3 next = at(i / (double) n);
            length += next.distanceTo(last);
            last = next;
        }
        return length;
    }

    /** Ticks a shot at {@code speed} blocks per tick takes (at least 5). */
    public int ticks(float speed) {
        return Math.max(5, (int) Math.ceil(length() / speed));
    }

    /**
     * The first point where a block stands in the way, or null when the arc is clear. Hits inside {@code ignore} (the
     * net itself) do not count.
     */
    @Nullable
    public Vec3 firstBlock(Level level, BlockPos ignore) {
        int n = samples();
        Vec3 last = from;
        for (int i = 1; i <= n; i++) {
            Vec3 next = at(i / (double) n);
            BlockHitResult hit = level.clip(new ClipContext(last, next, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE,
                CollisionContext.empty()));
            if (hit.getType() == HitResult.Type.BLOCK && !hit.getBlockPos().equals(ignore))
                return hit.getLocation();
            last = next;
        }
        return null;
    }

    /** Points every {@code spacing} blocks along the arc, up to {@code end} (a point on it) or the whole way. */
    public java.util.List<Vec3> points(double spacing, @Nullable Vec3 end) {
        int n = Math.max(2, (int) Math.ceil(length() / spacing));
        java.util.List<Vec3> points = new java.util.ArrayList<>();
        for (int i = 0; i <= n; i++) {
            Vec3 p = at(i / (double) n);
            points.add(p);
            if (end != null && p.distanceToSqr(end) < spacing * spacing)
                break;
        }
        return points;
    }
}
