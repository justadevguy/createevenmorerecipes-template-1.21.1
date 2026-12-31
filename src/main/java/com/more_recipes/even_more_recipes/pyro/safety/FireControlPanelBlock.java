package com.more_recipes.even_more_recipes.pyro.safety;

import com.mojang.serialization.MapCodec;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;

/**
 * The Fire Control Panel (see {@link FireControlPanelBlockEntity}). FACING is the front (towards the placer), ALARM lights the lamps
 * and makes it a redstone source of 15 on every side; the comparator reads how many linked inputs are tripped. Placed from a
 * {@link FireControlPanelItem} it takes the links stored on the item; sneak + right-click the placed panel with a linking panel item
 * adds that item's links.
 */
public class FireControlPanelBlock extends HorizontalDirectionalBlock implements IBE<FireControlPanelBlockEntity> {

    public static final MapCodec<FireControlPanelBlock> CODEC = simpleCodec(FireControlPanelBlock::new);
    public static final BooleanProperty ALARM = BooleanProperty.create("alarm");

    public FireControlPanelBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(ALARM, false));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, ALARM);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (!level.isClientSide)
            withBlockEntityDo(level, pos, be -> be.addLinks(FireControlPanelItem.links(stack), placer instanceof Player p ? p : null));
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide)
            withBlockEntityDo(level, pos, be -> be.report(player));
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected boolean isSignalSource(BlockState state) {
        return true;
    }

    @Override
    protected int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return state.getValue(ALARM) ? 15 : 0;
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof FireControlPanelBlockEntity be ? Math.min(15, be.tripped()) : 0;
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!level.isClientSide && !state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof FireControlPanelBlockEntity be)
            be.releaseAll();
        IBE.onRemove(state, level, pos, newState);
    }

    @Override
    public Class<FireControlPanelBlockEntity> getBlockEntityClass() {
        return FireControlPanelBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends FireControlPanelBlockEntity> getBlockEntityType() {
        return PyroSafety.FIRE_CONTROL_PANEL_BE.get();
    }
}
