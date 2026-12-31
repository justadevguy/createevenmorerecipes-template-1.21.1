package com.more_recipes.even_more_recipes.postal.shop;

import com.more_recipes.even_more_recipes.util.Rotations;
import java.util.Map;

import com.more_recipes.even_more_recipes.indlog.floor.FloorShapes;
import com.more_recipes.even_more_recipes.logistics2.orders.OrderSlips;
import com.more_recipes.even_more_recipes.postal.PostalShops;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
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
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * A lectern for Order Slips: right-click with a slip to put it on the lectern, with an empty hand to send the selected one (the
 * lectern is tuned like an Order Reader), sneak + empty hand to take the last slip back. A redstone pulse sends too.
 */
public class OrderLecternBlock extends Block implements EntityBlock {

    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    /** True while at least one slip lies on it (swaps the model). */
    public static final BooleanProperty FILLED = BooleanProperty.create("filled");

    private static final Map<Direction, VoxelShape> SHAPES = FloorShapes.horizontal(Shapes.or(
        Block.box(2, 0, 2, 14, 2, 14), Block.box(6, 2, 6, 10, 11, 10), Block.box(1, 11, 1, 15, 15, 15)));

    public OrderLecternBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(FILLED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, FILLED);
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
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES.get(state.getValue(FACING));
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new OrderLecternBlockEntity(PostalShops.ORDER_LECTERN_BE.get(), pos, state);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        if (!OrderSlips.isSlip(stack))
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (!level.isClientSide() && level.getBlockEntity(pos) instanceof OrderLecternBlockEntity lectern) {
            if (lectern.add(stack)) {
                if (!player.getAbilities().instabuild)
                    stack.shrink(1);
                level.playSound(null, pos, SoundEvents.BOOK_PAGE_TURN, SoundSource.BLOCKS, 0.8F, 1.0F);
                player.displayClientMessage(Component.translatable("message.createevenmorerecipes.order_lectern.added", lectern.filled(),
                    OrderLecternBlockEntity.SLOTS), true);
            } else {
                player.displayClientMessage(Component.translatable("message.createevenmorerecipes.order_lectern.full").withStyle(ChatFormatting.RED), true);
            }
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide());
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide() && level.getBlockEntity(pos) instanceof OrderLecternBlockEntity lectern) {
            if (player.isShiftKeyDown()) {
                ItemStack back = lectern.takeLast();
                if (!back.isEmpty()) {
                    player.getInventory().placeItemBackInInventory(back);
                    level.playSound(null, pos, SoundEvents.BOOK_PAGE_TURN, SoundSource.BLOCKS, 0.8F, 0.8F);
                }
            } else {
                OrderSlips.Result result = lectern.read();
                boolean bad = result == OrderSlips.Result.NOT_IN_STOCK || result == OrderSlips.Result.EMPTY;
                player.displayClientMessage(Component.translatable("message.createevenmorerecipes.order_lectern." + result.name().toLowerCase())
                    .withStyle(bad ? ChatFormatting.RED : ChatFormatting.GOLD), true);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean isMoving) {
        if (!level.isClientSide() && level.getBlockEntity(pos) instanceof OrderLecternBlockEntity lectern)
            lectern.redstone(level.hasNeighborSignal(pos));
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof OrderLecternBlockEntity lectern)
            lectern.dropSlips();
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof OrderLecternBlockEntity lectern ? lectern.signal() : 0;
    }
}
