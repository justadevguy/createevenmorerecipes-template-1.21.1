package com.more_recipes.even_more_recipes.millworks.conveyance;

import java.util.HashMap;
import java.util.Map;

import com.simibubi.create.content.logistics.chute.ChuteBlock;
import com.simibubi.create.content.logistics.chute.ChuteBlockEntity;
import com.simibubi.create.content.logistics.funnel.FunnelBlock;

import net.createmod.catnip.data.Iterate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A Steel Chute: Create's chute (same shapes, window, encasing, diagonal pieces and fan power) with its own block entity
 * ({@link SteelChuteBlockEntity}), which is 4x as fast. It links up only with other Steel Chutes: the shape logic below
 * is Create's {@code updateChuteState} with the {@code ChuteBlock} tests narrowed to this class, and a Steel Chute can only
 * stand under a Steel Chute.
 */
public class SteelChuteBlock extends ChuteBlock {

    public SteelChuteBlock(Properties properties) {
        super(properties);
    }

    public static boolean isSteelChute(BlockState state) {
        return state.getBlock() instanceof SteelChuteBlock;
    }

    @Override
    public boolean canSurvive(BlockState state, LevelReader world, BlockPos pos) {
        BlockState above = world.getBlockState(pos.above());
        return !isChute(above) || (isSteelChute(above) && getChuteFacing(above) == Direction.DOWN);
    }

    @Override
    public BlockState updateChuteState(BlockState state, BlockState above, BlockGetter world, BlockPos pos) {
        if (!isSteelChute(state))
            return state;

        Map<Direction, Boolean> connections = new HashMap<>();
        int amtConnections = 0;
        Direction facing = state.getValue(FACING);
        boolean vertical = facing == Direction.DOWN;

        if (!vertical) {
            BlockState target = world.getBlockState(pos.below().relative(facing.getOpposite()));
            if (!isSteelChute(target))
                return state.setValue(FACING, Direction.DOWN).setValue(SHAPE, Shape.NORMAL);
        }

        for (Direction direction : Iterate.horizontalDirections) {
            BlockState diagonalInputChute = world.getBlockState(pos.above().relative(direction));
            boolean value = isSteelChute(diagonalInputChute) && diagonalInputChute.getValue(FACING) == direction;
            connections.put(direction, value);
            if (value)
                amtConnections++;
        }

        boolean noConnections = amtConnections == 0;
        if (vertical)
            return state.setValue(SHAPE,
                noConnections ? state.getValue(SHAPE) == Shape.INTERSECTION ? Shape.NORMAL : state.getValue(SHAPE)
                    : Shape.INTERSECTION);
        if (noConnections)
            return state.setValue(SHAPE, Shape.INTERSECTION);
        if (connections.get(Direction.NORTH) && connections.get(Direction.SOUTH))
            return state.setValue(SHAPE, Shape.INTERSECTION);
        if (connections.get(Direction.EAST) && connections.get(Direction.WEST))
            return state.setValue(SHAPE, Shape.INTERSECTION);
        if (amtConnections == 1 && connections.get(facing) && !(getChuteFacing(above) == Direction.DOWN)
            && !(above.getBlock() instanceof FunnelBlock && FunnelBlock.getFunnelFacing(above) == Direction.DOWN))
            return state.setValue(SHAPE, state.getValue(SHAPE) == Shape.ENCASED ? Shape.ENCASED : Shape.NORMAL);
        return state.setValue(SHAPE, Shape.INTERSECTION);
    }

    @Override
    public Class<ChuteBlockEntity> getBlockEntityClass() {
        return ChuteBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends ChuteBlockEntity> getBlockEntityType() {
        return Conveyance.STEEL_CHUTE_BE.get();
    }
}
