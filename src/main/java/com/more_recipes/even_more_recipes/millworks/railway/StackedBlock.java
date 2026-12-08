package com.more_recipes.even_more_recipes.millworks.railway;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A horizontal-facing block that is several blocks tall (the Semaphore Signal and the Water Crane). Part 0 is the bottom and
 * owns the block entity and the loot; the other parts are placed on top of it, vanish when a neighbour part goes, and take
 * the whole stack down when a player breaks them.
 */
public abstract class StackedBlock extends HorizontalDirectionalBlock {

    protected StackedBlock(Properties properties) {
        super(properties);
    }

    protected abstract int parts();

    protected abstract int partOf(BlockState state);

    protected abstract BlockState withPart(BlockState state, int part);

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        if (pos.getY() + parts() > level.getMaxBuildHeight())
            return null;
        for (int i = 1; i < parts(); i++)
            if (!level.getBlockState(pos.above(i)).canBeReplaced(context))
                return null;
        return withPart(defaultBlockState(), 0).setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        for (int i = 1; i < parts(); i++)
            level.setBlock(pos.above(i), withPart(state, i), Block.UPDATE_ALL);
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighbor, LevelAccessor level,
                                     BlockPos pos, BlockPos neighborPos) {
        int part = partOf(state);
        boolean up = direction == Direction.UP && part < parts() - 1;
        boolean down = direction == Direction.DOWN && part > 0;
        if ((up || down) && !(neighbor.is(this) && partOf(neighbor) == part + (up ? 1 : -1)))
            return Blocks.AIR.defaultBlockState();
        return super.updateShape(state, direction, neighbor, level, pos, neighborPos);
    }

    /** Breaking any part clears the rest: the bottom drops the item (survival), nothing drops in creative. */
    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (!level.isClientSide) {
            int part = partOf(state);
            BlockPos base = pos.below(part);
            for (int i = 0; i < parts(); i++) {
                BlockPos other = base.above(i);
                if (i == part || !level.getBlockState(other).is(this))
                    continue;
                if (i == 0 && !player.isCreative())
                    level.destroyBlock(other, true, player);
                else
                    level.setBlock(other, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_SUPPRESS_DROPS | Block.UPDATE_KNOWN_SHAPE);
            }
        }
        return super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }
}
