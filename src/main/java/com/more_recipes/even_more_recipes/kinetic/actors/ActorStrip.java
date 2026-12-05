package com.more_recipes.even_more_recipes.kinetic.actors;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.simibubi.create.content.contraptions.behaviour.MovementContext;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * The 3-wide strip of the Steel Harvester and Plough. Create hands an actor the block in front of it; the steel
 * versions also work the two blocks beside that one, at right angles to both the way the actor faces and the way the
 * contraption moves. {@link #claim} is a per-tick visited set (shared by every steel actor) so two of them side by
 * side don't work the same block twice in one tick.
 */
final class ActorStrip {

    private static ResourceKey<Level> claimedIn;
    private static long claimedAt = Long.MIN_VALUE;
    private static final Set<BlockPos> CLAIMED = new HashSet<>();

    private ActorStrip() {}

    /** The two blocks beside {@code pos}: perpendicular to the actor's facing and to the contraption's motion. */
    static List<BlockPos> sides(MovementContext context, BlockPos pos, Direction facing) {
        Vec3 look = Vec3.atLowerCornerOf(facing.getNormal());
        if (context.rotation != null)
            look = context.rotation.apply(look);
        Direction side = sideDirection(look, context.motion);
        return List.of(pos.relative(side), pos.relative(side.getOpposite()));
    }

    /** Which axis the strip runs along, given the actor's facing and the contraption's motion in world space. */
    static Direction sideDirection(Vec3 look, Vec3 motion) {
        if (motion != null) {
            Vec3 cross = look.cross(motion);
            // Facing along the motion (the usual case for a harvester on a piston): no sideways to speak of.
            if (motion.lengthSqr() > 1e-8 && cross.lengthSqr() > 0.05 * motion.lengthSqr())
                return Direction.getNearest(cross.x, cross.y, cross.z);
        }
        Direction facing = Direction.getNearest(look.x, look.y, look.z);
        return facing.getAxis().isHorizontal() ? facing.getClockWise() : Direction.EAST;
    }

    /** True the first time a position is claimed this game tick (in this dimension), false after. Server only. */
    static boolean claim(Level level, BlockPos pos) {
        long now = level.getGameTime();
        if (now != claimedAt || !level.dimension().equals(claimedIn)) {
            CLAIMED.clear();
            claimedAt = now;
            claimedIn = level.dimension();
        }
        return CLAIMED.add(pos.immutable());
    }
}
