package com.more_recipes.even_more_recipes.trades.bronze;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.simibubi.create.content.kinetics.base.HorizontalKineticBlock;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Looks at the single block in front once every {@link #CHECK_INTERVAL} ticks while the saw turns fast enough. Only when that block
 * is a log does it search (one breadth-first pass, at most {@link #MAX_LOGS} logs) and only a natural tree (a log touching leaves
 * that are not player-placed) is felled, all at once, then it rests {@link #FELL_COOLDOWN} ticks. No area scans while idle. The
 * constants are quoted in lang, the JEI page and the guide.
 */
public class TreeFellerBlockEntity extends KineticBlockEntity {

    public static final int CHECK_INTERVAL = 40;
    public static final int FELL_COOLDOWN = 100;
    public static final int MAX_LOGS = 96;
    public static final float MIN_SPEED = 8.0F;

    private int timer;

    public TreeFellerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide || --timer > 0)
            return;
        timer = CHECK_INTERVAL;
        if (Math.abs(getSpeed()) < MIN_SPEED || isOverStressed())
            return;
        Direction facing = getBlockState().getValue(HorizontalKineticBlock.HORIZONTAL_FACING);
        BlockPos start = worldPosition.relative(facing);
        if (!level.getBlockState(start).is(BlockTags.LOGS))
            return;
        List<BlockPos> logs = naturalTree(start);
        if (logs == null)
            return;
        for (BlockPos pos : logs)
            level.destroyBlock(pos, true);
        timer = FELL_COOLDOWN;
    }

    /** The logs connected to {@code start} (26-neighbourhood), or null if there are too many or no natural leaves touch them. */
    private List<BlockPos> naturalTree(BlockPos start) {
        Set<BlockPos> seen = new HashSet<>();
        ArrayDeque<BlockPos> open = new ArrayDeque<>();
        List<BlockPos> logs = new ArrayList<>();
        seen.add(start);
        open.add(start);
        boolean leaves = false;
        while (!open.isEmpty()) {
            BlockPos pos = open.poll();
            if (logs.size() >= MAX_LOGS)
                return null;
            logs.add(pos);
            for (Direction d : Direction.values()) {
                BlockState near = level.getBlockState(pos.relative(d));
                if (near.is(BlockTags.LEAVES) && !(near.hasProperty(LeavesBlock.PERSISTENT) && near.getValue(LeavesBlock.PERSISTENT)))
                    leaves = true;
            }
            for (int dx = -1; dx <= 1; dx++)
                for (int dy = -1; dy <= 1; dy++)
                    for (int dz = -1; dz <= 1; dz++) {
                        BlockPos next = pos.offset(dx, dy, dz);
                        if (!seen.contains(next) && level.getBlockState(next).is(BlockTags.LOGS)) {
                            seen.add(next);
                            open.add(next);
                        }
                    }
        }
        return leaves ? logs : null;
    }
}
