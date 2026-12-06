package com.more_recipes.even_more_recipes.frontier.catwalk;

import net.minecraft.core.Direction;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Pixel-box shape helpers of the Catwalks (FR17): boxes are written for the NORTH side and turned clockwise. */
final class CatwalkShapes {

    /** Collision height of a railing, in pixels (1.5 blocks, like a fence). */
    static final double RAIL_COLLISION = 24;

    private CatwalkShapes() {}

    /** Clockwise turns (viewed from above) that take NORTH to the given horizontal direction. */
    static int turns(Direction d) {
        return switch (d) {
            case EAST -> 1;
            case SOUTH -> 2;
            case WEST -> 3;
            default -> 0;
        };
    }

    /** A pixel box (x1, y1, z1, x2, y2, z2) turned clockwise `turns` times around the block centre. */
    static VoxelShape box(int turns, double x1, double y1, double z1, double x2, double y2, double z2) {
        for (int i = 0; i < turns; i++) {
            // (x, z) -> (16 - z, x): north goes to east
            double nx1 = 16 - z2, nx2 = 16 - z1, nz1 = x1, nz2 = x2;
            x1 = nx1;
            x2 = nx2;
            z1 = nz1;
            z2 = nz2;
        }
        return Shapes.box(x1 / 16, y1 / 16, z1 / 16, x2 / 16, y2 / 16, z2 / 16);
    }

    /** The railing slab on one block edge, with its top at `top` pixels. */
    static VoxelShape rail(Direction side, double bottom, double top) {
        return box(turns(side), 0, bottom, 0, 16, top, 2);
    }

    /** Stair-shaped step i (0 = low end) of a stair rising towards NORTH: z range [12 - 4i, 16 - 4i]. */
    static VoxelShape stairs(Direction facing, boolean collision) {
        int t = turns(facing);
        VoxelShape out = Shapes.empty();
        for (int i = 0; i < 4; i++) {
            double z0 = 12 - 4 * i, z1 = 16 - 4 * i, top = 4 * i + 4;
            out = Shapes.or(out, box(t, 0, 0, z0, 16, top, z1));
            double railTop = collision ? top + RAIL_COLLISION : top + 10;
            out = Shapes.or(out, box(t, 0, top, z0, 2, railTop, z1), box(t, 14, top, z0, 16, railTop, z1));
        }
        return out.optimize();
    }
}
