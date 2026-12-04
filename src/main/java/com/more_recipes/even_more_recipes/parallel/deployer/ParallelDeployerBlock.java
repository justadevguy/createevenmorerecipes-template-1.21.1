package com.more_recipes.even_more_recipes.parallel.deployer;

import net.minecraft.world.phys.Vec3;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.InteractionResult;
import com.more_recipes.even_more_recipes.parallel.routing.RoutedMachines;
import com.more_recipes.even_more_recipes.parallel.LaneBasins;
import com.more_recipes.even_more_recipes.parallel.ParallelMachines;
import com.more_recipes.even_more_recipes.parallel.ParallelRow;
import com.more_recipes.even_more_recipes.parallel.ParallelTier;
import com.simibubi.create.content.kinetics.deployer.DeployerBlock;
import com.simibubi.create.content.kinetics.deployer.DeployerBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Create's deployer, three hands wide. The row runs along the one axis that is neither the facing nor the shaft, so
 * the side parts never block either.
 */
public class ParallelDeployerBlock extends DeployerBlock implements ParallelRow {

    /** Stress per RPM compared to Create's deployer (three deployers' worth). */
    public static final double STRESS_MULTIPLIER = 3;

    /** Parallel, Routed or Compressed Parallel; each has its own block entity type. */
    public final ParallelTier tier;

    public ParallelDeployerBlock(Properties properties, ParallelTier tier) {
        super(properties);
        this.tier = tier;
    }

    @Override
    public ParallelTier tier() {
        return tier;
    }

    @Override
    public Direction.Axis rowAxis(BlockState state) {
        Direction.Axis facing = state.getValue(FACING).getAxis(), shaft = getRotationAxis(state);
        for (Direction.Axis axis : Direction.Axis.values())
            if (axis != facing && axis != shaft)
                return axis;
        return Direction.Axis.Y;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = super.getStateForPlacement(context);
        if (state == null || !ParallelRow.canPlaceParts(context.getLevel(), context.getClickedPos(), rowAxis(state)))
            return null;
        return state;
    }

    @Override
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean isMoving) {
        super.onPlace(state, level, pos, oldState, isMoving);
        if (!level.isClientSide && !oldState.is(this))
            ParallelRow.placeParts(level, pos, rowAxis(state));
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        if (!state.is(newState.getBlock()))
            ParallelRow.removeParts(level, pos, rowAxis(state));
        super.onRemove(state, level, pos, newState, isMoving);
    }

    @Override
    public BlockState getRotatedBlockState(BlockState originalState, Direction targetedFace) {
        return originalState;
    }

    /**
     * Routed tiers: a wrench click opens the middle lane's route screen, except on the ring around the hand's face,
     * which still switches Create's punch / use mode.
     */
    @Override
    public InteractionResult onWrenched(BlockState state, UseOnContext context) {
        Vec3 normal = Vec3.atLowerCornerOf(state.getValue(FACING).getNormal());
        Vec3 location = context.getClickLocation()
            .subtract(Vec3.atCenterOf(context.getClickedPos()).subtract(normal.scale(.5)))
            .multiply(normal);
        if (tier.routed() && location.length() <= .75f)
            return RoutedMachines.wrench(context, context.getClickedPos(), LaneBasins.MIDDLE);
        return super.onWrenched(state, context);
    }

    @Override
    public BlockEntityType<? extends DeployerBlockEntity> getBlockEntityType() {
        return tier.pick(ParallelMachines.DEPLOYER_BE, ParallelMachines.ROUTED_DEPLOYER_BE, ParallelMachines.COMPRESSED_DEPLOYER_BE).get();
    }
}
