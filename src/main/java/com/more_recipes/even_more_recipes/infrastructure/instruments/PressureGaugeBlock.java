package com.more_recipes.even_more_recipes.infrastructure.instruments;

import com.mojang.serialization.MapCodec;
import com.more_recipes.even_more_recipes.util.Rotations;
import com.simibubi.create.foundation.block.IBE;

import net.createmod.catnip.math.VoxelShaper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * A dial plate stuck on any block with a fluid handler, or on a Create fluid pipe. FACING is the way it sticks out; the host
 * is behind it, and the plate pops off like a torch when the host loses its handler. READING (0 to 8) picks the needle.
 */
public class PressureGaugeBlock extends DirectionalBlock implements IBE<PressureGaugeBlockEntity> {

    public static final MapCodec<PressureGaugeBlock> CODEC = simpleCodec(PressureGaugeBlock::new);
    public static final IntegerProperty READING = IntegerProperty.create("reading", 0, 8);

    /** A 12x12 plate, 2 pixels thick, at the back (south) of the block for FACING north. */
    private static final VoxelShaper SHAPE = VoxelShaper.forDirectional(Block.box(2, 2, 14, 14, 14, 16), Direction.NORTH);

    public PressureGaugeBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH).setValue(READING, 0));
    }

    @Override
    protected MapCodec<? extends DirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder.add(FACING, READING));
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return Rotations.facing(state, FACING, rotation);
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        return Rotations.facing(state, FACING, mirror);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        Direction clicked = context.getClickedFace();
        if (hasHost(level, pos, clicked))
            return defaultBlockState().setValue(FACING, clicked);
        for (Direction direction : context.getNearestLookingDirections())
            if (hasHost(level, pos, direction))
                return defaultBlockState().setValue(FACING, direction);
        return null;
    }

    private static boolean hasHost(Level level, BlockPos pos, Direction facing) {
        return FluidReading.hasHost(level, pos.relative(facing.getOpposite()), facing);
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return !(level instanceof Level real) || hasHost(real, pos, state.getValue(FACING));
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
        return getBlockEntityOptional(level, pos).map(be -> be.reading().signal()).orElse(0);
    }

    @Override
    public Class<PressureGaugeBlockEntity> getBlockEntityClass() {
        return PressureGaugeBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends PressureGaugeBlockEntity> getBlockEntityType() {
        return Instruments.PRESSURE_GAUGE_BE.get();
    }
}
