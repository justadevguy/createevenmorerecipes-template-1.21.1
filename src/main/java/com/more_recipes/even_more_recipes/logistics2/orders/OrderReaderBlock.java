package com.more_recipes.even_more_recipes.logistics2.orders;

import com.more_recipes.even_more_recipes.logistics2.Logistics2;
import com.more_recipes.even_more_recipes.logistics2.inline.InlineBlock;
import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Order Reader: tuned to a logistics network like a Factory Gauge. Order Slips that go through it (belt, chute, funnel,
 * hopper, arm) have their order sent to the network, then continue out of the front; a slip used on it by hand is read
 * and kept. A comparator reads the last result: 15 sent, 5 sent in part, 1 not in stock.
 */
public class OrderReaderBlock extends InlineBlock<OrderReaderBlockEntity> {

    public static final MapCodec<OrderReaderBlock> CODEC = simpleCodec(OrderReaderBlock::new);

    public OrderReaderBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        if (!OrderSlips.isSlip(stack))
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof OrderReaderBlockEntity reader)
            reader.readBy(player, stack);
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof OrderReaderBlockEntity reader ? reader.signal() : 0;
    }

    @Override
    public Class<OrderReaderBlockEntity> getBlockEntityClass() {
        return OrderReaderBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends OrderReaderBlockEntity> getBlockEntityType() {
        return Logistics2.ORDER_READER_BE.get();
    }
}
