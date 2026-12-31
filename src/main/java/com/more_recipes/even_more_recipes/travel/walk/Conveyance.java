package com.more_recipes.even_more_recipes.travel.walk;

import com.more_recipes.even_more_recipes.compat.sable.SableCompat;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Moving entities with walkways and lifts. Players move themselves on the client, so these run on both sides. */
final class Conveyance {

    /** Ground friction keeps 0.546 of the velocity each tick: adding this share of a speed carries an entity at it. */
    private static final double FLOOR = 0.83;

    private Conveyance() {}

    /** Blocks per tick for a rotation speed. */
    static double speed(float rpm, double perRpm, double cap) {
        return Math.min(cap, Math.abs(rpm) / perRpm);
    }

    private static Vec3 worldDirection(Level level, BlockPos pos, Direction direction) {
        Vec3 centre = Vec3.atCenterOf(pos);
        Vec3 step = Vec3.atLowerCornerOf(direction.getNormal());
        return SableCompat.toGlobal(level, pos, centre.add(step)).subtract(SableCompat.toGlobal(level, pos, centre));
    }

    /** Carries an entity standing on the block; sneaking stands still. */
    static void carry(Level level, BlockPos pos, Entity entity, Direction direction, double speed) {
        if (speed <= 0 || entity.isSteppingCarefully() || entity.isPassenger() || !entity.onGround())
            return;
        entity.setDeltaMovement(entity.getDeltaMovement().add(worldDirection(level, pos, direction).scale(speed * FLOOR)));
    }

    /** Sets the vertical speed (positive is up) the entity will move at after this tick's gravity. */
    static void lift(Entity entity, double target) {
        Vec3 motion = entity.getDeltaMovement();
        entity.setDeltaMovement(motion.x, target / 0.98 + 0.08, motion.z);
        entity.resetFallDistance();
    }

    /** Caps a fall at {@code max} blocks per tick and forgets the height fallen. */
    static void limitFall(Entity entity, double max) {
        Vec3 motion = entity.getDeltaMovement();
        if (motion.y < -max)
            entity.setDeltaMovement(motion.x, -max, motion.z);
        entity.resetFallDistance();
    }
}
