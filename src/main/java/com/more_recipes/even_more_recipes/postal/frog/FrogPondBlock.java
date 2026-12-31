package com.more_recipes.even_more_recipes.postal.frog;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Frog Pond: a half-height water basin with a lily pad. A frogport on any of its six sides throws and catches
 * {@link FrogSpeed#POND_MULTIPLIER} times as fast. No block entity and no ticking: the frogport caches the answer
 * ({@link PondAware}) and a pond placed or broken next to it makes it ask again.
 */
public class FrogPondBlock extends Block {

    private static final VoxelShape SHAPE = Shapes.join(Block.box(0, 0, 0, 16, 8, 16), Block.box(2, 2, 2, 14, 8, 14), BooleanOp.ONLY_FIRST);

    public FrogPondBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        super.onPlace(state, level, pos, oldState, movedByPiston);
        if (!oldState.is(this))
            forgetAround(level, pos);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!newState.is(this))
            forgetAround(level, pos);
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    /** Called on both sides, so the client's throw animation speeds up together with the server's. */
    private static void forgetAround(Level level, BlockPos pos) {
        for (Direction side : Direction.values())
            if (level.getBlockEntity(pos.relative(side)) instanceof PondAware port)
                port.createevenmorerecipes$forgetPond();
    }

    /** Whether a Frog Pond touches any side of {@code pos}. Six block-state reads, only when a frogport's cache was forgotten. */
    public static boolean isNextToPond(Level level, BlockPos pos) {
        for (Direction side : Direction.values())
            if (level.getBlockState(pos.relative(side)).getBlock() instanceof FrogPondBlock)
                return true;
        return false;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (random.nextInt(200) == 0)
            level.playLocalSound(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, SoundEvents.FROG_AMBIENT, SoundSource.BLOCKS,
                0.4F, 0.9F + random.nextFloat() * 0.2F, false);
    }
}
