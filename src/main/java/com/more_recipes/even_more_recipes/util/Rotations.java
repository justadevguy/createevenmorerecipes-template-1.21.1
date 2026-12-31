package com.more_recipes.even_more_recipes.util;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.Property;

/**
 * What a block's {@code rotate} and {@code mirror} overrides need, so that it still faces the right way in a turned
 * schematic, structure or contraption. Vanilla's {@code DirectionalBlock} and plain {@code Block} do nothing by default;
 * the smoke test {@code everyFacingBlockRotates} fails for a block that forgot them.
 */
public final class Rotations {
    private Rotations() {}

    public static BlockState facing(BlockState state, Property<Direction> facing, Rotation rotation) {
        return state.setValue(facing, rotation.rotate(state.getValue(facing)));
    }

    public static BlockState facing(BlockState state, Property<Direction> facing, Mirror mirror) {
        return state.setValue(facing, mirror.mirror(state.getValue(facing)));
    }

    /** An axis has no sides, so a mirror never changes it. */
    public static BlockState axis(BlockState state, Property<Direction.Axis> axis, Rotation rotation) {
        return state.setValue(axis, rotation.rotate(side(state.getValue(axis), true)).getAxis());
    }

    /** The side lane of a multi-lane machine: its row axis and the side of the row it is on turn together. */
    public static BlockState lane(BlockState state, Property<Direction.Axis> row, BooleanProperty positive, Rotation rotation) {
        Direction turned = rotation.rotate(side(state.getValue(row), state.getValue(positive)));
        return state.setValue(row, turned.getAxis()).setValue(positive, isPositive(turned));
    }

    public static BlockState lane(BlockState state, Direction.Axis row, BooleanProperty positive, Mirror mirror) {
        return state.setValue(positive, isPositive(mirror.mirror(side(row, state.getValue(positive)))));
    }

    /** Pipe-like arms: {@code connections} holds one property per side, indexed by {@link Direction#get3DDataValue()}. */
    public static BlockState connections(BlockState state, BooleanProperty[] connections, java.util.function.UnaryOperator<Direction> turn) {
        BlockState turned = state;
        for (Direction side : Direction.values()) {
            BooleanProperty from = connections[side.get3DDataValue()];
            BooleanProperty to = connections[turn.apply(side).get3DDataValue()];
            if (state.hasProperty(from) && state.hasProperty(to)) {
                turned = turned.setValue(to, state.getValue(from));
            }
        }
        return turned;
    }

    public static Direction side(Direction.Axis axis, boolean positive) {
        return Direction.fromAxisAndDirection(axis, positive ? Direction.AxisDirection.POSITIVE : Direction.AxisDirection.NEGATIVE);
    }

    public static boolean isPositive(Direction direction) {
        return direction.getAxisDirection() == Direction.AxisDirection.POSITIVE;
    }
}
