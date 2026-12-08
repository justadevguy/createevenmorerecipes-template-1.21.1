package com.more_recipes.even_more_recipes.infrastructure.signals;

import com.mojang.serialization.MapCodec;
import com.more_recipes.even_more_recipes.millworks.gas.GasWorks;

import net.createmod.catnip.math.VoxelShaper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.FaceAttachedHorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * A disc on a ceiling, wall or floor. Every {@link #INTERVAL} ticks it scans a 9x5x9 box around itself for fire, soul fire,
 * lit campfires and burning living entities. A detection sets ALARM to 2; each scan without one lowers it by 1, so it
 * stays on for 40 ticks after the last detection. While ALARM > 0 it is a redstone source of 15 on every side.
 * The scan only reads loaded chunks.
 */
public class SmokeDetectorBlock extends FaceAttachedHorizontalDirectionalBlock {

    public static final MapCodec<SmokeDetectorBlock> CODEC = simpleCodec(SmokeDetectorBlock::new);
    public static final IntegerProperty ALARM = IntegerProperty.create("alarm", 0, 2);

    public static final int INTERVAL = 20;
    public static final int RADIUS_XZ = 4, RADIUS_Y = 2;

    private static final VoxelShaper SHAPE = VoxelShaper.forDirectional(Block.box(3, 0, 3, 13, 3, 13), Direction.UP);

    public SmokeDetectorBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(FACE, AttachFace.CEILING)
            .setValue(ALARM, 0));
    }

    @Override
    protected MapCodec<? extends FaceAttachedHorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, FACE, ALARM);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE.get(getConnectedDirection(state));
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        if (!level.isClientSide && !oldState.is(this))
            level.scheduleTick(pos, this, INTERVAL);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        int alarm = state.getValue(ALARM);
        int next = detects(level, pos) ? 2 : Math.max(0, alarm - 1);
        if (next != alarm) {
            level.setBlock(pos, state.setValue(ALARM, next), Block.UPDATE_ALL);
            if (alarm == 0)
                level.playSound(null, pos, SoundEvents.NOTE_BLOCK_PLING.value(), SoundSource.BLOCKS, 1f, 2f);
            notifyNeighbours(level, pos, state);
        }
        level.scheduleTick(pos, this, INTERVAL);
    }

    private static boolean detects(ServerLevel level, BlockPos pos) {
        BlockPos min = pos.offset(-RADIUS_XZ, -RADIUS_Y, -RADIUS_XZ), max = pos.offset(RADIUS_XZ, RADIUS_Y, RADIUS_XZ);
        if (!level.hasChunksAt(min, max))
            return false;
        for (BlockPos p : BlockPos.betweenClosed(min, max)) {
            BlockState state = level.getBlockState(p);
            if (state.isAir())
                continue;
            if (state.is(BlockTags.FIRE) || state.is(BlockTags.CAMPFIRES) && state.hasProperty(CampfireBlock.LIT)
                && state.getValue(CampfireBlock.LIT))
                return true;
            // Millworks M2: leaking Gas Lamps and burning Braziers (block tag detector_smoke_sources)
            if (state.is(GasWorks.DETECTOR_SMOKE_SOURCES) && GasWorks.isSmoking(state))
                return true;
        }
        return !level.getEntitiesOfClass(LivingEntity.class, AABB.encapsulatingFullBlocks(min, max), LivingEntity::isOnFire).isEmpty();
    }

    private void notifyNeighbours(Level level, BlockPos pos, BlockState state) {
        level.updateNeighborsAt(pos, this);
        level.updateNeighborsAt(pos.relative(getConnectedDirection(state).getOpposite()), this);
    }

    @Override
    protected boolean isSignalSource(BlockState state) {
        return true;
    }

    @Override
    protected int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return state.getValue(ALARM) > 0 ? 15 : 0;
    }

    @Override
    protected int getDirectSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return getSignal(state, level, pos, direction);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!movedByPiston && !state.is(newState.getBlock()) && state.getValue(ALARM) > 0)
            notifyNeighbours(level, pos, state);
        super.onRemove(state, level, pos, newState, movedByPiston);
    }
}
