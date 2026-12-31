package com.more_recipes.even_more_recipes.trades.water;

import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.fluids.FluidUtil;

/**
 * The Water Clock (chat 7, Andesite): a redstone timer run by water. It drains its tank at a set rate and pulses every 250 mB; a
 * comparator reads the water level. An empty hand cycles the rate, a bucket (or any fluid container) fills it.
 */
public class WaterClockBlock extends Block implements IBE<WaterClockBlockEntity> {

    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;

    public WaterClockBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(POWERED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(POWERED);
    }

    @Override
    protected boolean isSignalSource(BlockState state) {
        return true;
    }

    @Override
    protected int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return state.getValue(POWERED) ? 15 : 0;
    }

    @Override
    protected int getDirectSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return getSignal(state, level, pos, direction);
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof WaterClockBlockEntity be ? be.waterLevel() : 0;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        if (level.getBlockEntity(pos) instanceof WaterClockBlockEntity be && FluidUtil.interactWithFluidHandler(player, hand, be.tank()))
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof WaterClockBlockEntity be)
            player.displayClientMessage(Component.translatable("createevenmorerecipes.water_clock.rate", be.cycleRate(),
                be.pulseSeconds()), true);
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public <S extends BlockEntity> BlockEntityTicker<S> getTicker(Level level, BlockState state, BlockEntityType<S> type) {
        if (level.isClientSide || type != Waterworks.WATER_CLOCK_BE.get())
            return null;
        return (l, p, s, be) -> ((WaterClockBlockEntity) be).tick();
    }

    @Override
    public Class<WaterClockBlockEntity> getBlockEntityClass() {
        return WaterClockBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends WaterClockBlockEntity> getBlockEntityType() {
        return Waterworks.WATER_CLOCK_BE.get();
    }
}
