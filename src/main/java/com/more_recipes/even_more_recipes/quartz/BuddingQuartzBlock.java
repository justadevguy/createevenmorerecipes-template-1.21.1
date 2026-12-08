package com.more_recipes.even_more_recipes.quartz;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.AmethystBlock;
import net.minecraft.world.level.block.AmethystClusterBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;

/**
 * A budding block of one {@link QuartzType}: vanilla Budding Amethyst's growth (on a random tick, 1 in 5, pick a
 * random direction; grow a small bud into air or water, and an existing bud one size up, keeping its facing and
 * waterlogged state) with the type's own bud chain. Unlike vanilla it drops itself (loot table) and can't be pushed.
 */
public class BuddingQuartzBlock extends AmethystBlock {
    public static final int GROWTH_CHANCE = 5;
    private static final Direction[] DIRECTIONS = Direction.values();

    private final QuartzType type;

    public BuddingQuartzBlock(Properties properties, QuartzType type) {
        super(properties);
        this.type = type;
    }

    public QuartzType type() {
        return type;
    }

    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (random.nextInt(GROWTH_CHANCE) != 0)
            return;
        Direction direction = DIRECTIONS[random.nextInt(DIRECTIONS.length)];
        BlockPos target = pos.relative(direction);
        BlockState targetState = level.getBlockState(target);
        BudStage next = null;
        if (canClusterGrowAtState(targetState)) {
            next = BudStage.SMALL;
        } else {
            for (BudStage stage : BudStage.values()) {
                if (stage == BudStage.CLUSTER)
                    break;
                if (targetState.is(Quartz.bud(type, stage).get())
                    && targetState.getValue(AmethystClusterBlock.FACING) == direction) {
                    next = stage.next();
                    break;
                }
            }
        }
        if (next == null)
            return;
        Block block = Quartz.bud(type, next).get();
        level.setBlockAndUpdate(target, block.defaultBlockState()
            .setValue(AmethystClusterBlock.FACING, direction)
            .setValue(AmethystClusterBlock.WATERLOGGED, targetState.getFluidState().getType() == Fluids.WATER));
    }

    /** Air, or a full block of still water. */
    public static boolean canClusterGrowAtState(BlockState state) {
        return state.isAir() || state.is(Blocks.WATER) && state.getFluidState().getAmount() == 8;
    }
}
