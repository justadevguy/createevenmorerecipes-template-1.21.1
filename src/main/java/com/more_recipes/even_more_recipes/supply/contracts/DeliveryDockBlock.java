package com.more_recipes.even_more_recipes.supply.contracts;

import com.mojang.serialization.MapCodec;
import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.foundation.block.IBE;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/** Takes the goods of one contract clipboard from belts, funnels, packagers and pipes, and holds the vouchers. */
public class DeliveryDockBlock extends HorizontalDirectionalBlock implements IBE<DeliveryDockBlockEntity>, IWrenchable {

    public static final MapCodec<DeliveryDockBlock> CODEC = simpleCodec(DeliveryDockBlock::new);

    public DeliveryDockBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder.add(FACING));
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        if (!(stack.getItem() instanceof ContractClipboardItem))
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (!level.isClientSide)
            withBlockEntityDo(level, pos, be -> be.insertClipboard(player, stack));
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
                                               BlockHitResult hit) {
        if (!level.isClientSide)
            withBlockEntityDo(level, pos, be -> {
                if (player.isShiftKeyDown()) {
                    ItemHandlerHelper.giveItemToPlayer(player, be.takeClipboard());
                    return;
                }
                ItemStack vouchers = be.takeVouchers(64);
                if (vouchers.isEmpty())
                    be.report(player);
                else
                    ItemHandlerHelper.giveItemToPlayer(player, vouchers);
            });
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return getBlockEntityOptional(level, pos).map(DeliveryDockBlockEntity::signal).orElse(0);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moved) {
        if (!state.is(newState.getBlock()))
            withBlockEntityDo(level, pos, be -> {
                Block.popResource(level, pos, be.takeClipboard());
                for (ItemStack v = be.takeVouchers(64); !v.isEmpty(); v = be.takeVouchers(64))
                    Block.popResource(level, pos, v);
            });
        IBE.onRemove(state, level, pos, newState);
    }

    @Override
    public Class<DeliveryDockBlockEntity> getBlockEntityClass() {
        return DeliveryDockBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends DeliveryDockBlockEntity> getBlockEntityType() {
        return Contracts.DOCK_BE.get();
    }
}
