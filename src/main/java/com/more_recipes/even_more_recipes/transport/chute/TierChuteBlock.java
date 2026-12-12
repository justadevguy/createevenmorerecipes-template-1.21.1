package com.more_recipes.even_more_recipes.transport.chute;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

import com.more_recipes.even_more_recipes.transport.TransportTier;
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
 * A metal chute: Create's chute (same shapes, window, encasing, diagonal pieces and fan power) with its own block entity per tier
 * ({@link TierChuteBlockEntity}). It joins only chutes of its own tier: the shape logic below is Create's {@code updateChuteState}
 * with the {@code ChuteBlock} tests narrowed to the tier, and the item flow is narrowed by {@code ChuteLinkMixin}.
 */
public class TierChuteBlock extends ChuteBlock {

    public final TransportTier tier;
    private final Supplier<? extends BlockEntityType<? extends ChuteBlockEntity>> blockEntityType;

    public TierChuteBlock(Properties properties, TransportTier tier,
                          Supplier<? extends BlockEntityType<? extends ChuteBlockEntity>> blockEntityType) {
        super(properties);
        this.tier = tier;
        this.blockEntityType = blockEntityType;
    }

    /** True for a chute of the same tier as this one. */
    public boolean isSameTier(BlockState state) {
        return state.getBlock() instanceof TierChuteBlock other && other.tier == tier;
    }

    @Override
    public boolean canSurvive(BlockState state, LevelReader world, BlockPos pos) {
        BlockState above = world.getBlockState(pos.above());
        return !isChute(above) || (isSameTier(above) && getChuteFacing(above) == Direction.DOWN);
    }

    @Override
    public BlockState updateChuteState(BlockState state, BlockState above, BlockGetter world, BlockPos pos) {
        if (!isSameTier(state))
            return state;

        Map<Direction, Boolean> connections = new HashMap<>();
        int amtConnections = 0;
        Direction facing = state.getValue(FACING);
        boolean vertical = facing == Direction.DOWN;

        if (!vertical) {
            BlockState target = world.getBlockState(pos.below().relative(facing.getOpposite()));
            if (!isSameTier(target))
                return state.setValue(FACING, Direction.DOWN).setValue(SHAPE, Shape.NORMAL);
        }

        for (Direction direction : Iterate.horizontalDirections) {
            BlockState diagonalInputChute = world.getBlockState(pos.above().relative(direction));
            boolean value = isSameTier(diagonalInputChute) && diagonalInputChute.getValue(FACING) == direction;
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
        return blockEntityType.get();
    }
}
