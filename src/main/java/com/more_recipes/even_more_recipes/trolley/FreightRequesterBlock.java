package com.more_recipes.even_more_recipes.trolley;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.VoxelShape;

/** The Freight Requester: a rail part holding an Order Ticket; a redstone pulse orders it from the ticket's network. */
public class FreightRequesterBlock extends RailPartBlock<FreightRequesterBlockEntity> {

    private static final VoxelShape CORE = Block.box(3, 3, 3, 13, 13, 13);

    public FreightRequesterBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(POWERED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(POWERED);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = defaultBlockState().setValue(POWERED, context.getLevel().hasNeighborSignal(context.getClickedPos()));
        return withConnections(state, context.getLevel(), context.getClickedPos());
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean moving) {
        boolean was = state.getValue(POWERED);
        super.neighborChanged(state, level, pos, block, fromPos, moving);
        if (!level.isClientSide && !was && level.hasNeighborSignal(pos)
            && level.getBlockEntity(pos) instanceof FreightRequesterBlockEntity requester)
            requester.request();
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        if (OrderClicks.insert(level, pos, stack))
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        return super.useItemOn(stack, state, level, pos, player, hand, hit);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        return OrderClicks.take(level, pos, player) ? InteractionResult.sidedSuccess(level.isClientSide) : InteractionResult.PASS;
    }

    @Override
    protected VoxelShape coreShape(BlockState state) {
        return CORE;
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    /** Comparator: 15 when the last order was sent, 0 otherwise. */
    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return getBlockEntityOptional(level, pos).map(r -> r.lastSent() ? 15 : 0).orElse(0);
    }

    @Override
    public Class<FreightRequesterBlockEntity> getBlockEntityClass() {
        return FreightRequesterBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends FreightRequesterBlockEntity> getBlockEntityType() {
        return Trolleys.REQUESTER_BE.get();
    }
}
