package com.more_recipes.even_more_recipes.industry.distillation.valve;

import com.more_recipes.even_more_recipes.industry.distillation.DistillationSegmentBlock;
import com.more_recipes.even_more_recipes.industry.distillation.DistillationSegmentBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;

/**
 * Draw-off Valve Segment: an ordinary Distillation level (it joins the stack through the inherited {@code shape}) with
 * a valve on its {@link #FACING} side, the front. The front is set opposite the placer's look, so the valve faces the
 * player. What the valve does is in {@link DrawOffValveBlockEntity}.
 */
public class DrawOffValveBlock extends DistillationSegmentBlock {

    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;

    public DrawOffValveBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder.add(FACING));
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = super.getStateForPlacement(context);
        return state == null ? null : state.setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    /** Pausing follows the redstone signal: refresh the cached flag when a neighbour changes. */
    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean isMoving) {
        super.neighborChanged(state, level, pos, block, fromPos, isMoving);
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof DrawOffValveBlockEntity valve)
            valve.refreshPowered();
    }

    /** Smoke at the front while the valve vents. */
    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (random.nextInt(3) != 0 || !(level.getBlockEntity(pos) instanceof DrawOffValveBlockEntity valve) || !valve.isVenting())
            return;
        Direction front = state.getValue(FACING);
        double x = pos.getX() + 0.5 + front.getStepX() * 0.6 + (random.nextDouble() - 0.5) * 0.2;
        double y = pos.getY() + 0.5 + (random.nextDouble() - 0.5) * 0.2;
        double z = pos.getZ() + 0.5 + front.getStepZ() * 0.6 + (random.nextDouble() - 0.5) * 0.2;
        level.addParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE, x, y, z, front.getStepX() * 0.02, 0.04, front.getStepZ() * 0.02);
    }

    @Override
    public BlockEntityType<? extends DistillationSegmentBlockEntity> getBlockEntityType() {
        return DrawOffValves.VALVE_BE.get();
    }
}
