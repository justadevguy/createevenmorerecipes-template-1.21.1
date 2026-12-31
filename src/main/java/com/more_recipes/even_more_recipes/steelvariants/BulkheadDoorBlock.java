package com.more_recipes.even_more_recipes.steelvariants;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.more_recipes.even_more_recipes.util.HorizontalFacingBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** A plate door: every touching door facing the same way opens while any of them is powered. */
public class BulkheadDoorBlock extends HorizontalFacingBlock {

    public static final BooleanProperty OPEN = BlockStateProperties.OPEN;
    private static final int MAX_GROUP = 64;

    public BulkheadDoorBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(OPEN, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(OPEN);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        boolean alongX = state.getValue(FACING).getAxis() == Direction.Axis.Z;
        double bottom = state.getValue(OPEN) ? 14 : 0;
        return alongX ? Block.box(0, bottom, 6, 16, 16, 10) : Block.box(6, bottom, 0, 10, 16, 16);
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(OPEN) ? Shapes.empty() : getShape(state, level, pos, context);
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean moving) {
        update(state, level, pos);
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean moving) {
        if (!oldState.is(this))
            update(state, level, pos);
    }

    /** Opens or closes the whole group this door belongs to. */
    private void update(BlockState state, Level level, BlockPos start) {
        if (level.isClientSide)
            return;
        Direction facing = state.getValue(FACING);
        Direction side = facing.getClockWise();
        Direction[] around = {Direction.UP, Direction.DOWN, side, side.getOpposite()};
        List<BlockPos> group = new ArrayList<>();
        Set<BlockPos> seen = new HashSet<>();
        group.add(start);
        seen.add(start);
        boolean powered = false;
        for (int i = 0; i < group.size(); i++) {
            BlockPos pos = group.get(i);
            powered |= level.hasNeighborSignal(pos);
            for (Direction d : around) {
                BlockPos next = pos.relative(d);
                if (group.size() >= MAX_GROUP || !seen.add(next))
                    continue;
                BlockState other = level.getBlockState(next);
                if (other.is(this) && other.getValue(FACING) == facing)
                    group.add(next);
            }
        }
        boolean changed = false;
        for (BlockPos pos : group) {
            BlockState current = level.getBlockState(pos);
            if (current.is(this) && current.getValue(OPEN) != powered) {
                level.setBlock(pos, current.setValue(OPEN, powered), Block.UPDATE_CLIENTS);
                changed = true;
            }
        }
        if (changed)
            level.playSound(null, start, powered ? SoundEvents.IRON_DOOR_OPEN : SoundEvents.IRON_DOOR_CLOSE, SoundSource.BLOCKS, 1f, 0.7f);
    }
}
