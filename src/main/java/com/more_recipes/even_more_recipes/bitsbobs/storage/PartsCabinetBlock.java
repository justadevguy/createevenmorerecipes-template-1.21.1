package com.more_recipes.even_more_recipes.bitsbobs.storage;

import com.more_recipes.even_more_recipes.util.HorizontalFacingBlock;
import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.hardware.nailgun.NailGunItem;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.items.IItemHandler;

/** The Parts Cabinet: a steel cabinet with 36 slots that hold only parts and packs. Click it with a gun to top the gun up. */
public class PartsCabinetBlock extends HorizontalFacingBlock implements EntityBlock {


    public PartsCabinetBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    @Nullable
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new PartsCabinetBlockEntity(BitsStorage.PARTS_CABINET_BE.get(), pos, state);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        if (stack.getItem() instanceof NailGunItem && level.getBlockEntity(pos) instanceof PartsCabinetBlockEntity be) {
            if (!level.isClientSide)
                BitsStorageUse.refillGun(be.handler(), stack, player, level, pos);
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level.isClientSide)
            return InteractionResult.SUCCESS;
        if (level.getBlockEntity(pos) instanceof PartsCabinetBlockEntity be && player instanceof ServerPlayer)
            player.openMenu(be);
        return InteractionResult.CONSUME;
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        if (!(level.getBlockEntity(pos) instanceof PartsCabinetBlockEntity be))
            return 0;
        IItemHandler inv = be.handler();
        float fill = 0;
        for (int i = 0; i < inv.getSlots(); i++) {
            ItemStack stack = inv.getStackInSlot(i);
            if (!stack.isEmpty())
                fill += (float) stack.getCount() / Math.min(stack.getMaxStackSize(), inv.getSlotLimit(i));
        }
        fill /= inv.getSlots();
        return net.minecraft.util.Mth.floor(fill * 14.0f) + (fill > 0 ? 1 : 0);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moving) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof PartsCabinetBlockEntity be) {
            IItemHandler inv = be.handler();
            for (int i = 0; i < inv.getSlots(); i++)
                Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, inv.getStackInSlot(i));
            level.updateNeighbourForOutputSignal(pos, this);
        }
        super.onRemove(state, level, pos, newState, moving);
    }
}
