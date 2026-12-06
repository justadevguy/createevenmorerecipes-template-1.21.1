package com.more_recipes.even_more_recipes.foundry.blast_furnace;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.BiConsumer;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Geometry and validation of the Blast Furnace multiblock. Normal: 3 wide x 3 deep x 4 tall, a hollow 1x1x2 centre;
 * Compressed: 5 x 5 x 6, a hollow 3x3x4 centre. The controller is in the middle of the front face at the second layer
 * (layer 1; the layer below it, layer 0, is the base) and the furnace extends behind it.
 * <p>
 * The shell is made of blocks in the tag {@code blast_furnace_shell} (Compressed: {@code compressed_blast_furnace_shell}).
 * A shell position that is not on an edge or corner (it touches exactly one face of the box) may instead be a Tuyere
 * or a Tap. The interior must be air. Blocks of the tag {@code furnace_insulation} touching the outside of the shell
 * cut fuel use (counted here, once per check).
 */
public final class BlastFurnaceStructure {

    public static final TagKey<Block> SHELL = blockTag("blast_furnace_shell");
    public static final TagKey<Block> COMPRESSED_SHELL = blockTag("compressed_blast_furnace_shell");
    public static final TagKey<Block> INSULATION = blockTag("furnace_insulation");

    /** FACE: a shell position that may be a Tuyere or Tap. EDGE: an edge or corner of the box (shell blocks only). */
    public enum Role { CONTROLLER, FACE, EDGE, INTERIOR }

    /** What a check found. {@code unloaded}: part of the box is in an unloaded chunk (nothing can be said). */
    public record Report(boolean unloaded, int wrongShell, int blockedInterior, @Nullable BlockPos firstBad,
                         List<BlockPos> tuyeres, int taps, int insulation) {
        public boolean formed() {
            return !unloaded && wrongShell == 0 && blockedInterior == 0;
        }
    }

    private BlastFurnaceStructure() {}

    private static TagKey<Block> blockTag(String path) {
        return TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, path));
    }

    public static TagKey<Block> shellTag(boolean compressed) {
        return compressed ? COMPRESSED_SHELL : SHELL;
    }

    /** Width and depth of the box. */
    public static int size(boolean compressed) {
        return compressed ? 5 : 3;
    }

    /** Height of the box. */
    public static int height(boolean compressed) {
        return compressed ? 6 : 4;
    }

    /** How far a part can be from its controller in any axis. */
    public static int reach(boolean compressed) {
        return height(compressed) - 1;
    }

    /** Layers of the box above the controller's layer (the controller is in layer 1, so the top layer is {@code height - 2} above it). */
    public static int topOffset(boolean compressed) {
        return height(compressed) - 2;
    }

    /** Calls {@code action} for every position of the box with its role. */
    public static void forEach(BlockPos controller, Direction front, boolean compressed, BiConsumer<BlockPos, Role> action) {
        int size = size(compressed);
        int half = size / 2;
        int top = topOffset(compressed);
        Direction back = front.getOpposite();
        Direction side = front.getClockWise();
        for (int d = 0; d < size; d++)
            for (int u = -half; u <= half; u++)
                for (int v = -1; v <= top; v++)
                    action.accept(controller.relative(back, d).relative(side, u).above(v), role(d, u, v, size, top));
    }

    private static Role role(int d, int u, int v, int size, int top) {
        if (d == 0 && u == 0 && v == 0)
            return Role.CONTROLLER;
        int half = size / 2;
        int extremes = (d == 0 || d == size - 1 ? 1 : 0) + (Math.abs(u) == half ? 1 : 0) + (v == -1 || v == top ? 1 : 0);
        return extremes == 0 ? Role.INTERIOR : extremes == 1 ? Role.FACE : Role.EDGE;
    }

    /** The role {@code pos} has in the box of a controller, or null if it is outside. */
    public static @Nullable Role roleOf(BlockPos controller, Direction front, boolean compressed, BlockPos pos) {
        int size = size(compressed);
        int half = size / 2;
        int top = topOffset(compressed);
        BlockPos delta = pos.subtract(controller);
        Direction back = front.getOpposite();
        Direction side = front.getClockWise();
        int d = delta.getX() * back.getStepX() + delta.getZ() * back.getStepZ();
        int u = delta.getX() * side.getStepX() + delta.getZ() * side.getStepZ();
        int v = delta.getY();
        if (d < 0 || d >= size || Math.abs(u) > half || v < -1 || v > top)
            return null;
        return role(d, u, v, size, top);
    }

    /** Checks the box around a controller. Reads block states only, in loaded chunks only. */
    public static Report check(Level level, BlockPos controller, Direction front, boolean compressed) {
        TagKey<Block> shell = shellTag(compressed);
        int[] wrong = new int[2];
        BlockPos[] first = new BlockPos[1];
        boolean[] unloaded = new boolean[1];
        List<BlockPos> tuyeres = new ArrayList<>();
        List<BlockPos> shellPositions = new ArrayList<>();
        int[] taps = new int[1];
        forEach(controller, front, compressed, (pos, role) -> {
            if (role == Role.CONTROLLER || unloaded[0])
                return;
            if (!level.isLoaded(pos)) {
                unloaded[0] = true;
                return;
            }
            BlockState state = level.getBlockState(pos);
            boolean bad;
            if (role == Role.INTERIOR) {
                bad = !state.isAir();
            } else {
                shellPositions.add(pos.immutable());
                bad = !state.is(shell);
                if (role == Role.FACE && bad) {
                    if (state.is(BlastFurnaces.TUYERE.block().get())) {
                        tuyeres.add(pos.immutable());
                        bad = false;
                    } else if (state.is(BlastFurnaces.TAP.block().get())) {
                        taps[0]++;
                        bad = false;
                    }
                }
            }
            if (bad) {
                wrong[role == Role.INTERIOR ? 1 : 0]++;
                if (first[0] == null)
                    first[0] = pos.immutable();
            }
        });
        int insulation = 0;
        if (!unloaded[0] && wrong[0] == 0 && wrong[1] == 0)
            insulation = countInsulation(level, controller, front, compressed, shellPositions);
        return new Report(unloaded[0], wrong[0], wrong[1], first[0], tuyeres, taps[0], insulation);
    }

    /** How many different insulation blocks touch the outside of the shell. */
    private static int countInsulation(Level level, BlockPos controller, Direction front, boolean compressed, List<BlockPos> shell) {
        Set<BlockPos> found = new HashSet<>();
        for (BlockPos pos : shell)
            for (Direction direction : Direction.values()) {
                BlockPos outside = pos.relative(direction);
                if (roleOf(controller, front, compressed, outside) != null || found.contains(outside) || !level.isLoaded(outside))
                    continue;
                if (level.getBlockState(outside).is(INSULATION))
                    found.add(outside.immutable());
            }
        return found.size();
    }

    /**
     * Tells every controller within reach of {@code pos} to check its structure on its next tick (a Tuyere or Tap was
     * placed or removed), so the furnace forms the moment its last part goes in.
     */
    public static void pingControllers(Level level, BlockPos pos) {
        if (level.isClientSide)
            return;
        int reach = reach(true);
        for (BlockPos p : BlockPos.betweenClosed(pos.offset(-reach, -reach, -reach), pos.offset(reach, reach, reach))) {
            if (!level.isLoaded(p) || !(level.getBlockState(p).getBlock() instanceof BlastFurnaceControllerBlock))
                continue;
            if (level.getBlockEntity(p) instanceof BlastFurnaceBlockEntity furnace)
                furnace.requestCheck();
        }
    }
}
