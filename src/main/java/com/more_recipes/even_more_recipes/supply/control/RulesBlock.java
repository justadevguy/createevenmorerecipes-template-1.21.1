package com.more_recipes.even_more_recipes.supply.control;

import com.more_recipes.even_more_recipes.logistics2.orders.OrderSlipData;
import com.more_recipes.even_more_recipes.logistics2.orders.OrderSlips;
import com.more_recipes.even_more_recipes.supply.contracts.ContractClipboardItem;
import com.simibubi.create.content.logistics.BigItemStack;
import com.simibubi.create.content.logistics.stockTicker.PackageOrderWithCrafts;
import com.simibubi.create.content.equipment.wrench.IWrenchable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Stock Alarm Panel and Order Scheduler: right-click with an item (or fluid marker) adds a row, empty-handed opens the
 * screen.
 */
public abstract class RulesBlock extends HorizontalDirectionalBlock implements IWrenchable {

    protected RulesBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH));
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
        if (stack.isEmpty() || stack.getItem() instanceof com.simibubi.create.content.equipment.wrench.WrenchItem
            || player.isShiftKeyDown() || !(level.getBlockEntity(pos) instanceof RulesBlockEntity be))
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (!level.isClientSide && ControlPackets.mayUse(player, be.network())) {
            OrderSlipData slip = OrderSlips.isSlip(stack) ? OrderSlips.data(stack) : null;
            var contract = stack.getItem() instanceof ContractClipboardItem ? ContractClipboardItem.ref(stack) : null;
            if (slip != null && be instanceof SchedulerBlockEntity scheduler)
                scheduler.load(slip);
            else if (contract != null && be instanceof SchedulerBlockEntity scheduler) {
                // What the contract still lacks, to the address already set.
                scheduler.load(new OrderSlipData(PackageOrderWithCrafts.simple(contract.lines().stream()
                    .filter(line -> line.have() < line.need() && !line.icon().isEmpty())
                    .map(line -> new BigItemStack(line.icon().copy(), line.need() - line.have())).toList()),
                    scheduler.address()));
                if (contract.terms().standing())
                    scheduler.follow(contract);
            }
            else if (!be.addRow(stack))
                player.displayClientMessage(Component.translatable("createevenmorerecipes.control.not_added"), true);
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
                                               BlockHitResult hit) {
        if (player instanceof ServerPlayer server && level.getBlockEntity(pos) instanceof RulesBlockEntity be
            && ControlPackets.mayUse(player, be.network()))
            ControlPackets.openRules(server, be);
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
