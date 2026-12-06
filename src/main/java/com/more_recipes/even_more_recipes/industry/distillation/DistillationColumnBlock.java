package com.more_recipes.even_more_recipes.industry.distillation;

import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * The Distillation Column's base: a full block that reads the heat below it and holds the input tank and the item
 * buffer ({@link DistillationColumnBlockEntity}). Segments (up to 8 levels) stack on top. An empty-handed click takes
 * the item results. The comparator output is the input tank's fill.
 */
public class DistillationColumnBlock extends Block implements IBE<DistillationColumnBlockEntity>, IWrenchable {

    public DistillationColumnBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hitResult) {
        if (!stack.isEmpty())
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (level.isClientSide)
            return ItemInteractionResult.SUCCESS;
        withBlockEntityDo(level, pos, column -> {
            ItemStackHandler inv = column.outputInv;
            for (int slot = 0; slot < inv.getSlots(); slot++) {
                ItemStack inSlot = inv.getStackInSlot(slot);
                if (inSlot.isEmpty())
                    continue;
                player.getInventory().placeItemBackInInventory(inSlot.copy());
                inv.setStackInSlot(slot, ItemStack.EMPTY);
            }
        });
        return ItemInteractionResult.SUCCESS;
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean isMoving) {
        super.neighborChanged(state, level, pos, block, fromPos, isMoving);
        if (!level.isClientSide)
            withBlockEntityDo(level, pos, DistillationColumnBlockEntity::requestScan);
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    /** The comparator reads the input tank's fill. */
    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof DistillationColumnBlockEntity column ? fillSignal(column.input) : 0;
    }

    /** A comparator signal for a tank: 0 when empty, otherwise 1 to 15 by fill. */
    static int fillSignal(FluidTank tank) {
        if (tank.isEmpty() || tank.getCapacity() <= 0)
            return 0;
        return 1 + (int) ((long) tank.getFluidAmount() * 14 / tank.getCapacity());
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        IBE.onRemove(state, level, pos, newState);
    }

    @Override
    public Class<DistillationColumnBlockEntity> getBlockEntityClass() {
        return DistillationColumnBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends DistillationColumnBlockEntity> getBlockEntityType() {
        return Distillation.COLUMN_BE.get();
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }
}
