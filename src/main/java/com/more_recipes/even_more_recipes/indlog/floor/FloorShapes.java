package com.more_recipes.even_more_recipes.indlog.floor;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.Function;

import net.minecraft.core.Direction;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Turns a shape drawn for a block FACING north to the four horizontal directions. */
public final class FloorShapes {

    /** The shape turned clockwise from north to {@code dir}. */
    public static VoxelShape rotate(VoxelShape north, Direction dir) {
        VoxelShape[] buffer = {north, Shapes.empty()};
        int turns = (dir.get2DDataValue() - Direction.NORTH.get2DDataValue() + 4) % 4;
        for (int i = 0; i < turns; i++) {
            buffer[1] = Shapes.empty();
            buffer[0].forAllBoxes((x1, y1, z1, x2, y2, z2) ->
                buffer[1] = Shapes.or(buffer[1], Shapes.box(1 - z2, y1, x1, 1 - z1, y2, x2)));
            buffer[0] = buffer[1];
        }
        return buffer[0];
    }

    /** One shape per horizontal direction. */
    public static Map<Direction, VoxelShape> horizontal(VoxelShape north) {
        Map<Direction, VoxelShape> map = new EnumMap<>(Direction.class);
        for (Direction dir : Direction.Plane.HORIZONTAL)
            map.put(dir, rotate(north, dir));
        return map;
    }

    /** Like {@link #horizontal(VoxelShape)} for a shape built per direction. */
    public static Map<Direction, VoxelShape> horizontal(Function<Direction, VoxelShape> shape) {
        Map<Direction, VoxelShape> map = new EnumMap<>(Direction.class);
        for (Direction dir : Direction.Plane.HORIZONTAL)
            map.put(dir, shape.apply(dir));
        return map;
    }

    private FloorShapes() {}
}
