package com.more_recipes.even_more_recipes.smart_pump;

import org.joml.Quaternionf;
import org.joml.Vector3f;

import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;

/**
 * Where the Smart Mechanical Pump's parts sit. Everything is given in MODEL space: the facing=up model, whose output
 * flange (the FACING side) is y 13..16 and input flange y 0..3, both x/z 2..14; the cog fills y 3..13 with teeth
 * reaching x/z -1..17, so the flanges are the only free faces. The blockstate rotates that model exactly like Create's
 * pump (up: none, down: x180, north: x90, south: x90 y180, east: x90 y90, west: x90 y270); these helpers apply the same
 * rotation, so the model (assets), the value boxes (block entity) and the renderer (label) all agree.
 */
public final class SmartPumpGeometry {

    // On a horizontal pump (the usual case) model +Z is world UP and model +-X are the horizontal sides, so the filter
    // slot and the label sit on top, where they can be reached and read; on a vertical pump they face sideways.

    /** Model side of the output flange carrying the fluid filter slot (the top of a horizontal pump). */
    public static final Direction FILTER_SIDE = Direction.SOUTH;
    /** Model point (voxels) of the filter slot: centre of the output flange's south face. */
    public static final Vec3 FILTER_POINT = new Vec3(8, 14.5, 14);

    /** Model side of the output flange carrying the Stock Demand item slot (shown in Stock Demand mode only). */
    public static final Direction DEMAND_SIDE = Direction.WEST;
    /** Model point (voxels) of the demand slot: centre of the output flange's west face. */
    public static final Vec3 DEMAND_POINT = new Vec3(2, 14.5, 8);

    /** Model side of the output flange carrying the mode scroll box. */
    public static final Direction MODE_SIDE = Direction.EAST;
    /** Model point (voxels) of the mode scroll box: centre of the output flange's east face. */
    public static final Vec3 MODE_POINT = new Vec3(14, 14.5, 8);

    /**
     * The two display plates for the live mB/t label, on the input flange's north and south faces. Each plate is a
     * model element 10 voxels long (x 3..13) and 2 voxels tall (y 0.5..2.5), 0.1 voxel proud of the flange:
     * north plate z 1.9..2, south plate z 14..14.1. Text goes just outside the plate (z 1.89 / 14.11), centred at
     * x 8, y 1.5, at most 9.5 voxels wide and about 1.6 voxels tall, running along model x.
     */
    public static final Direction[] LABEL_SIDES = { Direction.NORTH, Direction.SOUTH };
    public static final Vec3[] LABEL_POINTS = { new Vec3(8, 1.5, 1.89), new Vec3(8, 1.5, 14.11) };

    private static final float DEG = (float) (Math.PI / 180);

    /** The blockstate's model rotation for this facing (Minecraft applies x first, then y: Ry(-y) * Rx(-x)). */
    public static Quaternionf rotation(Direction facing) {
        int x, y;
        switch (facing) {
            case DOWN -> { x = 180; y = 0; }
            case NORTH -> { x = 90; y = 0; }
            case SOUTH -> { x = 90; y = 180; }
            case EAST -> { x = 90; y = 90; }
            case WEST -> { x = 90; y = 270; }
            default -> { x = 0; y = 0; }
        }
        return new Quaternionf().rotateYXZ(-y * DEG, -x * DEG, 0);
    }

    /** The world side that a model side ends up on for a pump facing {@code facing}. */
    public static Direction toWorld(Direction modelSide, Direction facing) {
        Vector3f v = new Vector3f(modelSide.getStepX(), modelSide.getStepY(), modelSide.getStepZ());
        rotation(facing).transform(v);
        return Direction.getNearest(v.x, v.y, v.z);
    }

    /** A model point given in voxels (0..16), as a block-local position (0..1) for a pump facing {@code facing}. */
    public static Vec3 toWorld(Vec3 voxel, Direction facing) {
        Vector3f v = new Vector3f((float) voxel.x / 16f - .5f, (float) voxel.y / 16f - .5f, (float) voxel.z / 16f - .5f);
        rotation(facing).transform(v);
        return new Vec3(v.x + .5f, v.y + .5f, v.z + .5f);
    }

    private SmartPumpGeometry() {}
}
