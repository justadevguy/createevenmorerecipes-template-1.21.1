package com.more_recipes.even_more_recipes.travel.zip;

import com.simibubi.create.content.equipment.wrench.IWrenchable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

/**
 * Beside a Cable Anchor: rides ending there slow down and set the rider down gently, and the brake gives a short
 * redstone pulse.
 */
public class ArrivalBrakeBlock extends Block implements IWrenchable {

    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;

    public ArrivalBrakeBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(POWERED, false));
    }

    static BlockPos beside(Level level, BlockPos anchor) {
        for (Direction side : Direction.values()) {
            BlockPos pos = anchor.relative(side);
            if (level.getBlockState(pos).getBlock() instanceof ArrivalBrakeBlock)
                return pos;
        }
        return null;
    }

    static void pulse(Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        level.setBlockAndUpdate(pos, state.setValue(POWERED, true));
        level.scheduleTick(pos, state.getBlock(), 10);
        level.playSound(null, pos, SoundEvents.PISTON_CONTRACT, SoundSource.BLOCKS, 0.6f, 1.4f);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(POWERED);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        level.setBlockAndUpdate(pos, state.setValue(POWERED, false));
    }

    @Override
    protected boolean isSignalSource(BlockState state) {
        return true;
    }

    @Override
    protected int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return state.getValue(POWERED) ? 15 : 0;
    }
}
