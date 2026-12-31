package com.more_recipes.even_more_recipes.trolley;

import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * The Trolley Display Stand: click it with a trolley (any kind, painted, upgraded or with cargo) to put it on show; the
 * trolley turns slowly above the stand ({@code TrolleyDisplayStandRenderer}). Clicking with another trolley swaps them, an
 * empty hand takes it back. Comparator 15 while a trolley stands on it. The stack keeps all its data.
 */
public class TrolleyDisplayStandBlock extends Block implements IBE<TrolleyDisplayStandBlockEntity> {

    private static final VoxelShape SHAPE = Shapes.or(Block.box(2, 0, 2, 14, 2, 14), Block.box(6, 2, 6, 10, 10, 10),
        Block.box(3, 10, 3, 13, 12, 13));

    public TrolleyDisplayStandBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        if (!(stack.getItem() instanceof TrolleyItem))
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (level.isClientSide)
            return ItemInteractionResult.SUCCESS;
        TrolleyDisplayStandBlockEntity stand = getBlockEntity(level, pos);
        if (stand == null)
            return ItemInteractionResult.FAIL;
        ItemStack previous = stand.swap(stack.copyWithCount(1));
        if (!player.getAbilities().instabuild)
            stack.shrink(1);
        if (!previous.isEmpty())
            player.getInventory().placeItemBackInInventory(previous);
        level.playSound(null, pos, SoundEvents.ITEM_FRAME_ADD_ITEM, SoundSource.BLOCKS, 0.8f, 1.0f);
        return ItemInteractionResult.SUCCESS;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        TrolleyDisplayStandBlockEntity stand = getBlockEntity(level, pos);
        if (stand != null && stand.hasTrolley()) {
            if (!level.isClientSide) {
                player.getInventory().placeItemBackInInventory(stand.swap(ItemStack.EMPTY));
                level.playSound(null, pos, SoundEvents.ITEM_FRAME_REMOVE_ITEM, SoundSource.BLOCKS, 0.8f, 1.0f);
            }
            return InteractionResult.SUCCESS;
        }
        if (!level.isClientSide)
            player.displayClientMessage(Component.translatable("createevenmorerecipes.trolley.display_stand.help"), true);
        return InteractionResult.SUCCESS;
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        TrolleyDisplayStandBlockEntity stand = getBlockEntity(level, pos);
        return stand != null && stand.hasTrolley() ? 15 : 0;
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moving) {
        IBE.onRemove(state, level, pos, newState);
    }

    @Override
    public Class<TrolleyDisplayStandBlockEntity> getBlockEntityClass() {
        return TrolleyDisplayStandBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends TrolleyDisplayStandBlockEntity> getBlockEntityType() {
        return Trolleys.STAND_BE.get();
    }
}
