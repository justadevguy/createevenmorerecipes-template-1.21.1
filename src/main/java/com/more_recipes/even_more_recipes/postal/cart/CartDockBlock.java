package com.more_recipes.even_more_recipes.postal.cart;

import com.more_recipes.even_more_recipes.util.Rotations;
import javax.annotation.Nullable;

import com.more_recipes.even_more_recipes.postal.PostalMail;
import com.more_recipes.even_more_recipes.postal.stamp.AddressBookItem;
import com.more_recipes.even_more_recipes.postal.stamp.AddressStampItem;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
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

/**
 * Loads or unloads the cart that stopped on the Cart Stop Rail in front of it, from or into the inventory behind it (a Frogport,
 * Package Crate, Mailbox, chest...). Mode and address are set by hand; packages whose address matches the dock's (a blank dock
 * takes every package) move one every 4 ticks. Nothing ticks until a cart arrives.
 */
public class CartDockBlock extends Block implements EntityBlock {

    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    /** False: unload the cart into the inventory behind; true: load the cart from it. */
    public static final BooleanProperty LOAD = BooleanProperty.create("load");
    public static final int STEP = 4;

    public CartDockBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(LOAD, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, LOAD);
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return Rotations.facing(state, FACING, rotation);
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        return Rotations.facing(state, FACING, mirror);
    }

    /** The front looks at the rail: place it against the side of the rail, looking at it. */
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new CartDockBlockEntity(PostalMail.CART_DOCK_BE.get(), pos, state);
    }

    /** Wakes every dock that looks at the rail position; returns how many there are. Called once per arrival. */
    public static int arrive(Level level, BlockPos railPos, PostalCartEntity cart) {
        int found = 0;
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            BlockPos at = railPos.relative(dir);
            BlockState state = level.getBlockState(at);
            if (state.getBlock() instanceof CartDockBlock && state.getValue(FACING) == dir.getOpposite()
                && level.getBlockEntity(at) instanceof CartDockBlockEntity dock) {
                dock.start(cart);
                found++;
            }
        }
        return found;
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (level.getBlockEntity(pos) instanceof CartDockBlockEntity dock)
            dock.step();
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        String address = addressOf(stack);
        if (address == null)
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (!level.isClientSide() && level.getBlockEntity(pos) instanceof CartDockBlockEntity dock) {
            dock.setAddress(address);
            level.playSound(null, pos, SoundEvents.UI_CARTOGRAPHY_TABLE_TAKE_RESULT, SoundSource.BLOCKS, 0.8F, 1.2F);
            player.displayClientMessage(describe(state, dock), true);
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide());
    }

    /** Address Stamp (its address), Address Book (its selected address) or a renamed Name Tag; null for anything else. */
    @Nullable
    public static String addressOf(ItemStack stack) {
        String address = null;
        if (stack.getItem() instanceof AddressStampItem)
            address = AddressStampItem.address(stack);
        else if (stack.getItem() instanceof AddressBookItem)
            address = AddressBookItem.data(stack).current();
        else if (stack.is(Items.NAME_TAG) && stack.get(DataComponents.CUSTOM_NAME) != null)
            address = stack.get(DataComponents.CUSTOM_NAME).getString().trim();
        return address == null || address.isEmpty() ? null : address;
    }

    /** Empty hand: switch between unloading and loading; sneaking clears the address instead. */
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide() && level.getBlockEntity(pos) instanceof CartDockBlockEntity dock) {
            if (player.isShiftKeyDown()) {
                dock.setAddress("");
            } else {
                state = state.cycle(LOAD);
                level.setBlock(pos, state, Block.UPDATE_ALL);
            }
            level.playSound(null, pos, SoundEvents.COMPARATOR_CLICK, SoundSource.BLOCKS, 0.6F, 1.0F);
            player.displayClientMessage(describe(state, dock), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }

    private static Component describe(BlockState state, CartDockBlockEntity dock) {
        String mode = state.getValue(LOAD) ? "load" : "unload";
        return dock.address().isEmpty()
            ? Component.translatable("createevenmorerecipes.postal.dock." + mode + ".any")
            : Component.translatable("createevenmorerecipes.postal.dock." + mode, dock.address());
    }
}
