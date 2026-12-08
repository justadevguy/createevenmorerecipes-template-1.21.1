package com.more_recipes.even_more_recipes.millworks.instruments;

import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.block.IBE;

import net.createmod.catnip.math.VoxelShaper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import com.mojang.serialization.MapCodec;

/**
 * A dial that hangs on a wall (Tower Clock, Barometer). FACING is the way the dial looks; the back sits on the wall behind it
 * and the block pops off like a torch when that wall goes. The model faces NORTH (back at z 16 minus the thickness).
 */
public abstract class WallDialBlock<BE extends SmartBlockEntity> extends HorizontalDirectionalBlock implements IBE<BE> {

    private final VoxelShaper shape;

    protected WallDialBlock(Properties properties, double thickness) {
        super(properties);
        shape = VoxelShaper.forHorizontal(Block.box(0, 0, 16 - thickness, 16, 16, 16), Direction.NORTH);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected abstract MapCodec<? extends HorizontalDirectionalBlock> codec();

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction clicked = context.getClickedFace();
        BlockState state = defaultBlockState();
        if (clicked.getAxis().isHorizontal()) {
            state = state.setValue(FACING, clicked);
            if (state.canSurvive(context.getLevel(), context.getClickedPos()))
                return state;
        }
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            BlockState candidate = defaultBlockState().setValue(FACING, direction);
            if (candidate.canSurvive(context.getLevel(), context.getClickedPos()))
                return candidate;
        }
        return null;
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        Direction facing = state.getValue(FACING);
        BlockPos behind = pos.relative(facing.getOpposite());
        return level.getBlockState(behind).isFaceSturdy(level, behind, facing);
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor level,
                                     BlockPos pos, BlockPos neighborPos) {
        if (direction == state.getValue(FACING).getOpposite() && !canSurvive(state, level, pos))
            return Blocks.AIR.defaultBlockState();
        return super.updateShape(state, direction, neighborState, level, pos, neighborPos);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return shape.get(state.getValue(FACING));
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }
}
