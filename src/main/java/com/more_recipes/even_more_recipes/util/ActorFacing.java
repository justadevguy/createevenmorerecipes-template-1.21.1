package com.more_recipes.even_more_recipes.util;

import com.simibubi.create.content.contraptions.behaviour.MovementContext;

import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;

/**
 * A contraption actor's working direction in the WORLD: the block's local facing turned by the contraption's current
 * rotation (a train that took a corner, a bearing). Create's Deployer does the same ({@code context.rotation}); reading the
 * block state's facing directly is only right while the contraption has not turned.
 */
public final class ActorFacing {

    private ActorFacing() {}

    public static Direction world(MovementContext context, Direction localFacing) {
        Vec3 rotated = context.rotation.apply(Vec3.atLowerCornerOf(localFacing.getNormal()));
        return Direction.getNearest(rotated.x, rotated.y, rotated.z);
    }
}
