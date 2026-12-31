package com.more_recipes.even_more_recipes.millworks.pneumatic;

import com.simibubi.create.content.kinetics.base.DirectionalKineticBlock;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathComputationType;

/**
 * The Air Compressor: a kinetic block whose front ({@code facing}) connects to a Pneumatic Tube and whose shaft is on the
 * back. It powers the tube network it is attached to ({@link AirCompressorBlockEntity#provided}).
 */
public class AirCompressorBlock extends DirectionalKineticBlock implements IBE<AirCompressorBlockEntity> {

    public AirCompressorBlock(Properties properties) {
        super(properties);
    }

    /** Placed against a tube part it faces it; otherwise the usual kinetic placement (front towards the player). */
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction face = context.getClickedFace();
        BlockState against = context.getLevel().getBlockState(context.getClickedPos().relative(face.getOpposite()));
        if (against.getBlock() instanceof PneumaticBlock<?> && !(context.getPlayer() != null && context.getPlayer().isShiftKeyDown()))
            return defaultBlockState().setValue(FACING, face.getOpposite());
        return super.getStateForPlacement(context);
    }

    /** Whether this block powers the tube lane {@code lane} (see {@link PneumaticBlock#lane()}); compressors power lanes 0 and 1. */
    public boolean powersLane(int lane) {
        return lane != PneumaticBlock.TROLLEY_LANE;
    }

    @Override
    public boolean hasShaftTowards(LevelReader level, BlockPos pos, BlockState state, Direction face) {
        return face == state.getValue(FACING).getOpposite();
    }

    @Override
    public Direction.Axis getRotationAxis(BlockState state) {
        return state.getValue(FACING).getAxis();
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }

    @Override
    public Class<AirCompressorBlockEntity> getBlockEntityClass() {
        return AirCompressorBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends AirCompressorBlockEntity> getBlockEntityType() {
        return Pneumatics.COMPRESSOR_BE.get();
    }
}
