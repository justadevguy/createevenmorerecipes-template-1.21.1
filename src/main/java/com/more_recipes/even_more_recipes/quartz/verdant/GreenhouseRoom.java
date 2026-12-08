package com.more_recipes.even_more_recipes.quartz.verdant;

import com.more_recipes.even_more_recipes.frontier.sprinkler.IrrigationSprinklerBlockEntity;

import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DirtPathBlock;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.Tags;

/**
 * The Greenhouse Controller's room check: a bounded flood fill from the cell in front of the controller. The room is
 * every connected cell that is not a wall; it must fit in {@value #MAX_WIDTH} x {@value #MAX_WIDTH} x
 * {@value #MAX_HEIGHT}, be closed on every side by walls (full blocks, glass blocks, farmland and dirt paths), and
 * every wall directly above a room cell must be a {@code #c:glass_blocks} block (the roof). The fill never leaves
 * the bounding box (it stops the moment a bound is passed), so it reads at most 486 cells and their neighbours.
 * Plants found inside ({@link IrrigationSprinklerBlockEntity#isGrowable}) are returned as packed positions.
 * <p>
 * The scan is pure world reading (no controller state), so it works in any frame of a Sable sub-level.
 */
public final class GreenhouseRoom {
    public static final int MAX_WIDTH = 9;
    public static final int MAX_HEIGHT = 6;

    public enum Status {
        VALID("valid"),
        /** The cell in front of the controller is a wall. */
        FRONT_BLOCKED("front_blocked"),
        /** The fill passed the 9 x 9 x 6 bounds: a hole, or a room that is too big. */
        OPEN("open"),
        /** A wall above the room is not a glass block. */
        ROOF("roof"),
        /** Part of the room is in an unloaded chunk. */
        UNLOADED("unloaded");

        public final String key;

        Status(String key) {
            this.key = key;
        }
    }

    /** The outcome: the status, the packed positions of the plants and the number of room cells. */
    public record Result(Status status, LongArrayList plants, int cells) {
        static Result of(Status status) {
            return new Result(status, new LongArrayList(), 0);
        }
    }

    private GreenhouseRoom() {}

    /** Whether a block closes the room (a full block, glass, farmland, a dirt path) or is the controller itself. */
    static boolean isWall(BlockGetter level, BlockPos pos, BlockPos controller) {
        if (pos.equals(controller))
            return true;
        BlockState state = level.getBlockState(pos);
        if (state.isAir())
            return false;
        return state.is(Tags.Blocks.GLASS_BLOCKS) || state.getBlock() instanceof FarmBlock
            || state.getBlock() instanceof DirtPathBlock || state.isCollisionShapeFullBlock(level, pos);
    }

    public static Result scan(Level level, BlockPos controller, Direction facing) {
        BlockPos start = controller.relative(facing);
        if (!level.isLoaded(start))
            return Result.of(Status.UNLOADED);
        if (isWall(level, start, controller))
            return Result.of(Status.FRONT_BLOCKED);

        LongOpenHashSet seen = new LongOpenHashSet();
        LongArrayList queue = new LongArrayList();
        LongArrayList plants = new LongArrayList();
        seen.add(start.asLong());
        queue.add(start.asLong());
        int minX = start.getX(), maxX = minX, minY = start.getY(), maxY = minY, minZ = start.getZ(), maxZ = minZ;
        boolean roofBad = false;
        BlockPos.MutableBlockPos cell = new BlockPos.MutableBlockPos();
        BlockPos.MutableBlockPos next = new BlockPos.MutableBlockPos();

        for (int head = 0; head < queue.size(); head++) {
            cell.set(queue.getLong(head));
            if (IrrigationSprinklerBlockEntity.isGrowable(level.getBlockState(cell)))
                plants.add(cell.asLong());
            for (Direction dir : Direction.values()) {
                next.setWithOffset(cell, dir);
                long key = next.asLong();
                if (seen.contains(key))
                    continue;
                if (!level.isLoaded(next))
                    return Result.of(Status.UNLOADED);
                if (isWall(level, next, controller)) {
                    if (dir == Direction.UP && !level.getBlockState(next).is(Tags.Blocks.GLASS_BLOCKS)
                        && !next.equals(controller))
                        roofBad = true;
                    continue;
                }
                seen.add(key);
                minX = Math.min(minX, next.getX());
                maxX = Math.max(maxX, next.getX());
                minY = Math.min(minY, next.getY());
                maxY = Math.max(maxY, next.getY());
                minZ = Math.min(minZ, next.getZ());
                maxZ = Math.max(maxZ, next.getZ());
                if (maxX - minX + 1 > MAX_WIDTH || maxZ - minZ + 1 > MAX_WIDTH || maxY - minY + 1 > MAX_HEIGHT)
                    return Result.of(Status.OPEN);
                queue.add(key);
            }
        }
        if (roofBad)
            return Result.of(Status.ROOF);
        return new Result(Status.VALID, plants, queue.size());
    }
}
