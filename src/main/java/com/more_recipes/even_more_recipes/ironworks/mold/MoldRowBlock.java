package com.more_recipes.even_more_recipes.ironworks.mold;

import java.util.function.Supplier;

import com.more_recipes.even_more_recipes.parallel.ParallelTier;
import com.more_recipes.even_more_recipes.parallel.routing.RoutedMachine;
import com.more_recipes.even_more_recipes.util.Rotations;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlock;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Master block of a Parallel or Routed Mold Row (3-wide Sand Caster row).
 */
public class MoldRowBlock extends WorkshopMachineBlock<MoldRowBlockEntity> {

    public static final EnumProperty<Axis> HORIZONTAL_AXIS = BlockStateProperties.HORIZONTAL_AXIS;

    private final ParallelTier tier;
    private final Supplier<BlockEntityType<MoldRowBlockEntity>> type;
    private final Supplier<MoldRowLaneBlock> laneBlock;

    public MoldRowBlock(Properties properties, ParallelTier tier,
                        Supplier<BlockEntityType<MoldRowBlockEntity>> type,
                        Supplier<MoldRowLaneBlock> laneBlock) {
        super(properties, false);
        this.tier = tier;
        this.type = type;
        this.laneBlock = laneBlock;
        registerDefaultState(defaultBlockState().setValue(HORIZONTAL_AXIS, Axis.X));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder.add(HORIZONTAL_AXIS));
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return Rotations.axis(state, HORIZONTAL_AXIS, rotation);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Axis axis = context.getHorizontalDirection().getClockWise().getAxis();
        return defaultBlockState().setValue(HORIZONTAL_AXIS, axis);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (level.isClientSide)
            return;
        Axis axis = state.getValue(HORIZONTAL_AXIS);
        Direction posDir = Direction.fromAxisAndDirection(axis, Direction.AxisDirection.POSITIVE);
        Direction negDir = posDir.getOpposite();
        BlockState laneState = laneBlock.get().defaultBlockState().setValue(HORIZONTAL_AXIS, axis);
        level.setBlock(pos.relative(negDir), laneState.setValue(MoldRowLaneBlock.POSITIVE, false), 3);
        level.setBlock(pos.relative(posDir), laneState.setValue(MoldRowLaneBlock.POSITIVE, true), 3);
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        if (!state.is(newState.getBlock()) && !level.isClientSide) {
            Axis axis = state.getValue(HORIZONTAL_AXIS);
            Direction posDir = Direction.fromAxisAndDirection(axis, Direction.AxisDirection.POSITIVE);
            for (Direction dir : new Direction[]{posDir, posDir.getOpposite()}) {
                BlockPos sidePos = pos.relative(dir);
                if (level.getBlockState(sidePos).is(laneBlock.get()))
                    level.destroyBlock(sidePos, false);
            }
        }
        super.onRemove(state, level, pos, newState, isMoving);
    }

    @Override
    public InteractionResult onWrenched(BlockState state, UseOnContext context) {
        return InteractionResult.PASS;
    }

    @Override
    public boolean hasShaftTowards(LevelReader world, BlockPos pos, BlockState state, Direction face) {
        return face == Direction.UP;
    }

    @Override
    public Axis getRotationAxis(BlockState state) {
        return Axis.Y;
    }

    @Override
    public Class<MoldRowBlockEntity> getBlockEntityClass() {
        return MoldRowBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends MoldRowBlockEntity> getBlockEntityType() {
        return type.get();
    }
}
