package com.more_recipes.even_more_recipes.workshop.coke_oven;

import java.util.function.BiConsumer;

import org.jetbrains.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Geometry and validation of the Coke Oven multiblock: a cube of {@link #size} blocks (3, or 5 for the Compressed
 * oven) with a hollow air centre. The controller sits in the middle of the front face (the face its door is on) and
 * the cube extends behind it. Every other block of the shell is a Coke Oven Bricks or a Coke Oven Valve of the same
 * tier; the interior (the inner {@code size - 2} cube) must be air.
 */
public final class CokeOvenStructure {

    public enum Role { CONTROLLER, SHELL, INTERIOR }

    /** What a check found. {@code unloaded}: part of the cube is in an unloaded chunk (nothing can be said). */
    public record Report(boolean unloaded, int wrongShell, int blockedInterior, @Nullable BlockPos firstBad) {
        public boolean formed() {
            return !unloaded && wrongShell == 0 && blockedInterior == 0;
        }
    }

    private CokeOvenStructure() {}

    public static int size(boolean compressed) {
        return compressed ? 5 : 3;
    }

    /** How far a valve can be from its controller in any axis. */
    public static int reach(boolean compressed) {
        return size(compressed) - 1;
    }

    /** Calls {@code action} for every position of the cube with its role. */
    public static void forEach(BlockPos controller, Direction front, boolean compressed, BiConsumer<BlockPos, Role> action) {
        int size = size(compressed);
        int half = size / 2;
        Direction back = front.getOpposite();
        Direction side = front.getClockWise();
        for (int d = 0; d < size; d++)
            for (int u = -half; u <= half; u++)
                for (int v = -half; v <= half; v++) {
                    BlockPos pos = controller.relative(back, d).relative(side, u).above(v);
                    boolean shell = d == 0 || d == size - 1 || Math.abs(u) == half || Math.abs(v) == half;
                    Role role = d == 0 && u == 0 && v == 0 ? Role.CONTROLLER : shell ? Role.SHELL : Role.INTERIOR;
                    action.accept(pos, role);
                }
    }

    /** The role {@code pos} has in the cube of a controller, or null if it is outside. */
    public static @Nullable Role roleOf(BlockPos controller, Direction front, boolean compressed, BlockPos pos) {
        int size = size(compressed);
        int half = size / 2;
        BlockPos delta = pos.subtract(controller);
        Direction back = front.getOpposite();
        Direction side = front.getClockWise();
        int d = delta.getX() * back.getStepX() + delta.getZ() * back.getStepZ();
        int u = delta.getX() * side.getStepX() + delta.getZ() * side.getStepZ();
        int v = delta.getY();
        if (d < 0 || d >= size || Math.abs(u) > half || Math.abs(v) > half)
            return null;
        if (d == 0 && u == 0 && v == 0)
            return Role.CONTROLLER;
        boolean shell = d == 0 || d == size - 1 || Math.abs(u) == half || Math.abs(v) == half;
        return shell ? Role.SHELL : Role.INTERIOR;
    }

    /** Checks the cube around a controller. Reads block states only, in loaded chunks only. */
    public static Report check(Level level, BlockPos controller, Direction front, boolean compressed) {
        Block bricks = CokeOvens.bricks(compressed).get();
        Block valve = CokeOvens.valve(compressed).block().get();
        int[] wrong = new int[2];
        BlockPos[] first = new BlockPos[1];
        boolean[] unloaded = new boolean[1];
        forEach(controller, front, compressed, (pos, role) -> {
            if (role == Role.CONTROLLER || unloaded[0])
                return;
            if (!level.isLoaded(pos)) {
                unloaded[0] = true;
                return;
            }
            BlockState state = level.getBlockState(pos);
            boolean bad;
            if (role == Role.SHELL)
                bad = !state.is(bricks) && !state.is(valve);
            else
                bad = !state.isAir();
            if (bad) {
                wrong[role == Role.SHELL ? 0 : 1]++;
                if (first[0] == null)
                    first[0] = pos.immutable();
            }
        });
        return new Report(unloaded[0], wrong[0], wrong[1], first[0]);
    }

    /**
     * Tells every formed or unformed controller of this tier within reach of {@code pos} to check its structure on its
     * next tick (a shell block was placed or removed), so the oven forms the moment its last brick goes in.
     */
    public static void pingControllers(Level level, BlockPos pos, boolean compressed) {
        if (level.isClientSide)
            return;
        Block controllerBlock = CokeOvens.controller(compressed).block().get();
        int reach = reach(compressed);
        for (BlockPos p : BlockPos.betweenClosed(pos.offset(-reach, -reach, -reach), pos.offset(reach, reach, reach))) {
            if (!level.isLoaded(p) || !level.getBlockState(p).is(controllerBlock))
                continue;
            if (level.getBlockEntity(p) instanceof CokeOvenBlockEntity oven)
                oven.requestCheck();
        }
    }
}
