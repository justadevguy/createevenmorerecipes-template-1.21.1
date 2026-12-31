package com.more_recipes.even_more_recipes.bitsbobs.storage;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.hardware.nailgun.NailGunItem;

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
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.level.BlockGetter;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/**
 * The Parts Hopper: a hopper that holds only parts and packs (5 slots), moves 8 items every 8 ticks (a vanilla hopper
 * moves one) into the inventory it faces and out of the one above, and stops while powered. Click it with a part to fill
 * it, with a Nail Gun, Rivet Gun or Bolt Driver to top up the gun's fasteners from it, with an empty hand to see what is
 * inside (sneak: take everything back).
 */
public class PartsHopperBlock extends Block implements EntityBlock {

    public static final DirectionProperty FACING = BlockStateProperties.FACING_HOPPER;
    public static final BooleanProperty ENABLED = BlockStateProperties.ENABLED;
    private static final VoxelShape SHAPE = Block.box(0, 4, 0, 16, 16, 16);

    public PartsHopperBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.DOWN).setValue(ENABLED, true));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, ENABLED);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    @Nullable
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction face = context.getClickedFace().getOpposite();
        return defaultBlockState().setValue(FACING, face == Direction.UP ? Direction.DOWN : face)
            .setValue(ENABLED, !context.getLevel().hasNeighborSignal(context.getClickedPos()));
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    @Override
    @Nullable
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new PartsHopperBlockEntity(BitsStorage.PARTS_HOPPER_BE.get(), pos, state);
    }

    @Override
    @Nullable
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide || type != BitsStorage.PARTS_HOPPER_BE.get())
            return null;
        return (lvl, pos, st, be) -> ((PartsHopperBlockEntity) be).serverTick(lvl, st);
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean moving) {
        if (level.isClientSide)
            return;
        boolean enabled = !level.hasNeighborSignal(pos);
        if (enabled != state.getValue(ENABLED))
            level.setBlock(pos, state.setValue(ENABLED, enabled), 2);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof PartsHopperBlockEntity be))
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (stack.getItem() instanceof NailGunItem) {
            if (!level.isClientSide)
                BitsStorageUse.refillGun(be.handler(), stack, player, level, pos);
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        if (!BitsStorage.isStorable(stack))
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (!level.isClientSide) {
            ItemStack rest = ItemHandlerHelper.insertItem(be.handler(), stack.copy(), false);
            if (rest.getCount() != stack.getCount()) {
                if (!player.isCreative())
                    player.setItemInHand(hand, rest);
                level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.3f, 1.2f);
            }
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof PartsHopperBlockEntity be))
            return InteractionResult.PASS;
        if (level.isClientSide)
            return InteractionResult.SUCCESS;
        IItemHandler inv = be.handler();
        if (player.isShiftKeyDown()) {
            for (int i = 0; i < inv.getSlots(); i++) {
                ItemStack out = inv.extractItem(i, inv.getStackInSlot(i).getCount(), false);
                if (!out.isEmpty())
                    ItemHandlerHelper.giveItemToPlayer(player, out);
            }
            return InteractionResult.CONSUME;
        }
        int items = 0;
        for (int i = 0; i < inv.getSlots(); i++)
            items += inv.getStackInSlot(i).getCount();
        player.displayClientMessage(Component.translatable("createevenmorerecipes.bitsbobs.hopper.contents", items), true);
        return InteractionResult.CONSUME;
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moving) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof PartsHopperBlockEntity be) {
            IItemHandler inv = be.handler();
            for (int i = 0; i < inv.getSlots(); i++)
                net.minecraft.world.Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, inv.getStackInSlot(i));
        }
        super.onRemove(state, level, pos, newState, moving);
    }
}
