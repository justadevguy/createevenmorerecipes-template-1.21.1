package com.more_recipes.even_more_recipes.parallel;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A 3-wide row machine (Parallel Press, Mixer, Deployer): the master block in the middle and a {@link ParallelPartBlock}
 * on each side along {@link #rowAxis}. Lanes are numbered -1, 0 (the master) and +1.
 * <p>
 * Create links machines to what they work on by fixed offsets (a belt or depot looks for a {@code BeltProcessingBehaviour}
 * two blocks up, a basin for its operator two blocks up), so the side parts stand in for the master at the outer lanes.
 */
public interface ParallelRow {

    int[] LANES = {-1, 0, 1};

    Direction.Axis rowAxis(BlockState state);

    ParallelTier tier();

    /** The tier of a placed master (Parallel if the state isn't a row machine). */
    static ParallelTier tier(BlockState state) {
        return state.getBlock() instanceof ParallelRow row ? row.tier() : ParallelTier.PARALLEL;
    }

    static BlockPos lane(BlockPos master, Direction.Axis axis, int lane) {
        return master.relative(axis, lane);
    }

    /** The row axis of a placed master, or null if the state isn't a row machine. */
    static Direction.Axis axisOf(BlockState state) {
        return state.getBlock() instanceof ParallelRow row ? row.rowAxis(state) : null;
    }

    /**
     * Which lane (index into {@link #LANES}) the belt, depot or basin at {@code below} (two blocks under a lane)
     * belongs to, or -1 if it is under none of the master's lanes.
     */
    static int laneIndexBelow(BlockState masterState, BlockPos master, BlockPos below) {
        Direction.Axis axis = axisOf(masterState);
        if (axis == null)
            return -1;
        for (int i = 0; i < LANES.length; i++)
            if (lane(master, axis, LANES[i]).below(2).equals(below))
                return i;
        return -1;
    }

    static boolean canPlaceParts(LevelReader level, BlockPos master, Direction.Axis axis) {
        for (int side : new int[] {-1, 1})
            if (!level.getBlockState(master.relative(axis, side)).canBeReplaced())
                return false;
        return true;
    }

    static void placeParts(Level level, BlockPos master, Direction.Axis axis) {
        for (int side : new int[] {-1, 1})
            level.setBlock(master.relative(axis, side), ParallelMachines.PART.get().defaultBlockState()
                .setValue(ParallelPartBlock.AXIS, axis)
                .setValue(ParallelPartBlock.POSITIVE, side > 0), 3);
    }

    static void removeParts(Level level, BlockPos master, Direction.Axis axis) {
        for (int side : new int[] {-1, 1}) {
            BlockPos pos = master.relative(axis, side);
            BlockState state = level.getBlockState(pos);
            if (state.is(ParallelMachines.PART.get()) && ParallelPartBlock.masterPos(state, pos).equals(master))
                level.removeBlock(pos, false);
        }
    }
}
