package com.more_recipes.even_more_recipes.foundry.pyrometer;

import com.mojang.serialization.MapCodec;
import com.more_recipes.even_more_recipes.foundry.heat.TemperatureSource;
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
 * A dial plate stuck on any block with a {@link TemperatureSource} block entity (a Blast Furnace part, a Hot Blast Stove, a
 * Bessemer Converter). FACING is the way it sticks out; the host is behind it, and the plate pops off like a torch when the host
 * stops being a source. BAND (0 to 4, the {@link com.more_recipes.even_more_recipes.foundry.heat.TemperatureBand} ordinal)
 * picks the needle and the glowing band light; the block entity updates it every 10 ticks.
 */
public class PyrometerBlock extends DirectionalBlock implements IBE<PyrometerBlockEntity> {

    public static final MapCodec<PyrometerBlock> CODEC = simpleCodec(PyrometerBlock::new);
    public static final IntegerProperty BAND = IntegerProperty.create("band", 0, 4);
    /** Light level of the band lamp, per band. */
    public static final int[] LIGHT = {0, 0, 2, 4, 6};

    /** A 12x12 plate, 2 pixels thick, at the back (south) of the block for FACING north. */
    private static final VoxelShaper SHAPE = VoxelShaper.forDirectional(Block.box(2, 2, 14, 14, 14, 16), Direction.NORTH);

    public PyrometerBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH).setValue(BAND, 0));
    }

    @Override
    protected MapCodec<? extends DirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder.add(FACING, BAND));
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return Rotations.facing(state, FACING, rotation);
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        return Rotations.facing(state, FACING, mirror);
    }

    /** The face that was clicked if a source is behind it, else any side of this spot that has a source. */
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        LevelReader level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        Direction clicked = context.getClickedFace();
        if (isSourceBehind(level, pos, clicked))
            return defaultBlockState().setValue(FACING, clicked);
        for (Direction direction : context.getNearestLookingDirections())
            if (isSourceBehind(level, pos, direction))
                return defaultBlockState().setValue(FACING, direction);
        return null;
    }

    private static boolean isSourceBehind(LevelReader level, BlockPos pos, Direction facing) {
        return level.getBlockEntity(pos.relative(facing.getOpposite())) instanceof TemperatureSource;
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return isSourceBehind(level, pos, state.getValue(FACING));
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
        return getBlockEntityOptional(level, pos).map(PyrometerBlockEntity::signal).orElse(0);
    }

    @Override
    public Class<PyrometerBlockEntity> getBlockEntityClass() {
        return PyrometerBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends PyrometerBlockEntity> getBlockEntityType() {
        return Pyrometers.PYROMETER_BE.get();
    }
}
