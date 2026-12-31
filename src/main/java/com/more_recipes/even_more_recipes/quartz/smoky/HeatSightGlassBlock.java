package com.more_recipes.even_more_recipes.quartz.smoky;

import com.mojang.serialization.MapCodec;
import com.more_recipes.even_more_recipes.ore_processing.autoclave.AutoclaveHeat;
import com.more_recipes.even_more_recipes.util.Rotations;
import com.simibubi.create.content.processing.basin.BasinBlock;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock;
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
 * A smoked-glass window stuck on a heater: a Blaze Burner or any heater of this mod (anything with Create's
 * {@link BlazeBurnerBlock#HEAT_LEVEL}), or a Basin (it then reads the heater under the Basin). FACING is the way it
 * sticks out; the host is behind it, and the window pops off like a torch when the host stops being one. HEAT (0 to 4:
 * none, smouldering, kindled, seething, ultra) picks the flame in the window and its glow; the block entity refreshes
 * it every 10 ticks. Comparator output 0 / 4 / 8 / 12 / 15.
 */
public class HeatSightGlassBlock extends DirectionalBlock implements IBE<HeatSightGlassBlockEntity> {

    public static final MapCodec<HeatSightGlassBlock> CODEC = simpleCodec(HeatSightGlassBlock::new);
    public static final IntegerProperty HEAT = IntegerProperty.create("heat", 0, 4);
    /** Light level per heat value. */
    public static final int[] LIGHT = {0, 1, 3, 6, 9};
    /** Comparator output per heat value. */
    public static final int[] SIGNAL = {0, 4, 8, 12, 15};

    private static final VoxelShaper SHAPE = VoxelShaper.forDirectional(Block.box(2, 2, 14, 14, 14, 16), Direction.NORTH);

    public HeatSightGlassBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH).setValue(HEAT, 0));
    }

    @Override
    protected MapCodec<? extends DirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder.add(FACING, HEAT));
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return Rotations.facing(state, FACING, rotation);
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        return Rotations.facing(state, FACING, mirror);
    }

    /** Whether the block here is something the glass can read: a heater (has {@code HEAT_LEVEL}) or a Basin. */
    public static boolean isHost(BlockState state) {
        return state.hasProperty(BlazeBurnerBlock.HEAT_LEVEL) || state.getBlock() instanceof BasinBlock;
    }

    /** The heat of the host block at {@code hostPos}: a heater's own, or the one under a Basin. */
    public static AutoclaveHeat heatAt(BlockGetter level, BlockPos hostPos) {
        BlockState host = level.getBlockState(hostPos);
        if (host.getBlock() instanceof BasinBlock)
            return AutoclaveHeat.of(level.getBlockState(hostPos.below()));
        return host.hasProperty(BlazeBurnerBlock.HEAT_LEVEL) ? AutoclaveHeat.of(host) : AutoclaveHeat.NONE;
    }

    /** The HEAT value (0 to 4) of a heat reading. */
    public static int index(AutoclaveHeat heat) {
        if (heat.ultra())
            return 4;
        return switch (heat.level()) {
            case NONE -> 0;
            case FADING, SMOULDERING -> 1;
            case KINDLED -> 2;
            case SEETHING -> 3;
        };
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        LevelReader level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        Direction clicked = context.getClickedFace();
        if (isHostBehind(level, pos, clicked))
            return defaultBlockState().setValue(FACING, clicked);
        for (Direction direction : context.getNearestLookingDirections())
            if (isHostBehind(level, pos, direction))
                return defaultBlockState().setValue(FACING, direction);
        return null;
    }

    private static boolean isHostBehind(LevelReader level, BlockPos pos, Direction facing) {
        return isHost(level.getBlockState(pos.relative(facing.getOpposite())));
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return isHostBehind(level, pos, state.getValue(FACING));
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
        return SIGNAL[state.getValue(HEAT)];
    }

    @Override
    public Class<HeatSightGlassBlockEntity> getBlockEntityClass() {
        return HeatSightGlassBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends HeatSightGlassBlockEntity> getBlockEntityType() {
        return SmokyQuartz.HEAT_SIGHT_GLASS_BE.get();
    }
}
