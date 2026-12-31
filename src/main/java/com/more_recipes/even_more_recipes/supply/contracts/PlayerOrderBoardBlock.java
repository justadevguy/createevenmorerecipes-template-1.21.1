package com.more_recipes.even_more_recipes.supply.contracts;

import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.content.equipment.wrench.WrenchItem;
import com.simibubi.create.foundation.block.IBE;
import com.more_recipes.even_more_recipes.util.HorizontalFacingBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Players' own orders. Owner: an item on the upper half asks for it, on the lower half puts it up as payment; sneak with an empty
 * hand cancels. Others: sneak with an empty hand takes or gives back the job, then deliver by hand, funnel or package.
 */
public class PlayerOrderBoardBlock extends HorizontalFacingBlock
    implements IBE<PlayerOrderBoardBlockEntity>, IWrenchable {
    public PlayerOrderBoardBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH));
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        if (!level.isClientSide && placer instanceof Player player)
            withBlockEntityDo(level, pos, be -> be.setOwner(player));
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        if (stack.isEmpty() || stack.getItem() instanceof WrenchItem)
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        boolean tray = hit.getLocation().y - pos.getY() < 0.375;
        if (!level.isClientSide)
            withBlockEntityDo(level, pos, be -> be.useItem(player, stack, tray));
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
                                               BlockHitResult hit) {
        if (!level.isClientSide)
            withBlockEntityDo(level, pos, be -> be.useEmpty(player));
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    /** Only the owner can break it, so a courier cannot take the held payment. */
    @Override
    protected float getDestroyProgress(BlockState state, Player player, BlockGetter level, BlockPos pos) {
        if (level.getBlockEntity(pos) instanceof PlayerOrderBoardBlockEntity be && !be.mayBreak(player))
            return 0;
        return super.getDestroyProgress(state, player, level, pos);
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return getBlockEntityOptional(level, pos).map(PlayerOrderBoardBlockEntity::signal).orElse(0);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moved) {
        IBE.onRemove(state, level, pos, newState);
    }

    @Override
    public Class<PlayerOrderBoardBlockEntity> getBlockEntityClass() {
        return PlayerOrderBoardBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends PlayerOrderBoardBlockEntity> getBlockEntityType() {
        return Contracts.ORDERS.type();
    }
}
