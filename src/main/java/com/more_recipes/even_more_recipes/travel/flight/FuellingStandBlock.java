package com.more_recipes.even_more_recipes.travel.flight;

import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.IFluidHandlerItem;

/**
 * The Fuelling Stand: an 8000 mB fuel tank that pipes fill. R-Click it with a jetpack or Glider Booster to fill it
 * (sneak to give the fuel back), or with an empty hand to top up the worn jetpack. Buckets and Jerrycans pour in.
 */
public class FuellingStandBlock extends Block implements IBE<FuellingStandBlockEntity> {

    private static final VoxelShape SHAPE = Block.box(3, 0, 3, 13, 14, 13);

    public FuellingStandBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        if (stack.isEmpty())
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        FuellingStandBlockEntity stand = getBlockEntity(level, pos);
        if (stand == null)
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (stack.getItem() instanceof FlightTank.Holder) {
            if (!level.isClientSide)
                transfer(level, pos, player, stack, stand, player.isShiftKeyDown());
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        if (FluidUtil.interactWithFluidHandler(player, hand, stand.tank()))
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        ItemStack worn = player.getItemBySlot(EquipmentSlot.CHEST);
        FuellingStandBlockEntity stand = getBlockEntity(level, pos);
        if (stand == null || !(worn.getItem() instanceof FlightTank.Holder))
            return InteractionResult.PASS;
        if (!level.isClientSide)
            transfer(level, pos, player, worn, stand, false);
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    private static void transfer(Level level, BlockPos pos, Player player, ItemStack stack, FuellingStandBlockEntity stand,
                                 boolean empty) {
        IFluidHandlerItem item = stack.getCapability(Capabilities.FluidHandler.ITEM);
        if (item == null)
            return;
        IFluidHandler from = empty ? item : stand.tank();
        IFluidHandler to = empty ? stand.tank() : item;
        FluidStack moved = FluidUtil.tryFluidTransfer(to, from, Integer.MAX_VALUE, true);
        if (moved.isEmpty()) {
            player.displayClientMessage(Component.translatable("createevenmorerecipes.flight.nothing_moved"), true);
            return;
        }
        level.playSound(null, pos, empty ? SoundEvents.BUCKET_FILL : SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 0.8f, 1.0f);
        player.displayClientMessage(Component.translatable("createevenmorerecipes.flight.moved",
            String.format("%,d", moved.getAmount()), moved.getHoverName()), true);
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return getBlockEntityOptional(level, pos).map(FuellingStandBlockEntity::signal).orElse(0);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        IBE.onRemove(state, level, pos, newState);
    }

    @Override
    public Class<FuellingStandBlockEntity> getBlockEntityClass() {
        return FuellingStandBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends FuellingStandBlockEntity> getBlockEntityType() {
        return Flight.STAND_BE.get();
    }
}
