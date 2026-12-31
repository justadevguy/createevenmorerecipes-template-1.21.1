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
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * The Coupler and the Decoupling Yard (one class, {@link #decoupling}): the end of a rail where trains are built or taken
 * apart. A trolley can be clicked in; an empty hand takes the rear wagon, then the Tractor Trolley.
 */
public class TrainYardBlock extends RailPartBlock<TrainYardBlockEntity> {

    private static final VoxelShape CORE = Block.box(2, 2, 2, 14, 14, 14);

    private final boolean decoupling;

    public TrainYardBlock(Properties properties, boolean decoupling) {
        super(properties);
        this.decoupling = decoupling;
    }

    public boolean decoupling() {
        return decoupling;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return withConnections(defaultBlockState(), context.getLevel(), context.getClickedPos());
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        if (!(stack.getItem() instanceof TrolleyItem))
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        TrainYardBlockEntity yard = getBlockEntity(level, pos);
        if (yard == null || !yard.canPut(stack))
            return ItemInteractionResult.FAIL;
        if (level.isClientSide)
            return ItemInteractionResult.SUCCESS;
        yard.put(stack.copyWithCount(1));
        if (!player.getAbilities().instabuild)
            stack.shrink(1);
        return ItemInteractionResult.SUCCESS;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!player.getMainHandItem().isEmpty())
            return InteractionResult.PASS;
        TrainYardBlockEntity yard = getBlockEntity(level, pos);
        if (yard == null || !yard.holdsTrolley())
            return InteractionResult.PASS;
        if (!level.isClientSide)
            player.getInventory().placeItemBackInInventory(yard.take());
        return InteractionResult.SUCCESS;
    }

    @Override
    protected VoxelShape coreShape(BlockState state) {
        return CORE;
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    /** Comparator: 0 when empty, else by the number of wagons (1 for a lone tractor, 15 for a full train). */
    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return getBlockEntityOptional(level, pos).map(TrainYardBlockEntity::comparatorOutput).orElse(0);
    }

    @Override
    public Class<TrainYardBlockEntity> getBlockEntityClass() {
        return TrainYardBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends TrainYardBlockEntity> getBlockEntityType() {
        return Trolleys.YARD_TRAIN_BE.get();
    }
}
