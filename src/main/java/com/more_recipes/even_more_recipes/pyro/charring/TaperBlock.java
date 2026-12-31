package com.more_recipes.even_more_recipes.pyro.charring;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.pyro.Ignitable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * The Taper: a slim wax candle that burns down. Lit with any Pyro ignition tool, each of its four stages burns {@link #STAGE_TICKS}
 * ticks (light 12, 10, 8, 6) and then it is a Taper Stub (stage 4: no light, cannot be lit, drops nothing). Right-click puts it out
 * (the stage stays). Driven by one scheduled tick per minute while lit, no block entity, nothing per tick.
 */
public class TaperBlock extends Block implements Ignitable {

    public static final IntegerProperty STAGE = IntegerProperty.create("stage", 0, 4);
    public static final BooleanProperty LIT = BlockStateProperties.LIT;
    public static final int STUB = 4;
    public static final int STAGE_TICKS = 1200;

    private static final VoxelShape[] SHAPES = {
        Block.box(7, 0, 7, 9, 10, 9), Block.box(7, 0, 7, 9, 8, 9), Block.box(7, 0, 7, 9, 6, 9), Block.box(7, 0, 7, 9, 4, 9), Block.box(7, 0, 7, 9, 2, 9)};

    public TaperBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(STAGE, 0).setValue(LIT, false));
    }

    public static int light(BlockState state) {
        return state.getValue(LIT) && state.getValue(STAGE) < STUB ? 12 - 2 * state.getValue(STAGE) : 0;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(STAGE, LIT);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES[state.getValue(STAGE)];
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return Block.canSupportCenter(level, pos.below(), Direction.UP);
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighbour, LevelAccessor level, BlockPos pos,
                                     BlockPos neighbourPos) {
        return direction == Direction.DOWN && !state.canSurvive(level, pos) ? Blocks.AIR.defaultBlockState()
            : super.updateShape(state, direction, neighbour, level, pos, neighbourPos);
    }

    @Override
    public boolean canIgnite(Level level, BlockPos pos, BlockState state) {
        return !state.getValue(LIT) && state.getValue(STAGE) < STUB;
    }

    @Override
    public boolean ignite(Level level, BlockPos pos, BlockState state, @Nullable Player player) {
        if (!canIgnite(level, pos, state))
            return false;
        level.setBlock(pos, state.setValue(LIT, true), 11);
        level.scheduleTick(pos, this, STAGE_TICKS);
        level.playSound(null, pos, SoundEvents.FLINTANDSTEEL_USE, SoundSource.BLOCKS, 0.6f, 1.4f);
        return true;
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!state.getValue(LIT))
            return;
        int stage = state.getValue(STAGE) + 1;
        if (stage >= STUB) {
            level.setBlock(pos, state.setValue(STAGE, STUB).setValue(LIT, false), 3);
            level.playSound(null, pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.4f, 1.6f);
        } else {
            level.setBlock(pos, state.setValue(STAGE, stage), 3);
            level.scheduleTick(pos, this, STAGE_TICKS);
        }
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!state.getValue(LIT))
            return InteractionResult.PASS;
        if (!level.isClientSide) {
            level.setBlock(pos, state.setValue(LIT, false), 3);
            level.playSound(null, pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.4f, 1.6f);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!state.getValue(LIT) || state.getValue(STAGE) >= STUB)
            return;
        double top = pos.getY() + (SHAPES[state.getValue(STAGE)].max(Direction.Axis.Y)) + 0.05;
        if (random.nextInt(3) == 0)
            level.addParticle(ParticleTypes.SMALL_FLAME, pos.getX() + 0.5, top, pos.getZ() + 0.5, 0, 0, 0);
        if (random.nextInt(10) == 0)
            level.addParticle(ParticleTypes.SMOKE, pos.getX() + 0.5, top + 0.1, pos.getZ() + 0.5, 0, 0.02, 0);
    }
}
