package com.more_recipes.even_more_recipes.quartz.rose;

import com.mojang.serialization.MapCodec;
import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DiodeBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;

/**
 * A redstone clock locked to world time (see {@link QuartzOscillatorBlockEntity}). Shaped like a repeater: FACING points
 * to the (unused) back, the output is on the opposite side. {@code POWERED} is the 1-tick pulse, set only by the block
 * entity; neighbour updates never touch it.
 */
public class QuartzOscillatorBlock extends DiodeBlock implements IBE<QuartzOscillatorBlockEntity>, IWrenchable {

    public static final MapCodec<QuartzOscillatorBlock> CODEC = simpleCodec(QuartzOscillatorBlock::new);

    public QuartzOscillatorBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(POWERED, false));
    }

    @Override
    protected MapCodec<? extends DiodeBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, POWERED);
    }

    @Override
    protected int getDelay(BlockState state) {
        return 2;
    }

    @Override
    protected int getOutputSignal(BlockGetter level, BlockPos pos, BlockState state) {
        return 15;
    }

    @Override
    public boolean isSignalSource(BlockState state) {
        return true;
    }

    /** The block entity decides when to pulse: nothing is scheduled or read from neighbours. */
    @Override
    protected void checkTickOnNeighbor(Level level, BlockPos pos, BlockState state) {}

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {}

    /** Sets the pulse and updates the block in front (strong power). */
    public void setPulse(Level level, BlockPos pos, BlockState state, boolean on) {
        if (state.getValue(POWERED) == on)
            return;
        BlockState next = state.setValue(POWERED, on);
        level.setBlock(pos, next, Block.UPDATE_ALL);
        updateNeighborsInFront(level, pos, next);
    }

    @Override
    public Class<QuartzOscillatorBlockEntity> getBlockEntityClass() {
        return QuartzOscillatorBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends QuartzOscillatorBlockEntity> getBlockEntityType() {
        return RoseQuartzBlocks.OSCILLATOR_BE.get();
    }
}
