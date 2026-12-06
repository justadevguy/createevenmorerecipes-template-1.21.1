package com.more_recipes.even_more_recipes.infrastructure.decor.classic;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Builds the four horizontal rotations of a shape written for a block facing north (boxes in 0..16 pixels). */
final class DecorShapes {

    private DecorShapes() {}

    /** Boxes as {x1, y1, z1, x2, y2, z2}. The result is indexed by {@link Direction#get2DDataValue()}. */
    static VoxelShape[] horizontal(double[]... boxes) {
        VoxelShape[] shapes = new VoxelShape[4];
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            int steps = (dir.get2DDataValue() + 2) % 4;
            VoxelShape shape = Shapes.empty();
            for (double[] b : boxes) {
                double x1 = b[0], z1 = b[2], x2 = b[3], z2 = b[5];
                for (int i = 0; i < steps; i++) {
                    // one clockwise quarter turn about the block centre: (x, z) -> (16 - z, x)
                    double nx1 = 16 - z2, nx2 = 16 - z1, nz1 = x1, nz2 = x2;
                    x1 = nx1; x2 = nx2; z1 = nz1; z2 = nz2;
                }
                shape = Shapes.or(shape, Block.box(x1, b[1], z1, x2, b[4], z2));
            }
            shapes[dir.get2DDataValue()] = shape;
        }
        return shapes;
    }
}
