package com.more_recipes.even_more_recipes.postal.shop;

import com.more_recipes.even_more_recipes.util.Rotations;
import javax.annotation.Nullable;

import com.more_recipes.even_more_recipes.postal.PostalShops;
import com.more_recipes.even_more_recipes.postal.cart.CartDockBlock;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;

/**
 * The Shop Counter ({@code vending = false}) and the Vending Machine ({@code vending = true}, can be tuned to a network and
 * given an address to restock from it). Right-click with the price item to buy; an empty hand opens the owner's screen or tells
 * a customer the trade. See {@link ShopBlockEntity}.
 */
public class ShopBlock extends Block implements EntityBlock {

    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;

    private final boolean vending;

    public ShopBlock(Properties properties, boolean vending) {
        super(properties);
        this.vending = vending;
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return Rotations.facing(state, FACING, rotation);
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        return Rotations.facing(state, FACING, mirror);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ShopBlockEntity(vending ? PostalShops.VENDING_MACHINE_BE.get() : PostalShops.SHOP_COUNTER_BE.get(), pos, state);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        if (placer instanceof Player player && level.getBlockEntity(pos) instanceof ShopBlockEntity shop)
            shop.setOwner(player);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (level.getBlockEntity(pos) instanceof ShopBlockEntity shop)
            shop.restockCheck();
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        if (stack.isEmpty())
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (level.isClientSide() || !(level.getBlockEntity(pos) instanceof ShopBlockEntity shop))
            return ItemInteractionResult.sidedSuccess(level.isClientSide());
        String address = vending && shop.mayManage(player) ? CartDockBlock.addressOf(stack) : null;
        if (address != null) {
            shop.setAddress(address);
            level.playSound(null, pos, SoundEvents.UI_CARTOGRAPHY_TABLE_TAKE_RESULT, SoundSource.BLOCKS, 0.8F, 1.2F);
            player.displayClientMessage(Component.translatable("createevenmorerecipes.postal.shop.address", address), true);
            return ItemInteractionResult.SUCCESS;
        }
        ShopBlockEntity.Sale sale = shop.sell(player, stack);
        switch (sale) {
            case OK -> {
                level.playSound(null, pos, SoundEvents.VILLAGER_YES, SoundSource.BLOCKS, 0.6F, 1.2F);
                player.displayClientMessage(Component.translatable("createevenmorerecipes.postal.shop.sold",
                    describe(shop.goods()), describe(shop.price())).withStyle(ChatFormatting.GREEN), true);
            }
            case NOT_PAID -> player.displayClientMessage(tradeMessage(shop), true);
            default -> {
                level.playSound(null, pos, SoundEvents.VILLAGER_NO, SoundSource.BLOCKS, 0.6F, 1.0F);
                player.displayClientMessage(Component.translatable("createevenmorerecipes.postal.shop." + sale.name().toLowerCase())
                    .withStyle(ChatFormatting.RED), true);
            }
        }
        return ItemInteractionResult.SUCCESS;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide() && level.getBlockEntity(pos) instanceof ShopBlockEntity shop) {
            if (shop.mayManage(player))
                player.openMenu(shop);
            else
                player.displayClientMessage(tradeMessage(shop), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }

    /** "Sells 3x Bread for 1x Emerald (12 left)", or that nothing is for sale yet. */
    public static Component tradeMessage(ShopBlockEntity shop) {
        if (!shop.hasTrade())
            return Component.translatable("createevenmorerecipes.postal.shop.no_trade").withStyle(ChatFormatting.RED);
        return Component.translatable("createevenmorerecipes.postal.shop.trade",
            describe(shop.goods()), describe(shop.price()), shop.salesLeft()).withStyle(ChatFormatting.GOLD);
    }

    private static Component describe(ItemStack stack) {
        return ReceiptItem.describe(stack);
    }

    /** Only the owner (or an operator) can mine a claimed shop in survival. */
    @Override
    protected float getDestroyProgress(BlockState state, Player player, BlockGetter level, BlockPos pos) {
        if (level.getBlockEntity(pos) instanceof ShopBlockEntity shop && !shop.mayManage(player))
            return 0.0F;
        return super.getDestroyProgress(state, player, level, pos);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof ShopBlockEntity shop) {
            Containers.dropContents(level, pos, shop.stock());
            Containers.dropContents(level, pos, shop.earnings());
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof ShopBlockEntity shop
            ? AbstractContainerMenu.getRedstoneSignalFromContainer(shop.stock()) : 0;
    }
}
