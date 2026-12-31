package com.more_recipes.even_more_recipes.thermal.monitor;

import com.mojang.serialization.MapCodec;
import com.more_recipes.even_more_recipes.thermal.Thermal;
import com.more_recipes.even_more_recipes.util.Rotations;
import com.simibubi.create.content.fluids.tank.FluidTankBlockEntity;
import com.simibubi.create.foundation.block.IBE;

import net.createmod.catnip.math.VoxelShaper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * A thin gauge plate stuck on the side of a fluid tank (Create's or any tier's). FACING is the way it sticks out;
 * the tank is behind it, and it pops off like a torch when that block stops being a tank. It reads the tank's
 * boiler (see {@link BoilerReport}).
 */
public class BoilerMonitorBlock extends DirectionalBlock implements IBE<BoilerMonitorBlockEntity> {

    public static final MapCodec<BoilerMonitorBlock> CODEC = simpleCodec(BoilerMonitorBlock::new);

    /** A 12x12 plate, 2 pixels thick, at the back (south) of the block for FACING north. */
    private static final VoxelShaper SHAPE = VoxelShaper.forDirectional(Block.box(2, 2, 14, 14, 14, 16), Direction.NORTH);

    public BoilerMonitorBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected MapCodec<? extends DirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder.add(FACING));
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return Rotations.facing(state, FACING, rotation);
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        return Rotations.facing(state, FACING, mirror);
    }

    /** The face that was clicked if a tank is behind it, else any side of this spot that has a tank. */
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        LevelReader level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        Direction clicked = context.getClickedFace();
        if (isTankBehind(level, pos, clicked))
            return defaultBlockState().setValue(FACING, clicked);
        for (Direction direction : context.getNearestLookingDirections())
            if (isTankBehind(level, pos, direction))
                return defaultBlockState().setValue(FACING, direction);
        return null;
    }

    private static boolean isTankBehind(LevelReader level, BlockPos pos, Direction facing) {
        return level.getBlockEntity(pos.relative(facing.getOpposite())) instanceof FluidTankBlockEntity;
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return isTankBehind(level, pos, state.getValue(FACING));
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
        return SHAPE.get(state.getValue(FACING));
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        BoilerReport report = getBlockEntityOptional(level, pos).map(BoilerMonitorBlockEntity::report).orElse(null);
        return report == null ? 0 : report.signal();
    }

    @Override
    public Class<BoilerMonitorBlockEntity> getBlockEntityClass() {
        return BoilerMonitorBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends BoilerMonitorBlockEntity> getBlockEntityType() {
        return Thermal.BOILER_MONITOR_BE.get();
    }
}
