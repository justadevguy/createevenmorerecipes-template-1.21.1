package com.more_recipes.even_more_recipes.travel.water;

import java.util.List;

import com.more_recipes.even_more_recipes.compat.sable.SableCompat;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Finding and pushing boats. A boat is moved only by the side that controls it (the client for a player's boat, the server
 * otherwise), so every water block ticks on both sides and only the controlling side is written to.
 */
final class Boating {

    /** A boat on water keeps this share of its speed each tick, so a velocity of speed / DRAG moves it at speed. */
    private static final double DRAG = 0.9;

    private Boating() {}

    /**
     * The boats within {@code width} of the line a-b (horizontally, ends rounded) and between {@code below} and
     * {@code above} of its height. a and b are in the frame of {@code origin}, boats are in the world.
     */
    static List<Boat> along(Level level, BlockPos origin, Vec3 a, Vec3 b, double width, double below, double above) {
        AABB box = new AABB(SableCompat.toGlobal(level, origin, a), SableCompat.toGlobal(level, origin, b))
            .inflate(width + 1, Math.max(below, above) + 1, width + 1);
        // Water blocks push every tick, so this cannot be throttled; the box is bounded by the block's reach.
        return level.getEntitiesOfClass(Boat.class, box, boat -> { // perf-ok
            Vec3 p = SableCompat.toFrameOf(level, origin, boat.position());
            double t = project(a, b, p);
            Vec3 on = a.lerp(b, t);
            double dx = p.x - on.x, dz = p.z - on.z, dy = p.y - on.y;
            return dx * dx + dz * dz <= width * width && dy >= -below && dy <= above;
        });
    }

    /** How far along a-b (0 to 1) the point closest to {@code p} lies, seen from above. */
    private static double project(Vec3 a, Vec3 b, Vec3 p) {
        double x = b.x - a.x, z = b.z - a.z;
        double lengthSqr = x * x + z * z;
        return lengthSqr < 1.0e-6 ? 0 : Mth.clamp(((p.x - a.x) * x + (p.z - a.z) * z) / lengthSqr, 0, 1);
    }

    /**
     * Carries a boat at {@code speed} blocks per tick from a towards b and draws it onto the line. A boat already faster
     * keeps its speed.
     */
    static void steer(Level level, BlockPos origin, Boat boat, Vec3 a, Vec3 b, double speed) {
        if (speed <= 0 || !boat.isControlledByLocalInstance())
            return;
        Vec3 from = SableCompat.toGlobal(level, origin, a);
        Vec3 to = SableCompat.toGlobal(level, origin, b);
        Vec3 direction = new Vec3(to.x - from.x, 0, to.z - from.z).normalize();
        Vec3 offset = new Vec3(boat.getX() - from.x, 0, boat.getZ() - from.z);
        Vec3 aside = offset.subtract(direction.scale(offset.dot(direction)));
        Vec3 motion = boat.getDeltaMovement();
        double forward = Math.max(motion.x * direction.x + motion.z * direction.z, speed / DRAG);
        Vec3 pull = aside.scale(-0.08);
        if (pull.lengthSqr() > 0.01)
            pull = pull.normalize().scale(0.1);
        boat.setDeltaMovement(direction.x * forward + pull.x, motion.y, direction.z * forward + pull.z);
    }

    /** Holds a boat at {@code point}, pulling it there gently. */
    static void hold(Level level, BlockPos origin, Boat boat, Vec3 point) {
        if (!boat.isControlledByLocalInstance())
            return;
        Vec3 target = SableCompat.toGlobal(level, origin, point);
        boat.setDeltaMovement((target.x - boat.getX()) * 0.15, boat.getDeltaMovement().y, (target.z - boat.getZ()) * 0.15);
    }
}
