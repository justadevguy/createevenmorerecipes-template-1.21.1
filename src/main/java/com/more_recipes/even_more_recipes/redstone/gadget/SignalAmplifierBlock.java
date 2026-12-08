package com.more_recipes.even_more_recipes.redstone.gadget;

import com.mojang.serialization.MapCodec;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DiodeBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;

/**
 * A diode like the repeater (FACING points to the input side, the output is the opposite side) that turns an input of at least
 * its threshold (a scroll value on the top face, 1 to 15, default 1) into 15, after 1 tick, and anything lower into 0.
 */
public class SignalAmplifierBlock extends DiodeBlock implements IBE<SignalAmplifierBlockEntity> {

    public static final MapCodec<SignalAmplifierBlock> CODEC = simpleCodec(SignalAmplifierBlock::new);
    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;

    public SignalAmplifierBlock(Properties properties) {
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
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected int getDelay(BlockState state) {
        return 1;
    }

    @Override
    protected int getOutputSignal(net.minecraft.world.level.BlockGetter level, BlockPos pos, BlockState state) {
        return 15;
    }

    @Override
    protected boolean shouldTurnOn(Level level, BlockPos pos, BlockState state) {
        return getInputSignal(level, pos, state) >= threshold(level, pos);
    }

    private int threshold(Level level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof SignalAmplifierBlockEntity be ? be.threshold() : 1;
    }

    @Override
    public Class<SignalAmplifierBlockEntity> getBlockEntityClass() {
        return SignalAmplifierBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends SignalAmplifierBlockEntity> getBlockEntityType() {
        return RedstoneGadgets.SIGNAL_AMPLIFIER_BE.get();
    }
}
