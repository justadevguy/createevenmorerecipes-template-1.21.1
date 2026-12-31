package com.more_recipes.even_more_recipes.indlog.floor;

import java.util.function.Supplier;

import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/**
 * The Racking Bay (three tiers, see {@link RackingBayBlockEntity.Tier}). Click with a stack to put it in its lane; sneak-click
 * with an item to pin its type to a lane; sneak-click with an empty hand to unpin everything.
 */
public class RackingBayBlock extends Block implements IBE<RackingBayBlockEntity> {

    private final RackingBayBlockEntity.Tier tier;
    private final Supplier<BlockEntityType<RackingBayBlockEntity>> type;

    public RackingBayBlock(Properties properties, RackingBayBlockEntity.Tier tier, Supplier<BlockEntityType<RackingBayBlockEntity>> type) {
        super(properties);
        this.tier = tier;
        this.type = type;
    }

    public RackingBayBlockEntity.Tier tier() {
        return tier;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        if (stack.isEmpty())
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        RackingBayBlockEntity be = getBlockEntity(level, pos);
        if (be == null)
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (!level.isClientSide) {
            if (player.isShiftKeyDown()) {
                player.displayClientMessage(Component.translatable(be.pin(stack)
                    ? "message.createevenmorerecipes.racking_bay.pinned" : "message.createevenmorerecipes.racking_bay.full",
                    stack.getHoverName()), true);
            } else {
                ItemStack rest = be.insert(stack.copy(), false);
                if (rest.getCount() == stack.getCount())
                    return ItemInteractionResult.FAIL;
                if (!player.isCreative())
                    player.setItemInHand(hand, rest);
            }
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!player.isShiftKeyDown())
            return InteractionResult.PASS;
        RackingBayBlockEntity be = getBlockEntity(level, pos);
        if (be == null)
            return InteractionResult.PASS;
        if (!level.isClientSide) {
            be.unpinAll();
            player.displayClientMessage(Component.translatable("message.createevenmorerecipes.racking_bay.unpinned"), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        RackingBayBlockEntity be = getBlockEntity(level, pos);
        return be == null ? 0 : be.comparator();
    }

    @Override
    public Class<RackingBayBlockEntity> getBlockEntityClass() {
        return RackingBayBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends RackingBayBlockEntity> getBlockEntityType() {
        return type.get();
    }
}
