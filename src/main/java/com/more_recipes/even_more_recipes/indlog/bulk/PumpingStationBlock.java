package com.more_recipes.even_more_recipes.indlog.bulk;

import java.util.function.Supplier;

import com.more_recipes.even_more_recipes.compressed_kinetics.CompressionTier;
import com.more_recipes.even_more_recipes.indlog.twins.TieredLogistics;
import com.simibubi.create.content.kinetics.base.HorizontalKineticBlock;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathComputationType;

/**
 * The Pumping Station: a vertical shaft through a pump body. HORIZONTAL_FACING is the way the fluid goes (the output
 * nozzle); the input nozzle is on the opposite face.
 */
public class PumpingStationBlock extends HorizontalKineticBlock implements TieredLogistics, IBE<PumpingStationBlockEntity> {

    private final CompressionTier tier;
    private final Supplier<? extends BlockEntityType<? extends PumpingStationBlockEntity>> type;

    public PumpingStationBlock(Properties properties) {
        this(properties, CompressionTier.NONE, () -> IndBulk.PUMPING_STATION.type().get());
    }

    public PumpingStationBlock(Properties properties, CompressionTier tier,
                               Supplier<? extends BlockEntityType<? extends PumpingStationBlockEntity>> type) {
        super(properties);
        this.tier = tier;
        this.type = type;
    }

    @Override
    public CompressionTier logisticsTier() {
        return tier;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(HORIZONTAL_FACING, context.getHorizontalDirection());
    }

    @Override
    public boolean hasShaftTowards(LevelReader world, BlockPos pos, BlockState state, Direction face) {
        return face.getAxis() == Direction.Axis.Y;
    }

    @Override
    public Direction.Axis getRotationAxis(BlockState state) {
        return Direction.Axis.Y;
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }

    @Override
    public Class<PumpingStationBlockEntity> getBlockEntityClass() {
        return PumpingStationBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends PumpingStationBlockEntity> getBlockEntityType() {
        return type.get();
    }
}
